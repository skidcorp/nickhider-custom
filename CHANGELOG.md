# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.2.0] - 2026-12-26

### Added

- Custom names, alt names and the name prefix for other players can use Minecraft colour codes written with `&`, like `&cRed` or `&b&lBold aqua`.

### Changed

- This is a modified version of Deftu's Stream Hider. It only supports 1.8.9 on Ornithe.

### Removed

- Hiding server addresses, IP addresses and lobby IDs.
- Hiding coordinates, the F3 location lines, waypoints and your computer's username.
- Hiding passwords, private messages, and party and guild chat.

## [1.1.2] - 2026-12-25

### Added

- A Discord link in Mod Menu, which also shows in the mod's settings with OneConfig 1.13.0 or newer.

### Changed

- The Discord button in the Support category now opens the invite directly.

## [1.1.1] - 2026-12-24

### Fixed

- Your skin now updates after switching accounts in game.
- On 1.21 and newer, you keep the skin the server sent if your own fails to download.

## [1.1.0] - 2026-12-24

### Added

- A Support category in the settings, with links to Discord, the bug tracker, Ko-fi and my other mods, plus a button that copies debug info for bug reports.

## [1.0.2] - 2026-12-20

### Changed

- Now needs Fabric Loader 0.19.5 or newer, or 0.20.1 or newer on 26.4.

## [1.0.1] - 2026-12-18

### Changed

- Now needs OneConfig 1.12.1 or newer.
- The 26.4 build now targets 26.4.1.

## [1.0.0] - 2026-12-15

### Added

- Swaps server nicknames back to your real username, or to a custom name, everywhere text is drawn.
- Puts your own skin back on while you're nicked. You can show a default skin instead.
- Applies the skin options to player heads and previews in EvergreenHUD, the OneConfig menu and Essential's menus.
- Adds nicknames to your list when a server says you're nicked.
- Hides server addresses, IP addresses, lobby IDs, coordinates and your computer's username.
- Removes location lines from the F3 screen.
- Hides the same things in OneConfig HUDs, EvergreenHUD included, and swaps your name and head in the OneConfig menu.
- Hides coordinates in Xaero's Minimap and JourneyMap waypoint editors, and in waypoints shared from Xaero's Minimap.
- Hides your other accounts, and can give other players numbered names and default skins.
- Can hide private messages and party or guild chat.
- Shows stars for passwords you type after /login, /register and similar commands.
- Editors for your nicknames, other accounts and your own hiding rules, with a box to test rules.
- A toggle key (F10 by default) and an option to hide only while streaming software is open.
