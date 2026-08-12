# Project identity and migration notes

Lost Cities: Ark is an independent NeoForge mod derived from The Lost Cities. It is not wire-compatible or data-pack-compatible with the upstream mod by default, and it does not share upstream publishing configuration.

## Canonical identity

- Display name: `Lost Cities: Ark`
- Mod ID and resource namespace: `lostcities_ark`
- Java root package: `merlin204.lostcitiesark`
- Maven group: `merlin204.lostcitiesark`
- Archive base name: `lostcities-ark`
- Main entry point: `merlin204.lostcitiesark.LostCitiesArk`
- Configuration directory: `config/lostcities_ark/`
- Primary command: `/lostcities_ark`
- Short command alias: `/lcark`

## Compatibility boundary

The identity migration changes registry keys, configured and placed feature IDs, dimensions, loot tables, custom asset registries, tags, saved-data names, network payload IDs, IMC targets, and configuration paths. This prevents accidental collisions when Lost Cities: Ark and The Lost Cities are installed together, but it also means upstream worlds and data packs require an explicit migration before use.

Built-in city assets live below `data/lostcities_ark/lostcities_ark/`. A third-party data pack should use its own namespace and reference built-in assets with fully qualified `lostcities_ark:<path>` resource locations.

Lost Cities: Ark generates only in `minecraft:overworld`. It does not register a dedicated city dimension, dimension type, portal, or special-bed teleport path. Generation is attached to overworld biomes through the NeoForge biome modifier and is also rejected in code for every other dimension.

The mod intentionally overrides Minecraft's normal and Large Biomes overworld
continentalness density functions to reduce vanilla ocean area. This affects
base terrain in all newly generated chunks using those keys, not only city
chunks, and makes same-seed terrain incompatible with vanilla. The implementation
and world/data-pack compatibility boundary are documented in
[`overworld_continentalness.md`](overworld_continentalness.md).

## Build ownership

The build declares NeoForge, mappings, run configurations, access transformers, and artifact metadata locally. It does not load McJtyMods build scripts and contains no inherited CurseForge, Modrinth, GitHub release, issue tracker, update URL, or Maven repository identity. Local Maven publication is available through Gradle's standard `publishToMavenLocal` task.

New publishing integrations must use project-owned account identifiers and URLs. Do not restore identifiers from The Lost Cities.
