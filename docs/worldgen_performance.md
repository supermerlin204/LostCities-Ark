# World-generation performance

This document records the reproducible benchmark used for the inter-city hub
optimization and the constraints for future world-generation performance work.

## Profiled bottleneck

The benchmark showed that block materialization was not the leading Lost
Cities: Ark cost. The largest mod-owned fan-out was remote height sampling:

```text
MultiChunk / BuildingInfo
  -> IntercityHighwayPlanner.calculateHub / routePenalty
  -> ApproximateCityPotential
  -> DefaultDimensionInfo.applyHighwayCityConstraints
  -> LostCityTerrainFeature.getHeightmap
  -> NoiseBasedChunkGenerator.getBaseHeight
```

With the default profile, one 128 by 128 chunk highway-planning cell sampled
64 possible hubs. Each eligible sample could expand into vanilla terrain noise
and biome work far away from the chunk currently being generated. JFR did not
show monitor contention or synchronous disk I/O as a material bottleneck, so
the existing generation-neighbourhood locks and saved-data synchronization were
left unchanged.

`IntercityHighwayPlanner` now evaluates the sample with the lowest unsigned
tie-break value first. A potential score is clamped to the known range
`0..1,000,000`. If that sample reaches `1,000,000`, no other sample can beat its
score or tie-break, so it is the same hub that the exhaustive scan would select.
If it does not reach the maximum, the planner performs the original scan in the
original order and reuses the first score. The optimization does not consume
random values, change route geometry, change the saved-data format, or change
the highway cache signature.

## Benchmark manifest

- Minecraft 1.21.1, NeoForge 21.1.248, Java 21
- default Lost Cities: Ark profile
- `optimizedHeightmap = false`, `heightSampleSize = 3`
- seed `-8905964932775818829`
- dedicated development server, no players
- clean world for each measurement
- non-JFR range: chunks `(1000,1000)` through `(1015,1015)`, 256 chunks
- JFR range: chunks `(1000,1000)` through `(1015,1007)`, 128 chunks
- request: `forceload add` using the corresponding block-coordinate bounds
- elapsed time: RCON request write through its synchronous response
- process CPU and memory: Java server process sampled during that interval

JFR used the `profile` settings. On Windows, its repository was first moved to
an ASCII-only path because a repository under the workspace's non-ASCII path
produced empty recordings:

```powershell
jcmd <pid> JFR.configure repositorypath=E:\lcark-jfr-repo
```

## Results

| Measurement | Baseline | Optimized | Change |
| --- | ---: | ---: | ---: |
| 256 chunks, elapsed | 27.865 s | 19.775 s | -29.0% |
| 256 chunks, throughput | 9.187 chunks/s | 12.946 chunks/s | +40.9% |
| 256 chunks, process CPU | 110.391 s | 67.766 s | -38.6% |
| 256 chunks, peak private memory | 2766.1 MiB | 2833.4 MiB | +2.4% |
| 256 chunks, peak working set | 2715.1 MiB | 2778.8 MiB | +2.3% |
| 128 chunks with JFR, elapsed | 32.247 s | 16.761 s | -48.0% |
| 128 chunks with JFR, throughput | 3.969 chunks/s | 7.637 chunks/s | +92.4% |
| 128 chunks with JFR, process CPU | 111.516 s | 84.609 s | -24.1% |
| JFR allocation pressure | about 30.8 GiB | about 18.9 GiB | about -38.6% |
| JFR garbage collections | 71 | 43 | -39.4% |
| JFR total GC pause | 310 ms | 240 ms | -22.6% |
| JFR peak private memory | 2728.3 MiB | 2086.2 MiB | -23.5% |
| JFR peak working set | 2674.7 MiB | 2032.0 MiB | -24.0% |

The two memory measurements disagree on the small non-JFR peak change, so the
result should be interpreted as a CPU/allocation improvement, not as proof that
the steady-state cache footprint is lower. Longer exploration runs are needed
before changing cache sizes or expiry.

In the baseline JFR, `PerlinNoise.getValue`, `ImprovedNoise.p`, and
`Objects.hashCode` accounted for 9.14%, 6.89%, and 6.15% of execution samples.
They fell to 6.85%, 4.20%, and 3.85% respectively. Allocation attributed to
Lost Cities: Ark's `ChunkDriver$S` remained secondary, moving from 1.43% to
2.47% of a much smaller total. This is why the patch targets remote planning
rather than changing chunk mutation or lock ownership.

Recordings are kept as `runs/perf/baseline.jfr` and
`runs/perf/optimized2.jfr` in the local development workspace. `runs/` is not
source and should not be published with the mod.

## Regression checks

Run the planner regression directly or as part of `check`/`build`:

```powershell
.\gradlew.bat highwayPlannerRegression
python tools/chunk_fingerprint.py <world> 1000 1000 1015 1015
```

The Java regression compares the maximum-score fast path with an exhaustive
non-maximum reference for uniform scores, mixed scores, a full-scan fallback,
and negative planning-cell coordinates. It also verifies that the common case
uses one potential query and that fallback reuses the first query.

`chunk_fingerprint.py` reads Anvil data with the Python standard library. It
semantically decodes block-state and biome palettes and separately hashes
heightmaps, block entities, structures, and lighting while excluding timestamps.
During this work, two clean worlds generated from the same optimized code and
seed differed in 29,035 blocks across 87 of the 256 requested chunks. Most
differences were vanilla underground stone variants and ores; biome and
heightmap fingerprints matched. Because the executable was identical, this is
a generation-order determinism risk outside the planner equivalence check, not
evidence that the shortcut selected different hubs. It prevents claiming a
byte-identical whole-world regression and should be investigated separately
before stronger determinism guarantees are made.

## In-game verification

Create a new default-profile world with the benchmark seed and inspect chunks
around block coordinates `(16000, 16000)`. Check buildings and open lots,
inter-city highway endpoints and bends, rail crossings, flooded interiors,
damage, loot-bearing block entities, and chunk borders approached from several
directions. Repeat with a profile whose city potential is frequently below the
maximum so the exhaustive fallback is exercised visually.
