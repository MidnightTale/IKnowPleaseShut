package fun.mntale.iknowpleaseshut;

import com.mojang.logging.LogUtils;
import fun.mntale.iknowpleaseshut.util.FilterUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Iknowpleaseshut.MODID)
public class Iknowpleaseshut {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "iknowpleaseshut";
    // Directly reference a slf4j logger
    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Iknowpleaseshut(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // Register for server events to log summary
        NeoForge.EVENT_BUS.register(this);

        LOGGER.info(
            "IKnowPleaseShut initialized - ClassNotFoundException suppression active via mixin + early filter"
        );
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        if (Config.suppressClassNotFoundException) {
            LOGGER.info(
                "IKnowPleaseShut: ClassNotFoundException warnings from missing mods will be suppressed"
            );
            if (Config.logSuppressedWarnings) {
                LOGGER.info(
                    "IKnowPleaseShut: Suppressed warnings will be logged at INFO level"
                );
            }
        } else {
            LOGGER.info(
                "IKnowPleaseShut: ClassNotFoundException suppression is DISABLED in config"
            );
        }
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        if (Config.logSummary && Config.suppressClassNotFoundException) {
            int mixinCount = FilterUtils.getMixinSuppressedCount();
            int filterCount = FilterUtils.getFilterSuppressedCount();
            int totalCount = FilterUtils.getTotalCount();

            if (totalCount > 0) {
                LOGGER.info(
                    "[IKnowPleaseShut] Total ClassNotFoundException warnings suppressed: {} (Mixin: {}, Filter: {})",
                    totalCount,
                    mixinCount,
                    filterCount
                );
            }
        }
    }
}
