# Overworld generation overrides

Lost Cities: Ark intentionally changes several parts of Minecraft 1.21.1 base
world generation. These rules are designed for newly created worlds; no old
world migration or terrain-border compatibility is provided.

## Sea level

The normal, Large Biomes and Amplified vanilla overworld noise settings use a
sea level of Y=140 while the mod is active. The single source of this value is:

```java
LostCityWorldGenSettings.DEFAULT_OVERWORLD_SEA_LEVEL
```

`NoiseGeneratorSettingsMixin` applies the constant from the noise setting's
`seaLevel()` accessor whenever the setting uses Minecraft's overworld noise
shape and water as its default fluid. Consequently aquifers, the noise chunk
generator and Lost Cities profiles whose `seaLevel` is `-1` all observe Y=140.
Minecraft 1.21.1's deprecated `Level#getSeaLevel()` still returns its hardcoded
63 and must not be used for world generation; the project reads
`ChunkGenerator#getSeaLevel()` instead. A custom world preset or data pack with
a different noise shape or default fluid may retain another value; world
creation logs the actual chunk-generator value and warns when it differs.

The value is an exclusive fluid ceiling, matching Minecraft's noise generator:
water occupies blocks whose Y coordinate is lower than 140, and Y=140 is the
first dry block layer. Lost Cities damage replacement, drowned-area clearing,
building flooding and the final surface-water pass all use this same boundary.
This prevents explosion damage or a cleared building column from placing a
source block one block above the otherwise flat ocean surface.

Change the constant and rebuild the mod to tune this project-wide default.
Profile `seaLevel` remains a separate Lost Cities placement override and does
not rewrite Minecraft's base noise settings.

## Persisted overworld biomes

New overworld chunks keep Minecraft's original biome source throughout noise
terrain, surface rules, carvers, biome decoration, initial chunk mob spawning,
and Lost Cities: Ark placement. Once a newly generated chunk has completed
those stages and is promoted to a `LevelChunk`, every non-ocean biome palette
cell is replaced with an ocean biome selected from the original biome's base
temperature:

| Original base temperature | Persisted biome |
|---:|---|
| `<= -0.5` | `minecraft:deep_frozen_ocean` |
| `> -0.5` and `< 0.2` | `minecraft:deep_cold_ocean` |
| `>= 0.2` and `< 0.65` | `minecraft:deep_ocean` |
| `>= 0.65` and `< 0.95` | `minecraft:deep_lukewarm_ocean` |
| `>= 0.95` | `minecraft:warm_ocean` |

Existing ocean biomes are retained. This makes every persisted biome in a new
overworld chunk a member of `#minecraft:is_ocean` while preserving the terrain
shape and placed features selected by the original forest, plains, mountain,
river, cave, or other biome. Performing the replacement at full-chunk load is
important: rewriting during the feature stage would let generation order alter
which neighboring biome features are considered.

The deliberately low cold cutoffs keep broad cool terrain from turning into a
continuous frozen or deep cold ocean. Only original land biomes at or below
`-0.5` become deep frozen ocean, and deep cold ocean stops below `0.2`. Milder
cool terrain becomes ordinary deep ocean. Original ocean cells, including
frozen and deep cold oceans selected by Minecraft's biome source, are not
remapped.

Temperate original terrain becomes deep lukewarm ocean from `0.65`, while hot
terrain becomes warm ocean from `0.95`. These expanded warm ranges make plains,
forests and jungles contribute substantially more warm-water biome area than
the colder mapping, without changing the terrain those original biomes built.

Lost Cities biome multipliers, asset conditions, loot and spawner conditions,
and spawn-biome filters deliberately query the generator's original
`BiomeSource`. The ocean identity visible through F3, commands, ambience and
later natural spawning therefore does not feed back into city layout. The
original-biome query is deterministic and does not load neighboring chunks.

## Default overworld spawn

For newly created worlds using the default landscape, Lost Cities: Ark searches
deterministic chunk rings around the world origin and sets the exact shared
spawn at the active overworld chunk generator's sea level (Y=140 for the
built-in overworld). A candidate is accepted only when the block immediately
below is source water and both the feet and head blocks are air. The first
player is teleported to the center of that exact block after login, avoiding
vanilla spawn-radius displacement and any stale initial `level.dat` value.

Custom biome/city/building spawn filters still constrain X/Z. `spawnBiome`
matches the original terrain biome, not the persisted ocean replacement.
Special landscapes such as floating, space and cavern profiles retain their
existing solid-ground safe-height rules because sea-surface placement is not
valid for those layouts.

## Flooded building interiors

Every generated city or scattered building uses the same sea-level-aware
placement rule. The physical building waterline is the higher of the chunk
generator's sea level and the profile's resolved `seaLevel`. Empty building
space below that level is filled with `minecraft:water`; space at or above it
remains air. This does not depend on the profile's `liquidBlock` or `avoidWater`
values. A profile can therefore raise city water but cannot carve an air column
below the surrounding overworld sea surface.

Flooding is constrained by a deterministic part-space mask:

1. The bottom slice identifies the part footprint. Empty regions connected to
   the part boundary remain exterior; enclosed gaps are retained as footprint.
2. Each footprint column is eligible only below that column's original highest
   structural block, and each individual block is then compared with the
   effective water level. This fills submerged rooms and doorways without
   flooding the portion of a building that rises above the waterline.
