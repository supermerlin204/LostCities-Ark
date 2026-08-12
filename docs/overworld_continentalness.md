# Overworld continentalness

Lost Cities: Ark deliberately reduces the area occupied by vanilla ocean
biomes in newly generated overworld terrain. This is a base-world-generation
change, not a city-placement filter.

## Implementation

The mod overrides these vanilla density-function registry entries:

- `minecraft:overworld/continents`
- `minecraft:overworld_large_biomes/continents`

Each override reconstructs the corresponding vanilla shifted continentalness
noise and adds a constant `0.15` bias:

```text
arkContinentalness = vanillaContinentalness + 0.15
```

Minecraft uses continentalness for both overworld biome selection and terrain
height splines. Raising it therefore converts some former ocean noise ranges
into coast or inland ranges and raises the associated terrain, rather than
merely relabelling submerged ocean terrain as a land biome. The noise remains
continuous and deterministic, and the operation adds constant work per sample.
The normal and Large Biomes world presets use equivalent overrides with their
respective vanilla noise parameters.

The exact resulting ocean surface percentage is seed- and sample-area-dependent.
The `0.15` value is an explicit tuning constant, not a claim that oceans occupy
a particular fixed percentage of every world.

## Compatibility

This override affects every newly generated chunk that uses Minecraft's vanilla
overworld continentalness density-function keys while the mod is enabled. It is
not limited to chunks containing Lost Cities: Ark cities.

- The same seed no longer produces the same coastline or base terrain as
  unmodified Minecraft.
- Existing chunks are not rewritten. Continuing an existing world can produce
  severe biome, coastline and terrain seams where new chunks meet old chunks.
- Removing the mod and then generating more chunks changes the continentalness
  function back to vanilla and can produce another seam.
- Other world-generation mods or data packs that replace the same two
  `minecraft` density-function entries conflict by resource-pack priority;
  only the highest-priority definition is active.
- Custom dimensions and noise settings that do not reference these vanilla
  keys are unaffected.

Use a new world for normal play and keep a backup before opening an existing
world with this version.

## Data-pack tuning

A higher-priority data pack can replace either JSON under
`data/minecraft/worldgen/density_function/` to choose another bias or restore
the vanilla function. Keep the normal and Large Biomes definitions aligned
unless their different behavior is intentional. Raising the constant reduces
ocean area further; lowering it toward `0.0` restores the vanilla distribution.
Large changes can substantially reshape terrain and should be evaluated across
several fixed seeds before release.

The built-in `standard` Lost Cities: Ark world style separately applies a
`0.0` city multiplier to `#minecraft:is_ocean`. That rule prevents city
generation in the oceans that remain after the continentalness adjustment.
