package merlin204.lostcitiesark.setup;

import merlin204.lostcitiesark.api.ILostCityProfileSetup;
import merlin204.lostcitiesark.config.ProfileSetup;
import merlin204.lostcitiesark.worldgen.lost.cityassets.AssetRegistries;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ModSetup {

    public static Logger logger = null;

    public final List<Consumer<ILostCityProfileSetup>> profileSetups = new ArrayList<>();

    public static Logger getLogger() {
        return logger;
    }

    public void preInit() {
        logger = LogManager.getLogger();
        ProfileSetup.setupProfiles();
    }

    public void init(FMLCommonSetupEvent e) {
        NeoForge.EVENT_BUS.register(new ForgeEventHandlers());
        // @todo 1.14
//        MinecraftForge.TERRAIN_GEN_BUS.register(new TerrainEventHandlers());

        // @todo 1.14
//        LootTableList.register(ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "chests/lostcitychest"));
//        LootTableList.register(ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "chests/raildungeonchest"));

        AssetRegistries.reset();
    }
}
