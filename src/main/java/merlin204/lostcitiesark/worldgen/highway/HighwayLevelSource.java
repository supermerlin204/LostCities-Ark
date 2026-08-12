package merlin204.lostcitiesark.worldgen.highway;

@FunctionalInterface
public interface HighwayLevelSource {
    int getCityLevel(int chunkX, int chunkZ);
}
