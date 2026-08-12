package merlin204.lostcitiesark.worldgen;

import merlin204.lostcitiesark.config.LostCityProfile;
import merlin204.lostcitiesark.config.HighwayGenerationMode;
import merlin204.lostcitiesark.config.StreetGenerationMode;
import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.worldgen.lost.cityassets.WorldStyle;
import merlin204.lostcitiesark.worldgen.highway.IntercityHighwayPlanner;
import merlin204.lostcitiesark.worldgen.street.HierarchicalStreetPlanner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;

import javax.annotation.Nullable;
import java.util.Random;

public interface IDimensionInfo {
    void setWorld(WorldGenLevel world);

    long getSeed();

    WorldGenLevel getWorld();

    ResourceKey<Level> getType();

    LostCityProfile getProfile();

    LostCityProfile getOutsideProfile();

    WorldStyle getWorldStyle();

    StreetGenerationMode getStreetGenerationMode();

    HighwayGenerationMode getHighwayGenerationMode();

    IntercityHighwayPlanner getHighwayPlanner();

    HierarchicalStreetPlanner getStreetPlanner();

    Random getRandom();

    LostCityTerrainFeature getFeature();

    ChunkHeightmap getHeightmap(int chunkX, int chunkZ);

    ChunkHeightmap getHeightmap(ChunkCoord coord);

//    Biome[] getBiomes(int chunkX, int chunkZ);

    Holder<Biome> getBiome(BlockPos pos);

    @Nullable
    ResourceKey<Level> dimension();
}
