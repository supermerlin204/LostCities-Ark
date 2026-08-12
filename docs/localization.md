# Lost Cities: Ark localization

Player-facing text is stored in the Minecraft language files under
`src/main/resources/assets/lostcities_ark/lang`. English (`en_us.json`) is the
reference language and Simplified Chinese (`zh_cn.json`) must contain the same
set of static keys.

## Key conventions

- `gui.lostcities_ark.*` covers the world-creation button and configuration screen.
- `command.lostcities_ark.*` covers command success and failure messages.
- `message.lostcities_ark.*` covers other player-facing runtime messages.
- `profile.lostcities_ark.<profile>.*` covers built-in profile names, descriptions,
  extra information, and warnings.
- `worldstyle.lostcities_ark.<style>.name` covers built-in world-style labels.
- `config.lostcities_ark.<category>.<option>.comment` is reserved for profile-option
  help text exposed by `Configuration.Value`.

Use `ComponentFactory.translatable()` for fixed text and pass dynamic values as
format arguments. Do not concatenate resource identifiers, coordinates, file
names, or numbers into a translated sentence.

Profile descriptions and world-style names are data-pack-extensible. Their UI
uses `ComponentFactory.translatableWithFallback()`: built-in values can be
localized, while a profile or world style supplied by another pack remains
readable using its original name or description when no translation key exists.

Literal components remain appropriate for user data, resource identifiers,
numeric input values, symbols, and developer-only log/debug output.
