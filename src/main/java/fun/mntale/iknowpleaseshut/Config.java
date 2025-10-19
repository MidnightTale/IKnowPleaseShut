package fun.mntale.iknowpleaseshut;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(
    modid = Iknowpleaseshut.MODID,
    bus = EventBusSubscriber.Bus.MOD
)
public class Config {

    private static final ModConfigSpec.Builder BUILDER =
        new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue SUPPRESS_CLASS_NOT_FOUND =
        BUILDER.comment(
            "Whether to suppress ClassNotFoundException warnings from mixin"
        )
            .comment("Set to false if you want to see these warnings")
            .define("suppressClassNotFoundException", true);

    private static final ModConfigSpec.BooleanValue LOG_SUPPRESSED_WARNINGS =
        BUILDER.comment(
            "Whether to log suppressed warnings at INFO level instead"
        )
            .comment(
                "This lets you see which mods are trying to load missing classes"
            )
            .define("logSuppressedWarnings", false);

    private static final ModConfigSpec.BooleanValue SHOW_MOD_NAME =
        BUILDER.comment(
            "When logging suppressed warnings, show which mod is requesting the missing class"
        )
            .comment("Only works if logSuppressedWarnings is true")
            .define("showModName", true);

    private static final ModConfigSpec.BooleanValue LOG_SUMMARY =
        BUILDER.comment("Log a summary of suppressed warnings on startup")
            .comment("Shows total count of filtered messages")
            .define("logSummary", true);

    private static final ModConfigSpec.BooleanValue SUPPRESS_CONTINUITY_WARNINGS =
        BUILDER.comment(
            "Whether to suppress repetitive Continuity mod warnings"
        )
            .comment("Filters 'Unknown block' and 'Invalid weights' warnings")
            .define("suppressContinuityWarnings", true);

    private static final ModConfigSpec.BooleanValue SUPPRESS_RESOURCE_WARNINGS =
        BUILDER.comment("Whether to suppress resource pack/texture warnings")
            .comment(
                "Filters 'Missing sprite', 'Invalid path', 'Unused frames' warnings"
            )
            .define("suppressResourceWarnings", true);

    private static final ModConfigSpec.BooleanValue SUPPRESS_ETF_WARNINGS =
        BUILDER.comment(
            "Whether to suppress Entity Texture Features illegal path warnings"
        ).define("suppressETFWarnings", true);

    private static final ModConfigSpec.BooleanValue SUPPRESS_PFSOLVER_WARNINGS =
        BUILDER.comment(
            "Whether to suppress PresenceFootsteps 'Sound registered for unknown block' warnings"
        ).define("suppressPFSolverWarnings", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    // Default values (used before config is loaded)
    public static boolean suppressClassNotFoundException = true;
    public static boolean logSuppressedWarnings = false;
    public static boolean showModName = true;
    public static boolean logSummary = true;
    public static boolean suppressContinuityWarnings = true;
    public static boolean suppressResourceWarnings = true;
    public static boolean suppressETFWarnings = true;
    public static boolean suppressPFSolverWarnings = true;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        suppressClassNotFoundException = SUPPRESS_CLASS_NOT_FOUND.get();
        logSuppressedWarnings = LOG_SUPPRESSED_WARNINGS.get();
        showModName = SHOW_MOD_NAME.get();
        logSummary = LOG_SUMMARY.get();
        suppressContinuityWarnings = SUPPRESS_CONTINUITY_WARNINGS.get();
        suppressResourceWarnings = SUPPRESS_RESOURCE_WARNINGS.get();
        suppressETFWarnings = SUPPRESS_ETF_WARNINGS.get();
        suppressPFSolverWarnings = SUPPRESS_PFSOLVER_WARNINGS.get();
    }
}
