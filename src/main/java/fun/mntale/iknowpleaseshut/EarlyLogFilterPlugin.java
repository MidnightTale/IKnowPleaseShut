package fun.mntale.iknowpleaseshut;

import fun.mntale.iknowpleaseshut.filter.ClassNotFoundFilter;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class EarlyLogFilterPlugin implements IMixinConfigPlugin {

    private static boolean filterRegistered = false;

    // Static initializer - runs when class is loaded, before anything else
    static {
        registerFilterEarly();
    }

    @Override
    public void onLoad(String mixinPackage) {
        // Ensure filter is registered (static block should have done it already)
        registerFilterEarly();
    }

    private static void registerFilterEarly() {
        if (filterRegistered) {
            return;
        }

        try {
            // Get the root logger
            Logger rootLogger = (Logger) LogManager.getRootLogger();

            // Create and add our filter
            ClassNotFoundFilter filter = new ClassNotFoundFilter();
            rootLogger.addFilter(filter);

            // Also attach directly to the mixin logger if it exists
            try {
                Logger mixinLogger = (Logger) LogManager.getLogger("mixin");
                mixinLogger.addFilter(filter);
                System.out.println(
                    "[IKnowPleaseShut] Filter also attached to mixin logger"
                );
            } catch (Exception mixinEx) {
                System.err.println(
                    "[IKnowPleaseShut] Could not attach to mixin logger (might not exist yet): " +
                        mixinEx.getMessage()
                );
            }

            filterRegistered = true;

            // Use System.out since logging might not be fully initialized yet
            System.out.println(
                "[IKnowPleaseShut] Early filter registered in static block - ClassNotFoundException suppression active"
            );
        } catch (Exception e) {
            System.err.println(
                "[IKnowPleaseShut] Failed to register early filter: " +
                    e.getMessage()
            );
            e.printStackTrace();
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(
        String targetClassName,
        String mixinClassName
    ) {
        return true;
    }

    @Override
    public void acceptTargets(
        Set<String> myTargets,
        Set<String> otherTargets
    ) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
        String targetClassName,
        ClassNode targetClass,
        String mixinClassName,
        IMixinInfo mixinInfo
    ) {}

    @Override
    public void postApply(
        String targetClassName,
        ClassNode targetClass,
        String mixinClassName,
        IMixinInfo mixinInfo
    ) {}
}
