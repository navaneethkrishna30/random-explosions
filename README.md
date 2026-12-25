<img src="src/main/resources/assets/random-explosions/icon.png" width="128" align="right" alt="Logo: a lit block of TNT">

# Random Explosions

Lit TNT, creepers or charged creepers keep appearing on you. Run, or use them. Try to beat Minecraft anyway.

A Fabric mod for Minecraft 26.3 and newer. Only the server needs it, together with [Fabric API](https://modrinth.com/mod/fabric-api). It also works in singleplayer. Players who have a challenge mod installed see at the top right who has which explosion.

It replaces Surprise TNT. Remove that mod first.

## The six challenges

| | Timer (default: every 20 s) | Random (default: 1 in 60 each second, about once a minute) |
|---|---|---|
| TNT | `tnt-timer` | `tnt-random` |
| Creeper | `creeper-timer` | `creeper-random` |
| Charged creeper | `charged-creeper-timer` | `charged-creeper-random` |

Each is a challenge of its own, so every player can have a different one, or several at once.

- Everything appears already lit and explodes after 4 seconds. Creepers get the same 4 seconds, not their usual 1.5.
- A timer hits all its players at the same moment. A random one rolls for each player separately.
- Spectators and dead players get none.
- Creepers don't exist on Peaceful, so use Easy or harder.

## Commands

All are off until an operator starts them. `<type>` is `tnt`, `creeper` or `charged-creeper`.

| Command | What it does |
|---|---|
| `/explosions` | Shows all six with their settings and players |
| `/explosions <type> timer` | On for everyone. `random` works the same way |
| `/explosions <type> timer <seconds>` | Sets the time between two, and starts it for everyone if it is off |
| `/explosions <type> random <one_in>` | Sets the chance per second (60 means 1 in 60), and starts it for everyone if it is off |
| `/explosions <type> timer <seconds> <players>` | The same for these players only. More can be added the same way |
| `/explosions stop` | Stops all six |
| `/explosions stop <players>` | Frees these players |

`<players>` is a name, or a selector such as `@r` for a random player or `@a[distance=..50]`. For a list, repeat the command for each player.

`/challenge start`, `stop`, `pause`, `resume` and `set` work too, for example `/challenge start creeper-random Alex` or `/challenge set tnt-timer 30`.

Players who share a challenge share its seconds or chance. The settings are saved with the world, so a start without a number uses the last one.

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`.

## More challenges

This mod is part of [Panic's Challenges](https://github.com/navaneethkrishna30/panics-challenges), a modpack with all of them.

## License

[MIT](LICENSE.txt). You can freely use, copy, change and share this mod, also in your own mods, modpacks and videos. In return, credit it with a link to this repository: <https://github.com/navaneethkrishna30/random-explosions>. The license text has that link, so keep the text with every copy.
