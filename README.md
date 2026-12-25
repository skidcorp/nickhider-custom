# Stream Hider

Hides your name, nickname, skin and other players while you stream Minecraft 1.8.9.

This is a modified version of [Deftu's Stream Hider](https://github.com/Deftu/StreamHider). It adds coloured names, only supports 1.8.9, and drops the server, location and chat hiding.

## What it does

### Your nickname
If you use `/nick` on a server like Hypixel, anyone watching your stream can see it, join your lobby, and snipe you. Stream Hider swaps your nickname and skin back to your real username and skin wherever the game shows them. That would be in chat, the tab list, name tags, scoreboards, HUD mods and the OneConfig menu.

You can show a custom name instead if you want to hide your username completely.

### Coloured names
Set **Your name** to "Show a custom name", then use `&` colour codes in **Custom name**. To colour your real name, type it as the custom name. The text after the name keeps its own colour, and codes don't count towards the 16 character limit.

| Code | Colour | Code | Colour | Code | Style |
|---|---|---|---|---|---|
| `&0` | Black | `&8` | Dark gray | `&l` | Bold |
| `&1` | Dark blue | `&9` | Blue | `&o` | Italic |
| `&2` | Dark green | `&a` | Green | `&n` | Underline |
| `&3` | Dark aqua | `&b` | Aqua | `&m` | Strikethrough |
| `&4` | Dark red | `&c` | Red | `&k` | Obfuscated |
| `&5` | Dark purple | `&d` | Light purple | `&r` | Reset |
| `&6` | Gold | `&e` | Yellow | | |
| `&7` | Gray | `&f` | White | | |

`&cRed`, `&b&lBold` and `&6Two&eTone` all work. The names for your other accounts and other players take codes too. The OneConfig menu, simple text HUDs and text boxes show the name without its colour.

When a server says something along the lines of "You are now nicked as", Stream Hider adds that nickname to the nick list automatically.

### Other players
If you turn it on, each player gets a numbered name like "Player 4" that stays the same until you close the game. You can give them default skins too.

### Your own rules
You can add anything else, like your real name or socials. A rule can be plain text or a regex, and you can try your rules in a test box whenever you want. Your rules are only saved on your computer.

### Turning it on and off
Press F10 to turn hiding on or off straight away. You can also have it switch on by itself only while OBS, Streamlabs, XSplit, Twitch Studio, PRISM or Meld is open.

## Requirements
- Minecraft 1.8.9 with Ornithe, like the 1.8.9 Fabric version in OneClient
- [OneConfig][oneconfig]
- Fabric Language Kotlin

Settings are in the OneConfig menu. Run `/streamhider` to open them.

## Building
Run `./gradlew :1.8.9-ornithe:build` with JDK 25. The jar ends up in `versions/1.8.9-ornithe/build/libs`. GitHub Actions also builds it on every push, under the run's artifacts.

---

**This project is licensed under [AGPL-3.0-or-later][agpl]**

**&copy; 2026 Deftu**

[oneconfig]: https://modrinth.com/mod/oneconfig
[agpl]: https://www.gnu.org/licenses/agpl-3.0.en.html
