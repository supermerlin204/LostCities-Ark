package merlin204.lostcitiesark.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Replaces persisted overworld biome identities after all biome-driven generation has finished.
 */
public final class OverworldBiomeRewriter {

    private static final float DEEP_FROZEN_OCEAN_MAX_TEMPERATURE = -0.5f;
    private static final float DEEP_COLD_OCEAN_TEMPERATURE_CUTOFF = 0.2f;
    private static final float DEEP_OCEAN_TEMPERATURE_CUTOFF = 0.65f;
    private static final float WARM_OCEAN_TEMPERATURE_CUTOFF = 0.95f;

    private OverworldBiomeRewriter() {
    }

    public static void rewriteToOceans(ServerLevel level, ChunkAccess chunk) {
        if (!Level.OVERWORLD.equals(level.dimension())
                || !containsNonOceanBiome(chunk)) {
            return;
        }

        Registry<Biome> biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        Holder<Biome> frozen = biomes.getHolderOrThrow(Biomes.DEEP_FROZEN_OCEAN);
        Holder<Biome> cold = biomes.getHolderOrThrow(Biomes.DEEP_COLD_OCEAN);
        Holder<Biome> temperate = biomes.getHolderOrThrow(Biomes.DEEP_OCEAN);
        Holder<Biome> lukewarm = biomes.getHolderOrThrow(Biomes.DEEP_LUKEWARM_OCEAN);
        Holder<Biome> warm = biomes.getHolderOrThrow(Biomes.WARM_OCEAN);

        // The resolver reads the still-original cell. LevelChunkSection replaces its
        // palette only after all 64 cells in that section have been resolved.
        chunk.fillBiomesFromNoise((x, y, z, sampler) -> {
            Holder<Biome> original = chunk.getNoiseBiome(x, y, z);
            if (original.is(BiomeTags.IS_OCEAN)) {
                return original;
            }
            float temperature = original.value().getBaseTemperature();
            if (temperature <= DEEP_FROZEN_OCEAN_MAX_TEMPERATURE) {
                return frozen;
            } else if (temperature < DEEP_COLD_OCEAN_TEMPERATURE_CUTOFF) {
                return cold;
            } else if (temperature < DEEP_OCEAN_TEMPERATURE_CUTOFF) {
                return temperate;
            } else if (temperature < WARM_OCEAN_TEMPERATURE_CUTOFF) {
                return lukewarm;
            } else {
                return warm;
            }
        }, level.getChunkSource().randomState().sampler());
        chunk.setUnsaved(true);
    }

    private static boolean containsNonOceanBiome(ChunkAccess chunk) {
        for (LevelChunkSection section : chunk.getSections()) {
            if (section.getBiomes().maybeHas(biome -> !biome.is(BiomeTags.IS_OCEAN))) {
                return true;
            }
        }
        return false;
    }
}
