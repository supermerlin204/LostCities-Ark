package merlin204.lostcitiesark.worldgen.highway;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class IntercityHighwayPlannerRegression {

    private static final int SAMPLE_COUNT = 64;
    private static final HighwayPlannerSettings SETTINGS = new HighwayPlannerSettings(
            32, 4, 0.2f, 0, 0, 32, 1, 0, 0.0f, 4, 0);

    private IntercityHighwayPlannerRegression() {
    }

    public static void main(String[] args) {
        checkAllMaximumScores(0, 0);
        checkAllMaximumScores(-3, 5);
        checkMixedMaximumScores();
        checkExhaustiveFallback();
    }

    private static void checkAllMaximumScores(int cellX, int cellZ) {
        AtomicInteger fastQueries = new AtomicInteger();
        HighwayHub fast = planner((chunkX, chunkZ) -> {
            fastQueries.incrementAndGet();
            return 1.0f;
        }).getHub(cellX, cellZ).orElseThrow();

        AtomicInteger exhaustiveQueries = new AtomicInteger();
        HighwayHub exhaustive = planner((chunkX, chunkZ) -> {
            exhaustiveQueries.incrementAndGet();
            return 0.75f;
        }).getHub(cellX, cellZ).orElseThrow();

        requireSamePosition(fast, exhaustive, "all-maximum selection");
        require(fastQueries.get() == 1, "all-maximum fast path should query one potential");
        require(exhaustiveQueries.get() == SAMPLE_COUNT, "non-maximum reference should query every sample");
    }

    private static void checkMixedMaximumScores() {
        HighwayHub preferred = planner((chunkX, chunkZ) -> 1.0f).getHub(0, 0).orElseThrow();
        AtomicInteger fastQueries = new AtomicInteger();
        HighwayHub fast = planner((chunkX, chunkZ) -> {
            fastQueries.incrementAndGet();
            return isPosition(preferred, chunkX, chunkZ) ? 1.0f : coordinateScore(chunkX, chunkZ);
        }).getHub(0, 0).orElseThrow();

        AtomicInteger exhaustiveQueries = new AtomicInteger();
        HighwayHub exhaustive = planner((chunkX, chunkZ) -> {
            exhaustiveQueries.incrementAndGet();
            return isPosition(preferred, chunkX, chunkZ) ? 0.95f : coordinateScore(chunkX, chunkZ);
        }).getHub(0, 0).orElseThrow();

        requireSamePosition(fast, exhaustive, "mixed maximum selection");
        require(fastQueries.get() == 1, "preferred maximum should use the fast path");
        require(exhaustiveQueries.get() == SAMPLE_COUNT, "mixed reference should scan every sample");
    }

    private static void checkExhaustiveFallback() {
        List<Sample> samples = new ArrayList<>();
        HighwayHub preferred = planner((chunkX, chunkZ) -> {
            samples.add(new Sample(chunkX, chunkZ));
            return 0.75f;
        }).getHub(0, 0).orElseThrow();
        Sample maximum = samples.stream()
                .filter(sample -> !isPosition(preferred, sample.chunkX(), sample.chunkZ()))
                .findFirst()
                .orElseThrow();

        AtomicInteger fastQueries = new AtomicInteger();
        HighwayHub fast = planner((chunkX, chunkZ) -> {
            fastQueries.incrementAndGet();
            if (isPosition(preferred, chunkX, chunkZ)) {
                return 0.0f;
            }
            return maximum.matches(chunkX, chunkZ) ? 1.0f : 0.1f;
        }).getHub(0, 0).orElseThrow();

        HighwayHub exhaustive = planner((chunkX, chunkZ) -> {
            if (isPosition(preferred, chunkX, chunkZ)) {
                return 0.0f;
            }
            return maximum.matches(chunkX, chunkZ) ? 0.9f : 0.1f;
        }).getHub(0, 0).orElseThrow();

        requireSamePosition(fast, exhaustive, "fallback selection");
        require(fastQueries.get() == SAMPLE_COUNT, "fallback should reuse the preferred query during the full scan");
    }

    private static IntercityHighwayPlanner planner(CityPotential potential) {
        return new IntercityHighwayPlanner(0x5a17c9e32b4d601fL, "minecraft:overworld", SETTINGS, potential);
    }

    private static float coordinateScore(int chunkX, int chunkZ) {
        long mixed = (long) chunkX * 0x9e3779b97f4a7c15L ^ (long) chunkZ * 0xc2b2ae3d27d4eb4fL;
        mixed ^= mixed >>> 33;
        return Math.floorMod(mixed, 800L) / 1000.0f;
    }

    private static boolean isPosition(HighwayHub hub, int chunkX, int chunkZ) {
        return hub.chunkX() == chunkX && hub.chunkZ() == chunkZ;
    }

    private static void requireSamePosition(HighwayHub actual, HighwayHub expected, String scenario) {
        require(actual.chunkX() == expected.chunkX() && actual.chunkZ() == expected.chunkZ(),
                scenario + " changed the selected hub from " + expected + " to " + actual);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private record Sample(int chunkX, int chunkZ) {
        boolean matches(int x, int z) {
            return chunkX == x && chunkZ == z;
        }
    }
}
