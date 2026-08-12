package merlin204.lostcitiesark.worldgen.highway;

@FunctionalInterface
public interface CityPotential {
    float getPotential(int chunkX, int chunkZ);
}
