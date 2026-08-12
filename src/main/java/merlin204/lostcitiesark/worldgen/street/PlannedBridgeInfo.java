package merlin204.lostcitiesark.worldgen.street;

import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.worldgen.lost.Orientation;

/** A deterministic primary-road bridge span between two effective city roads. */
public record PlannedBridgeInfo(
        long id,
        Orientation orientation,
        ChunkCoord minimumEndpoint,
        ChunkCoord maximumEndpoint,
        int gapLength
) {
}
