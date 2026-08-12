# Lost Cities: Ark

Lost Cities: Ark is an independently developed Minecraft city-generation mod based on the source code of [The Lost Cities](https://github.com/McJtyMods/LostCities). It is a separate project, uses the mod ID `lostcities_ark`, and is not an official release or continuation of The Lost Cities.

The project is currently in early development. Its package names, resource namespace, configuration directory, saved-data keys, network channels, commands, and built-in data-pack identifiers are intentionally independent from the upstream mod. Existing The Lost Cities worlds, configurations, add-ons, and data packs are not automatically compatible.

City and building generation runs directly in newly generated chunks of `minecraft:overworld`. Lost Cities: Ark does not register a dedicated city dimension or a bed/portal teleport route. The default profile applies a deterministic 90% city-coverage mask to otherwise eligible land and uses a separate 30% building chance inside those cities, leaving room for streets, parks, and open lots. The mod adds `0.15` to vanilla overworld continentalness, sets the vanilla overworld sea level to Y=140, restores water over submerged roads and open lots, fills submerged building space up to that waterline, and disables `minecraft`-namespace structures. Remaining ocean biomes have a zero city multiplier.

These world-generation overrides change same-seed terrain, coastlines, fluids and structures in newly generated chunks. Existing worlds can develop severe seams at old/new chunk borders, so this version is intended for new worlds. See [Overworld generation overrides](docs/world_generation_overrides.md) and [Overworld continentalness](docs/overworld_continentalness.md) for implementation and compatibility details.

## Platform

- Minecraft 1.21.1
- NeoForge 21.1.248 or newer on the 21.1 release line
- Java 21
- Gradle 8.14.2 through the included wrapper

## Development

Build the mod with:

```powershell
.\gradlew.bat clean build
```

Run a development client with:

```powershell
.\gradlew.bat runClient
```

Release artifacts are written to `build/libs/`. No CurseForge, Modrinth, GitHub release, or remote Maven publication account is configured. Add project-owned publishing identifiers only after the corresponding accounts and projects exist.

Developer documentation:

- [Project identity and migration notes](docs/project_identity.md)
- [Asset system and custom expansions](docs/asset_structure.md)
- [City generation](docs/city_generation.md)
- [Localization](docs/localization.md)
- [Overworld generation overrides](docs/world_generation_overrides.md)
- [Overworld continentalness](docs/overworld_continentalness.md)
- [Profile options](docs/profile_options.md)
- [World-generation thread safety](docs/thread_safety.md)
- [World-generation performance](docs/worldgen_performance.md)
- [Changelog](changelog.txt)

## Attribution

Lost Cities: Ark is derived from The Lost Cities, created by McJty. Thanks to McJty and all contributors to The Lost Cities for the original design and implementation on which this project is based.

This project is independently maintained and must not be represented as an official The Lost Cities build. The original and modified source code remains available under the MIT License; see [LICENSE](LICENSE) for the retained copyright and license notice.
