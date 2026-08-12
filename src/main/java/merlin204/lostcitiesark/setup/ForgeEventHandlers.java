package merlin204.lostcitiesark.setup;

import merlin204.lostcitiesark.LostCitiesArk;
import merlin204.lostcitiesark.api.LostChunkCharacteristics;
import merlin204.lostcitiesark.commands.ModCommands;
import merlin204.lostcitiesark.config.LostCityProfile;
import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.worldgen.GlobalTodo;
import merlin204.lostcitiesark.worldgen.IDimensionInfo;
import merlin204.lostcitiesark.worldgen.LostCityWorldGenData;
import merlin204.lostcitiesark.worldgen.LostCityFeature;
import merlin204.lostcitiesark.worldgen.LostTags;
import merlin204.lostcitiesark.worldgen.LostCityWorldGenSettings;
import merlin204.lostcitiesark.worldgen.OverworldBiomeRewriter;
import merlin204.lostcitiesark.worldgen.gen.Scattered;
import merlin204.lostcitiesark.worldgen.lost.*;
import merlin204.lostcitiesark.worldgen.lost.cityassets.AssetRegistries;
import merlin204.lostcitiesark.worldgen.lost.cityassets.BuildingPart;
import merlin204.lostcitiesark.worldgen.lost.cityassets.PredefinedCity;
import merlin204.lostcitiesark.worldgen.lost.cityassets.PredefinedSphere;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class ForgeEventHandlers {

    private final Map<ResourceKey<Level>, BlockPos> spawnPositions = new HashMap<>();

    @SubscribeEvent
    public void commandRegister(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onPlayerFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;

        ServerLevel level = serverPlayer.serverLevel();
        ResourceKey<Level> dimKey = level.dimension();

        if (spawnPositions.containsKey(dimKey)) {
            BlockPos correctPos = spawnPositions.remove(dimKey);
            BlockPos currentWorldSpawn = level.getSharedSpawnPos();

            if (!currentWorldSpawn.equals(correctPos)) {
                level.setDefaultSpawnPos(correctPos, 0.0f);

                if (level.getLevelData() instanceof ServerLevelData data) {
                    data.setSpawn(correctPos, 0.0f);
                }
            }
            serverPlayer.teleportTo(level, correctPos.getX() + 0.5, correctPos.getY(), correctPos.getZ() + 0.5, serverPlayer.getYRot(), serverPlayer.getXRot());
        }
    }

    @SubscribeEvent
    public void onWorldTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            AssetRegistries.load(serverLevel);
            GlobalTodo.get(event.getLevel()).executeAndClearTodo(serverLevel);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerAboutToStartEvent event) {
        spawnPositions.clear();
        cleanUp();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        spawnPositions.clear();
        cleanUp();
        Config.reset();
    }

    public static void cleanUp() {
        Config.resetProfileCache();
        BuildingInfo.cleanCache();
        MultiChunk.cleanCache();
        Highway.cleanCache();
        Railway.cleanCache();
        BiomeInfo.cleanCache();
        City.cleanCache();
        CitySphere.cleanCache();
        Scattered.cleanCache();
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event.isNewChunk() && event.getLevel() instanceof ServerLevel serverLevel) {
            OverworldBiomeRewriter.rewriteToOceans(serverLevel, event.getChunk());
        }
    }

    @SubscribeEvent
    public void onCreateSpawnPoint(LevelEvent.CreateSpawnPosition event) {
        LevelAccessor world = event.getLevel();
        if (world instanceof ServerLevel serverLevel) {
            if (!Level.OVERWORLD.equals(serverLevel.dimension())) {
                return;
            }
            int seaLevel = serverLevel.getChunkSource().getGenerator().getSeaLevel();
            if (seaLevel == LostCityWorldGenSettings.DEFAULT_OVERWORLD_SEA_LEVEL) {
                LostCitiesArk.getLogger().info("Overworld sea level initialized at Y={}", seaLevel);
            } else {
                LostCitiesArk.getLogger().warn("Overworld chunk generator sea level is Y={} instead of the Lost Cities: Ark default Y={}; another world preset or data pack replaced the vanilla overworld noise settings",
                        seaLevel, LostCityWorldGenSettings.DEFAULT_OVERWORLD_SEA_LEVEL);
            }
            // This event is the explicit new-world signal. Existing worlds that
            // have no LostCityWorldGenData never pass through this initialization
            // and consequently remain on LEGACY street and highway generation.
            LostCityWorldGenData.initializeNewWorld(serverLevel);
            // If any dimension info was requested unusually early, rebuild it now
            // so it observes the persisted new-world marker instead of LEGACY.
            LostCityFeature.globalDimensionInfoDirtyCounter++;
            IDimensionInfo dimensionInfo = Registration.LOSTCITY_FEATURE.get().getDimensionInfo(serverLevel);
            if (dimensionInfo == null) {
                return;
            }
            LostCityProfile profile = dimensionInfo.getProfile();

            Predicate<BlockPos> isSuitable = pos -> true;
            Predicate<ChunkCoord> isSuitableChunk = coord -> true;
            boolean needsCheck = false;

            if (!profile.SPAWN_BIOME.isEmpty()) {
                final Biome spawnBiome = serverLevel.registryAccess().registryOrThrow(Registries.BIOME).get(ResourceLocation.parse(profile.SPAWN_BIOME));
                if (spawnBiome == null) {
                    ModSetup.getLogger().error("Cannot find biome '{}' for the player to spawn in !", profile.SPAWN_BIOME);
                } else {
                    isSuitable = blockPos -> dimensionInfo.getBiome(blockPos).value() == spawnBiome;
                    needsCheck = true;
                }
            } else if (!profile.SPAWN_CITY.isEmpty()) {
                final PredefinedCity city = AssetRegistries.PREDEFINED_CITIES.get(world, profile.SPAWN_CITY);
                if (city == null) {
                    ModSetup.getLogger().error("Cannot find city '{}' for the player to spawn in !", profile.SPAWN_CITY);
                } else {
                    float sqradius = getSqRadius(city.getRadius(), 0.8f);
                    isSuitable = blockPos -> city.getDimension() == serverLevel.dimension() &&
                            CitySphere.squaredDistance(city.getChunkX()*16+8, city.getChunkZ()*16+8, blockPos.getX(), blockPos.getZ()) < sqradius;
                    needsCheck = true;
                }
            } else if (!profile.SPAWN_SPHERE.isEmpty()) {
                if ("<in>".equals(profile.SPAWN_SPHERE)) {
                    isSuitable = blockPos -> {
                        ChunkCoord coord = new ChunkCoord(dimensionInfo.getType(), blockPos.getX() >> 4, blockPos.getZ() >> 4);
                        CitySphere sphere = CitySphere.getCitySphere(coord, dimensionInfo);
                        if (!sphere.isEnabled()) {
                            return false;
                        }
                        float sqradius = getSqRadius((int) sphere.getRadius(), 0.8f);
                        return sphere.getCenterPos().distSqr(blockPos.atY(sphere.getCenterPos().getY())) < sqradius;
                    };
                    needsCheck = true;
                } else if ("<out>".equals(profile.SPAWN_SPHERE)) {
                    isSuitable = blockPos -> {
                        ChunkCoord coord = new ChunkCoord(dimensionInfo.getType(), blockPos.getX() >> 4, blockPos.getZ() >> 4);
                        CitySphere sphere = CitySphere.getCitySphere(coord, dimensionInfo);
                        if (!sphere.isEnabled()) {
                            return true;
                        }
                        float sqradius = sphere.getRadius() * sphere.getRadius();
                        return sphere.getCenterPos().distSqr(blockPos.atY(sphere.getCenterPos().getY())) > sqradius;
                    };
                    needsCheck = true;
                } else {
                    final PredefinedSphere sphere = AssetRegistries.PREDEFINED_SPHERES.get(world, profile.SPAWN_SPHERE);
                    if (sphere == null) {
                        LostCitiesArk.setup.getLogger().error("Cannot find sphere '" + profile.SPAWN_SPHERE + "' for the player to spawn in !");
                    } else {
                        float sqradius = getSqRadius(sphere.getRadius(), 0.8f);
                        isSuitable = blockPos -> sphere.getDimension() == serverLevel.dimension() &&
                                CitySphere.squaredDistance((sphere.getChunkX() << 4) + 8, (sphere.getChunkZ() << 4) + 8, blockPos.getX(), blockPos.getZ()) < sqradius;
                        needsCheck = true;
                    }
                }
            }

            if (profile.SPAWN_NOT_IN_BUILDING) {
                isSuitableChunk = isSuitableChunk.and(coord -> isOutsideBuilding(dimensionInfo, coord));
                needsCheck = true;
            } else if (profile.FORCE_SPAWN_BUILDINGS.length > 0 || profile.FORCE_SPAWN_PARTS.length > 0) {
                Set<String> buildings = Set.of(profile.FORCE_SPAWN_BUILDINGS);
                Set<String> parts = Set.of(profile.FORCE_SPAWN_PARTS);
                isSuitableChunk = isSuitableChunk.and(coord -> isForcedBuildingSpawnChunk(dimensionInfo, profile, buildings, parts, coord));
                needsCheck = true;
            } else if (profile.FORCE_SPAWN_IN_BUILDING) {
                Set<String> empty = Set.of();
                isSuitableChunk = isSuitableChunk.and(coord -> isForcedBuildingSpawnChunk(dimensionInfo, profile, empty, empty, coord));
                needsCheck = true;
            }

            // Potentially set the spawn point
            // In single player, this is potentially being ignored due to the case that level.dat does not exists yet
            // thus the world spawn is not set
            // then we'll store into the spawnPositions first and prepare to set it up again.
            switch (profile.LANDSCAPE_TYPE) {
                case DEFAULT -> {
                    BlockPos pos = findSafeSpawnPoint(serverLevel, dimensionInfo, isSuitable, isSuitableChunk, seaLevel);
                    LostCitiesArk.getLogger().info("Selected safe overworld water-surface spawn at {}", pos);
                    serverLevel.setDefaultSpawnPos(pos, 0.0f);
                    event.getSettings().setSpawn(pos, 0.0f);
                    spawnPositions.put(serverLevel.dimension(), pos);
                    event.setCanceled(true);
                }
                case SPHERES -> {
                    if (needsCheck) {
                        BlockPos pos = findSafeSpawnPoint(serverLevel, dimensionInfo, isSuitable, isSuitableChunk, Integer.MIN_VALUE);
                        serverLevel.setDefaultSpawnPos(pos, 0.0f);
                        event.getSettings().setSpawn(pos, 0.0f);
                        spawnPositions.put(serverLevel.dimension(), pos);
                        event.setCanceled(true);
                    }
                }
                case FLOATING, SPACE, CAVERN, CAVERNSPHERES -> {
                    BlockPos pos = findSafeSpawnPoint(serverLevel, dimensionInfo, isSuitable, isSuitableChunk, Integer.MIN_VALUE);
                    serverLevel.setDefaultSpawnPos(pos, 0.0f);
                    event.getSettings().setSpawn(pos, 0.0f);
                    spawnPositions.put(serverLevel.dimension(), pos);
                    event.setCanceled(true);
                }
            }
        }
    }

    private boolean isOutsideBuilding(IDimensionInfo provider, ChunkCoord coord) {
        BuildingInfo info = BuildingInfo.getBuildingInfo(coord, provider);
        return !(info.isCity() && info.hasBuilding);
    }

    private boolean isForcedBuildingSpawnChunk(IDimensionInfo dimensionInfo, LostCityProfile profile, Set<String> buildings, Set<String> parts, ChunkCoord coord) {
        LostChunkCharacteristics characteristics = BuildingInfo.getChunkCharacteristics(coord, dimensionInfo);
        if (!buildings.isEmpty() && (characteristics.buildingType == null
                || !buildings.contains(characteristics.buildingType.getId().toString()))) {
            return false;
        }

        // Sphere-center settings can turn a non-building characteristic into a building.
        boolean sphereCenter = (profile.isSpace() || profile.isSpheres())
                && CitySphere.isCitySphereCenter(coord, dimensionInfo);
        if (!characteristics.couldHaveBuilding && !sphereCenter) {
            return false;
        }

        BuildingInfo info = BuildingInfo.getBuildingInfo(coord, dimensionInfo);
        if (!info.isCity() || !info.hasBuilding) {
            return false;
        }
        if (!parts.isEmpty()) {
            int lowestLevel = info.getBuildingBottomHeight();
            if (lowestLevel != Integer.MIN_VALUE) {
                BuildingPart part = info.getFloorAtY(lowestLevel, 128);
                if (part == null || !parts.contains(part.getId().toString())) {
                    return false;
                }
            }
        }
        return true;
    }

    private int getSqRadius(int radius, float pct) {
        return (int) ((radius * pct) * (radius * pct));
    }

    private BlockPos findSafeSpawnPoint(Level world, IDimensionInfo provider, @Nonnull Predicate<BlockPos> isSuitable,
                                    @Nonnull Predicate<ChunkCoord> isSuitableChunk, int waterSurfaceY) {
        LostCityProfile profile = provider.getProfile();
        int radius = profile.SPAWN_CHECK_RADIUS;
        int checkedChunks = 0;
        int currentChunkRadius = 0;
//        int bottom = world.getWorldType().getMinimumSpawnHeight(world);
        while (true) {
            int targetChunkRadius = Math.max(0, (radius + 15) >> 4);
            while (currentChunkRadius <= targetChunkRadius) {
                if (currentChunkRadius == 0) {
                    checkedChunks++;
                    BlockPos pos = findSafeSpawnPointInChunk(world, provider, isSuitable, isSuitableChunk, 0, 0, waterSurfaceY);
                    if (pos != null) {
                        return pos;
                    }
                    if (checkedChunks > profile.SPAWN_CHECK_ATTEMPTS) {
                        LostCitiesArk.setup.getLogger().error("Can't find a valid spawn position!");
                        throw new RuntimeException("Can't find a valid spawn position!");
                    }
                } else {
                    for (int x = -currentChunkRadius ; x <= currentChunkRadius ; x++) {
                        checkedChunks++;
                        BlockPos pos = findSafeSpawnPointInChunk(world, provider, isSuitable, isSuitableChunk, x, -currentChunkRadius, waterSurfaceY);
                        if (pos != null) {
                            return pos;
                        }
                        if (checkedChunks > profile.SPAWN_CHECK_ATTEMPTS) {
                            LostCitiesArk.setup.getLogger().error("Can't find a valid spawn position!");
                            throw new RuntimeException("Can't find a valid spawn position!");
                        }
                    }
                    for (int z = -currentChunkRadius + 1 ; z <= currentChunkRadius ; z++) {
                        checkedChunks++;
                        BlockPos pos = findSafeSpawnPointInChunk(world, provider, isSuitable, isSuitableChunk, currentChunkRadius, z, waterSurfaceY);
                        if (pos != null) {
                            return pos;
                        }
                        if (checkedChunks > profile.SPAWN_CHECK_ATTEMPTS) {
                            LostCitiesArk.setup.getLogger().error("Can't find a valid spawn position!");
                            throw new RuntimeException("Can't find a valid spawn position!");
                        }
                    }
                    for (int x = currentChunkRadius - 1 ; x >= -currentChunkRadius ; x--) {
                        checkedChunks++;
                        BlockPos pos = findSafeSpawnPointInChunk(world, provider, isSuitable, isSuitableChunk, x, currentChunkRadius, waterSurfaceY);
                        if (pos != null) {
                            return pos;
                        }
                        if (checkedChunks > profile.SPAWN_CHECK_ATTEMPTS) {
                            LostCitiesArk.setup.getLogger().error("Can't find a valid spawn position!");
                            throw new RuntimeException("Can't find a valid spawn position!");
                        }
                    }
                    for (int z = currentChunkRadius - 1 ; z > -currentChunkRadius ; z--) {
                        checkedChunks++;
                        BlockPos pos = findSafeSpawnPointInChunk(world, provider, isSuitable, isSuitableChunk, -currentChunkRadius, z, waterSurfaceY);
                        if (pos != null) {
                            return pos;
                        }
                        if (checkedChunks > profile.SPAWN_CHECK_ATTEMPTS) {
                            LostCitiesArk.setup.getLogger().error("Can't find a valid spawn position!");
                            throw new RuntimeException("Can't find a valid spawn position!");
                        }
                    }
                }
                currentChunkRadius++;
            }
            radius += profile.SPAWN_RADIUS_INCREASE;
        }
    }

    private BlockPos findSafeSpawnPointInChunk(Level world, IDimensionInfo provider, @Nonnull Predicate<BlockPos> isSuitable,
                                               @Nonnull Predicate<ChunkCoord> isSuitableChunk, int chunkX, int chunkZ,
                                               int waterSurfaceY) {
        ChunkCoord coord = new ChunkCoord(provider.getType(), chunkX, chunkZ);
        if (!isSuitableChunk.test(coord)) {
            return null;
        }

        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        BlockPos pos = findSafeSpawnPointAtColumn(world, provider, isSuitable, baseX + 8, baseZ + 8, waterSurfaceY);
        if (pos != null) {
            return pos;
        }

        for (int x = 0 ; x < 16 ; x++) {
            for (int z = 0 ; z < 16 ; z++) {
                if (x == 8 && z == 8) {
                    continue;
                }
                pos = findSafeSpawnPointAtColumn(world, provider, isSuitable, baseX + x, baseZ + z, waterSurfaceY);
                if (pos != null) {
                    return pos;
                }
            }
        }
        return null;
    }

    private BlockPos findSafeSpawnPointAtColumn(Level world, IDimensionInfo provider, @Nonnull Predicate<BlockPos> isSuitable,
                                                int x, int z, int waterSurfaceY) {
        BlockPos filterPosition = new BlockPos(x, waterSurfaceY == Integer.MIN_VALUE ? 128 : waterSurfaceY, z);
        if (!isSuitable.test(filterPosition)) {
            return null;
        }

        if (waterSurfaceY != Integer.MIN_VALUE) {
            return isSafeWaterSurfacePosition(world, filterPosition) ? filterPosition : null;
        }

        ChunkCoord coord = new ChunkCoord(provider.getType(), x >> 4, z >> 4);
        LostCityProfile profile = BuildingInfo.getProfile(coord, provider);
        for (int y = profile.GROUNDLEVEL-5 ; y < 125 ; y++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (isValidStandingPosition(world, pos)) {
                return pos.above();
            }
        }
        return null;
    }

    private boolean isSafeWaterSurfacePosition(Level world, BlockPos pos) {
        return world.getFluidState(pos.below()).is(FluidTags.WATER)
                && world.getFluidState(pos.below()).isSource()
                && world.getBlockState(pos).isAir()
                && world.getBlockState(pos.above()).isAir();
    }

    @SubscribeEvent
    public void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)
                || !Level.OVERWORLD.equals(serverLevel.dimension())) {
            return;
        }
        for (MobSpawnSettings.SpawnerData spawn : List.copyOf(event.getSpawnerDataList())) {
            if (!spawn.type.is(LostTags.NATURAL_FISH_TAG)) {
                event.removeSpawnerData(spawn);
            }
        }
    }

    @SubscribeEvent
    public void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (shouldBlockAutomaticSpawn(event.getLevel().getLevel(), event.getSpawnType(), event.getEntityType().is(LostTags.NATURAL_FISH_TAG))) {
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
        }
    }

    @SubscribeEvent
    public void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (shouldBlockAutomaticSpawn(event.getLevel().getLevel(), event.getSpawnType(), event.getEntity().getType().is(LostTags.NATURAL_FISH_TAG))) {
            event.setSpawnCancelled(true);
        }
    }

    private static boolean shouldBlockAutomaticSpawn(ServerLevel level, MobSpawnType spawnType, boolean fish) {
        if (fish || !Level.OVERWORLD.equals(level.dimension())) {
            return false;
        }
        return switch (spawnType) {
            case NATURAL, CHUNK_GENERATION, STRUCTURE, PATROL, EVENT, REINFORCEMENT, TRIGGERED, JOCKEY, MOB_SUMMONED -> true;
            default -> false;
        };
    }

    private boolean isValidStandingPosition(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (!state.isFaceSturdy(world, pos, Direction.UP)) {
            return false;
        }
        if (state.is(Blocks.BEDROCK)) {
            return false;
        }
        if (!world.getBlockState(pos.above()).isAir() || !world.getBlockState(pos.above(2)).isAir()) {
            return false;
        }
        return true;
//        return state.getBlock().isTopSolid(state) && state.getBlock().isFullCube(state) && state.getBlock().isOpaqueCube(state) && world.isAirBlock(pos.up()) && world.isAirBlock(pos.up(2));
//        return state.canOcclude();
    }

}
