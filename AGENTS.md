# AGENTS.md

## Project overview

Lost Cities: Ark is an independently developed Minecraft NeoForge 1.21.1 mod built with Java 21 and Gradle. It is derived from The Lost Cities but uses its own mod ID, Java package, resource namespace, build configuration, and release identity. Most behavior is split between Java world-generation code and data-driven JSON assets that describe buildings, city styles, palettes, parts, and related content.

## Repository structure

- `src/main/java/merlin204/lostcitiesark/` contains the mod implementation.
  - `worldgen/` contains terrain and city generation, including the `gen/`, `highway/`, `lost/`, and `street/` subsystems.
  - `config/` contains profiles and generation settings.
  - `api/` contains the public Lost Cities: Ark API that is also packaged into the API jar.
  - `commands/`, `editor/`, and `gui/` contain player-facing tools and configuration screens.
  - `setup/` and `network/` contain NeoForge registration, event wiring, and packets.
  - `datagen/` generates selected resources and tags.
- `src/main/resources/` contains NeoForge metadata, language files, textures, overworld worldgen data, and the built-in Lost Cities: Ark assets under `data/lostcities_ark/lostcities_ark/`.
- `src/generated/resources/` contains generated data resources and is included in the main resource source set.
- `docs/` contains developer and configuration documentation. In particular, `docs/profile_options.md` documents the options exposed by `LostCityProfile`.
- `changelog.txt` records release-facing changes, with the newest version first.
- `build/` and `run/` are generated/local working directories and should not be treated as source.

## Development guidelines

- Keep changes focused and consistent with the existing package and data-asset organization.
- Preserve deterministic world generation. Be especially careful with random-number usage, chunk ordering, caches, shared mutable state, and compatibility of existing worlds.
- Treat identifiers and JSON formats in the built-in assets as public, data-pack-facing interfaces unless a migration is intentional.
- Use Java 21-compatible code. `./gradlew compileJava` is the basic compilation check when one is useful.
- Keep the project independent from The Lost Cities release infrastructure. Do not restore upstream publishing IDs, repository URLs, update endpoints, or remote build scripts.
- Do not edit generated or build output when the corresponding source or generator should be changed instead.

## Testing

Automated tests do not need to be generated or maintained for changes to this project. Testing is always performed visually by a human in Minecraft. Do not add tests merely to accompany an implementation change. Compilation and static checks may still be used to catch basic errors, but they do not replace the human visual verification.

When handing off a change, briefly describe the in-game scenario a human should inspect, including the relevant profile, world-generation mode, asset, command, or GUI flow.

## Documentation and changelog

Documentation under `docs/` must be kept up to date at all times. Any change that affects documented behavior, architecture, configuration, asset formats, or developer workflows must update the relevant documentation in the same change.

Profile-option changes must also update `docs/profile_options.md`, including defaults, valid ranges or values, and behavior. Add a new document when no existing page is an appropriate home, and link important new developer documentation from `README.md`.

Every new feature must add an entry to the current top section of `changelog.txt`. Bug fixes and other user-visible behavior changes should also be recorded there. Keep entries concise and written from the user's perspective.
