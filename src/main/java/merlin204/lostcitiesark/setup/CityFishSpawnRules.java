package merlin204.lostcitiesark.setup;

import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.worldgen.IDimensionInfo;
import merlin204.lostcitiesark.worldgen.lost.BuildingInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

public final class CityFishSpawnRules {

    private CityFishSpawnRules() {
    }

    public static void register(RegisterSpawnPlacementsEvent event) {
        event.register(EntityType.COD, CityFishSpawnRules::canSpawnInLostCityWater, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityType.SALMON, CityFishSpawnRules::canSpawnInLostCityWater, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityType.PUFFERFISH, CityFishSpawnRules::canSpawnInLostCityWater, RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(EntityType.TROPICAL_FISH, CityFishSpawnRules::canSpawnInLostCityWater, RegisterSpawnPlacementsEvent.Operation.OR);
    }

    private static <T extends Entity> boolean canSpawnInLostCityWater(EntityType<T> entityType, ServerLevelAccessor level,
                                                                      MobSpawnType spawnType, BlockPos pos,
                                                                      RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL || !(level.getLevel() instanceof ServerLevel serverLevel)
                || !Level.OVERWORLD.equals(serverLevel.dimension())) {
            return false;
        }

        // Keep the vanilla fish water-column requirements; only its Y=50..63 window is bypassed.
        if (!level.getWorldBorder().isWithinBounds(pos)
                || !level.getFluidState(pos).is(FluidTags.WATER)
                || !level.getFluidState(pos.below()).is(FluidTags.WATER)
                || !level.getBlockState(pos.above()).is(Blocks.WATER)) {
            return false;
        }

        IDimensionInfo dimensionInfo = Registration.LOSTCITY_FEATURE.get().getDimensionInfo(serverLevel);
        if (dimensionInfo == null) {
            return false;
        }
        ChunkCoord coord = new ChunkCoord(serverLevel.dimension(), pos.getX() >> 4, pos.getZ() >> 4);
        return BuildingInfo.isCity(coord, dimensionInfo);
    }
}
