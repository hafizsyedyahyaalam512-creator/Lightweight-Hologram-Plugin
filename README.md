# LightweightHologram

A lightweight Spigot plugin for Minecraft 1.8.8 that shows multi-line text holograms in the world using invisible marker ArmorStands. It is built to be cheap on performance: each line is one small marker armor stand, and the spacing between lines is derived from the hologram's height.

## Features

- Create holograms with your own ID: `/holo create <id> ...` (no auto-generated IDs)
- Set each hologram's height (vertical spread of its lines), at creation or later with `/holo setheight`
- Change any single line later: `/holo edit <id> <line> <text>` (line 1 = first line)
- Reload all holograms from disk: `/holo reload` (useful after editing `holograms.yml` by hand)
- Copy a hologram under a new ID: `/holo copy <id> <newid>`
- Teleport to a hologram: `/holo pv <id>`
- Chat color codes work in every line: `&a` green, `&c` red, `&l` bold, `&6` gold, etc.
- Multi-line text using `;` as the line separator
- `%player_name%` is replaced with the player's name (stored when the hologram is created/edited)
- Holograms persist across restarts (`plugins/LightweightHologram/holograms.yml`), auto-saved every 5 minutes
- Non-admin players cannot break/place blocks within 1.5 blocks of a hologram

## Requirements

- Spigot 1.8.8 server (runs on Java 8; the plugin is compiled for Java 8)
- To build from source: a JDK with `javac --release 8` (JDK 17+ works) and the Spigot 1.8.8 jar placed at `libs/spigot.jar`

## Build

1. Put your Spigot 1.8.8 server jar in `libs/spigot.jar`
2. Run `build.bat` (double-click it, or run it in that folder)
3. The plugin jar is created at `out/LightweightHologram-1.0.0.jar`

`pom.xml` is included for Maven users (`mvn package`), but `build.bat` is the tested path on Windows.

## Install

1. Copy `LightweightHologram-1.0.0.jar` into the server's `plugins/` folder
2. Restart the server
3. Use the `/holo` commands — you need the `hologram.admin` permission (default: op)

## Commands

| Command | Description |
| --- | --- |
| `/holo create <id> <text1;text2>` | Create a hologram at your location with a custom ID |
| `/holo create <id> <height> <text1;text2>` | Create with a custom ID and height (in blocks) |
| `/holo delete [id]` | Delete a hologram (nearest one if no ID given) |
| `/holo list` | List all holograms and their lines (with line numbers) |
| `/holo edit <id> <line> <text>` | Replace one line (line 1 = first line) |
| `/holo setheight <id> <height>` | Change a hologram's height |
| `/holo reload` | Reload all holograms from `holograms.yml` |
| `/holo copy <id> <newid>` | Copy a hologram under a new ID |
| `/holo pv <id>` | Teleport to a hologram |

`/holo` also works as `/hologram` and `/holograms`.

The first argument after `create` is always the ID — there is no auto-ID mode. Height is optional: if the second argument is a number it is used as the height, otherwise it is the start of the text.

## Examples

Create a 2-line hologram with the ID `welcome`:

```
/holo welcome &aWelcome to &6My Server! ; &eClick here to join
```

Create a taller hologram (height 2 blocks, 2 lines):

```
/holo notice 2 &cServer down for maintenance ; &eBack soon!
```

Change line 2 of the `welcome` hologram:

```
/holo edit welcome 2 &aEnjoy your stay!
```

Change the height of `welcome` to 1.5 blocks:

```
/holo setheight welcome 1.5
```

Copy `welcome` to a new ID `welcome2` (same position, lines, and height):

```
/holo copy welcome welcome2
```

Teleport to the `notice` hologram:

```
/holo pv notice
```

Reload everything from `holograms.yml` (for example after editing that file by hand):

```
/holo reload
```

Delete the `welcome` hologram (or delete the nearest one with just `/holo delete`):

```
/holo delete welcome
```

## Colors and formatting

Use `&` codes exactly like in chat/config files: `&a` green, `&c` red, `&l` bold, `&m` strikethrough, `&6` gold, `&7` gray, etc. Separate lines with `;` (semicolon).

`%player_name%` is replaced with the name of the player who ran the command when the hologram is created or edited — it is static (not re-evaluated per viewer).

## Configuration

`config.yml` (created in the plugin folder on first launch):

- `settings.save-interval-ticks` — how often holograms are saved to disk (default 6000 = 5 minutes)

Holograms themselves are stored in `plugins/LightweightHologram/holograms.yml` (location, lines, height). You normally don't need to edit it by hand.

## Project structure

```
src/main/java/com/yahya/hologram/
  LightweightHologramPlugin.java   plugin main class (enable/disable, auto-save)
  HologramCommand.java             /holo commands: create, delete, list, edit, setheight
  HologramManager.java             storage in holograms.yml, create/delete/lookup
  Hologram.java                    one hologram: lines, height, armor stands
  HologramProtectionListener.java  block protection near holograms
src/main/resources/
  plugin.yml                       plugin metadata and command registration
  config.yml                       settings
build.bat                          builds the jar (javac --release 8 + jar)
pom.xml                            Maven build (optional)
```

## What is committed vs. not

Committed: all source files, `plugin.yml`, `config.yml`, `build.bat`, `pom.xml`, this README, and `.gitignore`.

Not committed: `out/` (the built jar — rebuild with `build.bat`) and `libs/spigot.jar` (third-party, not included). To distribute a ready jar, attach it to a GitHub Release instead of committing it to the repo.
