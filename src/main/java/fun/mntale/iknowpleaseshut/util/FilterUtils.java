package fun.mntale.iknowpleaseshut.util;

import com.mojang.logging.LogUtils;
import fun.mntale.iknowpleaseshut.Config;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;

public class FilterUtils {

    private static final Logger LOGGER = LogUtils.getLogger();

    // Shared counters
    private static final AtomicInteger mixinSuppressedCount = new AtomicInteger(
        0
    );
    private static final AtomicInteger filterSuppressedCount =
        new AtomicInteger(0);

    // Shared pattern for extracting class names
    private static final Pattern CLASS_PATTERN = Pattern.compile(
        "Error loading class: ([a-zA-Z0-9_$/]+)"
    );

    private static boolean summaryLogged = false;

    // Known mod package prefixes
    private static final String[] KNOWN_PREFIXES = {
        "com.portingdeadmods.",
        "com.direwolf20.",
        "com.chailotl.",
        "com.lowdragmc.",
        "mekanism.",
        "blusunrize.immersiveengineering.",
        "net.coderbot.iris.",
        "net.caffeinemc.",
        "net.vulkanmod.",
        "net.diebuddies.",
        "dev.tr7zw.",
        "dev.shadowsoffire.",
        "me.jellysquid.mods.",
        "me.fzzyhmstrs.",
        "org.embeddedt.",
        "top.theillusivec4.",
        "mezz.jei.",
        "snownee.jade.",
        "journeymap.",
        "appeng.",
        "de.cheaterpaul.",
        "rbasamoyai.",
        "cn.coostack.",
        "fun.qu_an.",
        "yesman.epicfight.",
    };

    /**
     * Check if a log message should be suppressed
     */
    public static boolean shouldSuppressMessage(
        String loggerName,
        String message
    ) {
        if (message == null || loggerName == null) {
            return false;
        }

        // Filter ClassNotFoundException warnings from mixin
        if (
            Config.suppressClassNotFoundException &&
            (loggerName.equals("mixin") || loggerName.startsWith("mixin."))
        ) {
            if (
                (message.contains("Error loading class") &&
                    message.contains("ClassNotFoundException")) ||
                message.contains("java.lang.ClassNotFoundException")
            ) {
                return true;
            }
        }

        // Filter Continuity warnings
        if (
            Config.suppressContinuityWarnings && loggerName.equals("Continuity")
        ) {
            if (
                message.contains("Unknown block") ||
                message.contains("Invalid 'weights' element")
            ) {
                return true;
            }
        }

        // Filter resource/texture warnings
        if (Config.suppressResourceWarnings) {
            if (
                loggerName.contains("SingleFile") &&
                message.contains("Missing sprite")
            ) {
                return true;
            }
            if (
                loggerName.contains("FilePackResources") &&
                (message.contains("Invalid path in datapack") ||
                    message.contains("Invalid path in pack") ||
                    message.contains("Non [a-z0-9_.-] character in namespace"))
            ) {
                return true;
            }
            if (
                loggerName.contains("SpriteContents") &&
                message.contains("Unused frames in sprite")
            ) {
                return true;
            }
            if (
                Config.suppressPFSolverWarnings &&
                loggerName.equals("PFSolver") &&
                message.contains("Sound registered for unknown block id")
            ) {
                return true;
            }
        }

        // Filter Entity Texture Features warnings
        if (
            Config.suppressETFWarnings &&
            loggerName.equals("Entity Texture Features") &&
            message.contains("illegal_path_warn")
        ) {
            return true;
        }

        return false;
    }

    /**
     * Increment the mixin suppression counter and log if configured
     */
    public static void recordMixinSuppression(String message) {
        int count = mixinSuppressedCount.incrementAndGet();
        logSuppression(message, count, "Mixin");
    }

    /**
     * Increment the filter suppression counter and log if configured
     */
    public static void recordFilterSuppression(String message) {
        int count = filterSuppressedCount.incrementAndGet();
        logSuppression(message, count, "Filter");
    }

    /**
     * Common logging logic for suppressions
     */
    private static void logSuppression(
        String message,
        int count,
        String source
    ) {
        // Log individual suppression if configured
        if (Config.logSuppressedWarnings) {
            String logMessage = buildLogMessage(message);
            LOGGER.info(
                "[IKnowPleaseShut][{}] Suppressed: {}",
                source,
                logMessage
            );
        }

        // Log summary after first batch (typically at startup)
        if (Config.logSummary && !summaryLogged && getTotalCount() >= 10) {
            LOGGER.info(
                "[IKnowPleaseShut] Suppressed {} ClassNotFoundException warnings so far",
                getTotalCount()
            );
            summaryLogged = true;
        }
    }

    /**
     * Build a log message with mod name if configured
     */
    public static String buildLogMessage(String originalMessage) {
        if (!Config.showModName) {
            return originalMessage;
        }

        // Try to extract class name and guess mod name
        Matcher matcher = CLASS_PATTERN.matcher(originalMessage);
        if (matcher.find()) {
            String className = matcher.group(1);
            String modName = guessModName(className);

            if (modName != null) {
                return originalMessage + " [Likely from mod: " + modName + "]";
            }
        }

        return originalMessage;
    }

    /**
     * Guess the mod name from a class name
     */
    public static String guessModName(String className) {
        // Convert slashes to dots for easier parsing
        String dotClassName = className.replace('/', '.');

        // Check against known prefixes
        for (String prefix : KNOWN_PREFIXES) {
            if (dotClassName.startsWith(prefix)) {
                String remaining = dotClassName.substring(prefix.length());
                int nextDot = remaining.indexOf('.');
                if (nextDot > 0) {
                    return remaining.substring(0, nextDot);
                } else {
                    return remaining;
                }
            }
        }

        // Fallback: try to get first two parts of package
        String[] parts = dotClassName.split("\\.");
        if (parts.length >= 2) {
            return parts[0] + "." + parts[1];
        }

        return null;
    }

    /**
     * Get mixin suppression count
     */
    public static int getMixinSuppressedCount() {
        return mixinSuppressedCount.get();
    }

    /**
     * Get filter suppression count
     */
    public static int getFilterSuppressedCount() {
        return filterSuppressedCount.get();
    }

    /**
     * Get total suppression count
     */
    public static int getTotalCount() {
        return mixinSuppressedCount.get() + filterSuppressedCount.get();
    }

    /**
     * Reset the summary logged flag (useful for testing)
     */
    public static void resetSummaryLogged() {
        summaryLogged = false;
    }
}