3. Palette alternatives are inspected without selecting a random entry, so
   mask construction does not consume or shift the generation random stream.
4. Building preparation, roof clearance and scattered-building terrain
   clearance split their ranges at the waterline. This prevents both submerged
   air columns and above-water flooding, including for fully submerged, crossing
   and fully dry buildings.
5. City and scattered buildings are scanned again after ruins, explosions and
   debris. Air recreated inside an original floor envelope becomes water only
   when its absolute Y coordinate is below the water level.

Roof and secondary parts use the same per-block rule as ordinary floors. Their
submerged empty cells preserve the surrounding water surface, while cells at
or above the waterline remain dry. Solid blocks, block entities and decorations
inside a floor are preserved.

The boundary cases are therefore:

| Building position | Empty cells below water level | Cells at/above water level |
|---|---|---|
| Fully submerged | Water | Not applicable |
| Crosses waterline | Water | Air |
| Fully above water | Not applicable | Air |
| Roof, secondary/front or scattered part | Same per-block rule | Same per-block rule |

The built-in Atlantis profile inherits the world sea level. Existing local
profile JSON that still contains the former value `89` is also safe because the
physical building waterline cannot be lower than the chunk generator's level.

After buildings, streets, parks, fountains, transport parts, damage and debris
have all run, every processed chunk receives one final surface-water pass. For
each column, the pass starts immediately below the physical waterline and moves
down through water, air and any residual `minecraft:structure_void` placement
markers until it reaches the first solid block or the local city ground height.
Air and markers on that surface-connected path become `minecraft:water`; solid
roads, buildings, vegetation and decorations are left untouched. Applying the
pass to both city and non-city chunks also covers bridges, highways, scattered
buildings and city-boundary terrain correction performed by the normal-chunk
path. Stopping at the first solid block prevents the pass from reaching tunnels,
cellars or enclosed natural caves below the surface.

Generated block-entity NBT is checked against the final cached block state
before each chunk-cache commit. If a later flooded part replaces a generated
spawner or container with water, its pending block-entity data is discarded as
well, preventing invalid water-backed block entities when the chunk becomes
fully loaded.

## Vanilla structures

Minecraft structure generation still enters the normal 1.21.1 structure-set
pipeline, but `ChunkGeneratorMixin` rejects every structure whose registry key
uses the `minecraft` namespace before its generation attempt. Villages,
strongholds, monuments, mansions, mineshafts, trial chambers and other vanilla
structures therefore create no starts in new chunks.

Lost Cities: Ark buildings are configured/placed features backed by the mod's
part system, not vanilla `Structure` registry entries, so they remain active.
Structures registered by another mod under a non-`minecraft` namespace are not
blocked. The older city structure-avoidance configuration remains available
for non-vanilla structures selected by a server or data pack, but has no work
to do for disabled vanilla structures.

## Natural fauna

Automatic overworld ecology uses the `lostcities_ark:natural_fish` entity-type
tag as a whitelist. The built-in tag contains cod, salmon, pufferfish and
tropical fish. Data packs can add another fish entity type without changing
code.

Minecraft 1.21.1 registers cod, salmon and pufferfish with
`WaterAnimal.checkSurfaceWaterAnimalSpawnRules`; tropical fish use the same
rule unless their biome explicitly permits any height. `ServerLevel#getSeaLevel()`
still returns vanilla Y=63 even though this project raises the noise-generator
sea level to Y=140, so the vanilla predicate only accepts Y=50 through Y=63.
Lost Cities: Ark adds an OR predicate for the four vanilla fish in actual city
chunks. It removes only that height window: the candidate itself and the block
below must contain water, the block above must be a normal water block, and the
world-border, collision, player-distance, water-ambient mob-cap and group-size
checks remain unchanged. A non-city chunk receives no override and follows the
complete vanilla predicate.

Lost Cities buildings are configured features rather than Minecraft
`Structure` instances, so they do not impose a structure spawn-list exclusion.
Vanilla structure-specific lists are still passed through the natural-spawn
filter described below, although vanilla structures themselves are disabled in
new worlds.

Natural spawning first removes every non-whitelisted entry from the effective
biome or structure spawn list. Spawn-placement and finalization events provide
two additional gates for chunk-generation, structure, patrol, event,
reinforcement, triggered, jockey and mob-summoned paths that do not necessarily
use that list. Drowned, guardians, squid, dolphins, axolotls, ambient creatures,
land animals, monsters and modded non-tagged mobs therefore cannot spawn
automatically in the overworld.

Explicit player or block mechanics remain available: commands, spawn eggs,
buckets, breeding, dispensers, ordinary spawners and trial spawners are not
natural ecology and are not blocked. In particular, Lost Cities building
spawners still follow the profile's `generateSpawners` setting.

## Compatibility

- Use a new world. Existing chunks are not rewritten and old/new boundaries
  can differ substantially because of the sea-level, continentalness and biome
  identity rules.
- Removing the mod restores vanilla sea level and structure generation in later
  chunks, creating another incompatible boundary.
- Mixins are required and use `defaultRequire = 1`, so startup fails clearly if
  a future Minecraft version changes either targeted world-generation method.
- The separate continentalness override remains documented in
  [`overworld_continentalness.md`](overworld_continentalness.md).
