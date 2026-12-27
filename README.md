# OpenHypixel

**English** | [简体中文](README_zh.md)

An open-source, fully configurable recreation of **Bed Wars**, **SkyWars**, **Duels** and **The Pit** as they were on Hypixel in summer 2020, plus friends and parties, packaged as a single plugin for **Paper 1.8.8** (Java 8).

OpenHypixel builds on [discursion/hypixel2020](https://github.com/discursion/hypixel2020) and [FSOracle/ProjectLegacy](https://github.com/FSOracle/ProjectLegacy). It keeps the 2020 game recreation, the 1.8.8 virtual-client bots and a built-in in-house Watchdog anticheat (the upstream NoCheatPlus is deliberately not shipped), and rebuilds the rest around configuration: server branding, addresses, messages, player counts, bots, maps, the store GUI and anticheat profiles can all be changed without editing code.

- **One plugin, no dependencies.** Drop `OpenHypixel.jar` into `plugins/` and start Paper 1.8.8 on Java 8. No external anticheat, economy, permissions or optimization plugins are required.
- **Bed Wars, SkyWars and Duels templates included.** Solo, Doubles, 3v3v3v3 and 4v4v4v4 Bed Wars maps plus Solo and Teams SkyWars maps are bundled under `maps/`; the fourteen Duels arenas (Classic, Boxing, NoDebuff, Bridge, Sumo, UHC, Blitz, OP, Fist, Arena, Bow, Combo, Parkour, TNT) are baked into templates at startup so a match only copies the world. The Pit world and all lobby worlds are generated on first start.
- **Human-like bots.** Every bot is an emulated 1.8.8 server-side client with its own aim, CPS, bridging, looting, chat and optional cheat profile.

> Not affiliated with Hypixel Inc. or Mojang AB. Hypixel, Minecraft and related names are trademarks of their respective owners.

## Features

### Bed Wars

Solo, Doubles, 3v3v3v3 and 4v4v4v4. Item shop, team upgrades and traps, generators, beds, bed bugs and dream defenders, fireballs, TNT and bridge eggs, `/shout`, and mid-2020 (v1.6) prices.

### SkyWars

Solo and Teams, Normal and Insane. Cages, kits, loot tables, refills, Doom/end phases and spectators.

### Duels

Fourteen 1v1 modes — **Classic, Boxing, NoDebuff, Bridge, Sumo, UHC, Blitz, OP, Fist, Arena, Bow, Combo, Parkour and TNT** — each with its own code-generated arena (ruined courtyard, boxing ring, Nether keep, bridge islands, quartz dojo, grass meadow, mossy courtyard, obsidian temple, wooden yard, sandy colosseum, archery range, combo ring, floating parkour course, stone TNT pit). Arenas are **pre-baked into map templates at startup**, so a match only copies the world folder instead of rebuilding blocks every game. Matches support bots (with `/duels bots <mode> on|off`), a 5-second countdown, kill/forfeit/void wins, and for Bridge: building, goal scoring and block restoration between rounds. UHC, Blitz, OP, Arena, Bow, Combo and TNT duels have **no natural regeneration** (golden apples only); Parkour is a race to the gold pad and Fist/Sumo are ring-outs. After a match players return to the **Duels lobby** to queue again.

### The Pit

A persistent survival-PvP world (`/pit`): kill players for gold, level up, buy perks, and climb the prestige track. Stats (gold, XP, kills, deaths) persist in a SQLite store; the world is ownership-guarded and generated on first start.

### Friends and parties

`/friend` (alias `/f`): add, accept and remove friends, see who's online, and open a `/f` menu. `/party` (alias `/p`): create, invite, kick and disband parties, with `/pchat` party chat and a party list. `/chat` switches the chat channel.

### Bots and player counts

- Bots are real 1.8.8 virtual players with AI: they queue for games, fight, loot, bridge, chat and can use cheat profiles (Kill Aura, Reach, Auto Clicker, Fly, Speed, Scaffold, Velocity, NoFall, Fast Place).
- Bots trickle into waiting games with human-like timing (a per-game target fill time, exponential gaps) and only load when a game exists — they are not spawned in bulk.
- Bot count, queue-fill speed, cheater percentage and name format are configurable (`bots.name-format`, default `BOT_%s`). The global bot skill is adjustable live by ops (`/bot difficulty <0.5-1.5>`, or `bots.difficulty` in config.yml).
- Real players are marked with a red `*` prefix in the tab list, chat and nametags; bots never get it.
- The tab list is per-world: a player in a game sees only that game's participants (never every online player across all worlds); a lobby shows only its own lobby's players. Lobbies are padded with fake tab entries (`core.lobby-fake-tab`, default 70, live `/openhypixel faketab <n>`) so the server looks busy at zero cost — real bots only load inside games.
- Real-player matching is on by default: humans are queued into the same games as other humans. Every player can override it for themselves from the **Personal Settings book** in the Game Menu (Off / server default / On); `/openhypixel match <on|off>` sets the server default. Players with real-player matching off only ever share games with bots and their stats do not count on the leaderboard.
- In a Bed Wars game, right-clicking your team chest (or your ender chest) while holding an item stores it in the chest instead of opening it, with a confirmation message.
- Network player counts on NPCs, menus and scoreboards support three modes: `dynamic` (real online count), `fixed` (a constant number) and `fake` (a Hypixel-sized count with slight drift).

### Built-in Watchdog anticheat

The Watchdog module is a full packet-level anticheat written for 1.8.8, with movement, combat, block, inventory and packet checks. It is entirely built in — no AAC/ACA/ACC, GrimAC or NoCheatPlus integration is needed or bundled.

An **optional** external anticheat, [Nopp](https://github.com/848488489-ff/Nopp-AntiCheat), can be integrated per player: `/anticheat nopp` (requires **Nopp 1.0.3+** and packetevents, and it must actually be loaded — the switch is rejected with a download hint otherwise). Nopp is **opt-in** — nobody is scanned by it unless they choose the nopp mode — and it is deliberately **never trusted for the bots' suspicion score** (it is unstable and covers few checks); our own Watchdog is the single source of truth for "is this player cheating".

Every player has their **own** anticheat setting (ONE setting, shared by the lobby and every game), stored in `plugins/OpenHypixel/anticheat-players.yml`; the server has one shared default (`anticheat.default`) that any single `/play` mode can override (`anticheat.per-game`). Multiple profiles can be combined. Available profiles:

| Profile | Behaviour |
|---|---|
| `none` | **Recorded but never punished**: the checks still run and the violation level is still counted (so the bots' suspicion score catches a cheater even on `none`), but the player is never pulled back, kicked or banned — `none` means "don't interfere", not "don't look". Flight is left alone. |
| `hypixel2020` | 2020 Watchdog profile: every check, the legacy 2020 blind spots, no anti-knockback. |
| `openhypixel` | Strict 1.8.9-style profile: every check plus anti-knockback (`VelocityCheck`). |
| `hypixel2026` | Hypixel2026 profile: **every check is on** (the full strict set, like `openhypixel`) plus the rebuilt 2026 hack-client checks — HitBox, BackTrack, multi-target KillAura, GhostHand, Nuker and ChestAura. Flight is blocked and the legacy 2020 blind spots are off. |
| `vanilla` | Vanilla checks only (flight, creative flight, no-fall); players may fly. |
| `vanilla-edit` | Like `vanilla`, but flight is blocked. |
| `custom` | Only the checks enabled in `anticheat.custom.checks`, with optional legacy gaps. |
| `nopp` | External nopp anticheat integration (optional): requires Nopp 1.0.3+. Our own checks still run and stay the basis of the suspicion score (nopp is unstable and covers few checks). |

The anticheat is built in the spirit of Hypixel's own Watchdog, and the `hypixel2026` profile is an exact rebuild of a 2026 hack client: the client's HitBox (expanded hitbox), BackTrack/FakeLag/LagRange (position rewinding), multi-target KillAura, GhostHand/FreeCam (out-of-reach interaction), Nuker (multi-block mining) and ChestAura (rapid container opening) were reverse-engineered and turned into server-side checks (`FIGHT_HITBOX`, `FIGHT_BACKTRACK`, `FIGHT_MULTITARGET`, `FIGHT_GHOSTHAND`, `BLOCKBREAK_NUKER`, `INVENTORY_CHESTAURA`). Because `hypixel2026` runs **every** check, a cheater using flight, kill aura or any other hack is caught by the same checks as on the strict profiles — the profile is not limited to its six new checks.

Also configurable: the one shared server default (`anticheat.default`), optional per-game overrides (`anticheat.per-game`, e.g. `bedwars_eight_one: [hypixel2026]`), `anticheat.require-permission` (whether players need `openhypixel.anticheat` to change their own mode) and `ban-mode: real|none` (enforce bans/kicks or let cheaters keep playing). The lobby and every game share the same default unless a per-game override says otherwise.

To make the network feel alive, `watchdog.random-ban-bots` (off by default) has the Watchdog catch one bot every few minutes: a real "[WD] ... was banned" alert, the "A player has been removed from your game." message in its game and the Hypixel ban screen all fire. It never bans a real player.

The **anticheat test server** is a **game in the main menu** ("Anticheat Test"): a separate, pure-void world (neither a lobby nor a game) on a stone platform — no terrain, no mobs, no structures, so it never costs anything from the overworld. Join it and try to cheat: your own anticheat profile catches it there exactly like in a real match, without touching the normal lobbies or games. Your inventory is cleared on arrival and filled with a preset test kit (diamond sword, golden apples, bow & arrows, ender pearls, blocks, ...), and your scoreboard and tab list switch to the test server. Dying never dumps you into the main world: you respawn on the platform, and falling off the edge pulls you straight back. Every Watchdog flag is shown to you live with its violation level, both in chat and on the scoreboard. Right-click the **Return to Main Lobby** bed to go back.

### Hypixel2026-style dig handling

The Hypixel2026-style dig handling is always on: a player whose dig speed is continuously wrong (FastBreak) is **marked**, and a marked player's dig is reverted (the block is not actually broken) — scaffold / fast-dig bounce-back.

### Bots react to cheaters

Every in-game bot scans for cheaters once a second: it reads the **highest violation level across every available Watchdog check** for each enemy it can actually see (identified, confidence > 0.4, within 40 blocks), and a player at/above **40 VL** is treated as a suspected cheater. Because the score reads *every* check — not a fixed subset — a cheater is caught no matter which anticheat mode they picked; and because `none` / `nopp` are **not** a bypass, even a player who switched to `none` or `nopp` keeps being checked and scored by our own Watchdog (nopp is never trusted for the score).

When a bot sees a suspected cheater it sometimes **calls it out in English** — a random line from a pool of ~29 ("i think someone is hacking", "bro is cheating", "cmon watchdog, he's cheating", ...), spoken with a 35% chance and a ~60 s cooldown; it stops walking for a moment and 40% of the time it **mentions the player by name** (`@name ...`). 15% of the time it files a `/wdr` report against them. **Human players are the target** — a cheating bot is only called out at a small chance and much less often. A cheater who is clearly off but has **no VL yet** (flying with flight blocked, or a small flag below the threshold) is still called out, in a **new-player voice** ("im kinda new but u definitely hacking", ...) and at a much lower rate. A bot that is dead or spectating **stops talking entirely** (any queued callout is cancelled). In Bed Wars the same intel makes the bot defend earlier against a high-VL enemy, and it shouts **"defend the bed!"** (in English) when its bed is being broken.

### Store GUI

`/store` opens a fully configurable menu. Each product costs the configured currency (Bed Wars coins, SkyWars coins or free). Each product's name, icon, slot, price, description, granted rank and console/player commands are defined in `config.yml`.

### Full configuration

Everything in `plugins/OpenHypixel/config.yml`:

- **Branding** — server name, server address and store address. Defaults are `www.hypixel.net` and `store.hypixel.net`; change them to anything, e.g. `www.fakehypixel.net` and `store.fakehypixel.net`.
- **Tab list** — header/footer templates with `{SERVER}`, `{ADDRESS}`, `{STORE}` placeholders; real players get the red `*` prefix everywhere, bots do not.
- **Scoreboard date** — `real` (today, `MM/dd/yy`), `2020` (summer 2020) or any explicit `MM/dd/yy`.
- **Maps** — rotation and per-map disabling via `maps.rotation` / `maps.disabled`.
- **Bots** — enable/disable, name format, global cap, cheater percentage, lobby bot count, queue fill speed, background games, bot churn on game end.
- **Player counts** — `players.count-mode: dynamic|fixed|fake`.
- **Knockback, ranks, lobby settings, NPC skins and positions**, and more.

## Requirements

| Purpose | Runtime |
|---|---|
| Running the server | **Java 8** (required; the plugin is compiled to Java 8 bytecode and Paper 1.8.8 targets Java 8) |
| Building the plugin | JDK 17 or newer with Gradle 9 (the build targets Java 8 bytecode) |
| Server | **Paper 1.8.8** (tested with build 445), or Spigot 1.8.8 |
| Client | Minecraft 1.8.9 recommended (ViaVersion is optional, see below) |

## Quick start

1. **Get the project**

   Download the latest release or clone the repository.

2. **Add a server jar**

   Put a Paper 1.8.8 server jar at `run/paper-1.8.8-445.jar` (or `run/spigot-1.8.8.jar`). The start script uses Paper when present and never downloads a server jar for you.

3. **Start the server**

   - **Windows:** double-click `start-server.bat`.
   - **Linux / macOS:** run `bash start-server.sh`.

   On each start the script:

   - reuses `build/libs/OpenHypixel.jar` when it is newer than the sources, otherwise builds it with Gradle;
   - copies the plugin to `run/plugins/OpenHypixel.jar` (the **only** plugin it installs) and bundles the maps;
   - on first start, writes `run/server.properties` from `server-defaults/server.properties` (offline mode, `allow-flight=true`, RCON enabled with a random password) and accepts the EULA after you confirm;
   - locates a **Java 8** runtime and launches Paper 1.8.8.

4. **Accept the Minecraft EULA** when prompted the first time (type `y`).

5. **Join `localhost`** in Minecraft 1.8.9. Players connecting from the same machine are made OP automatically (`core.op-local-players: true`), so `/openhypixel` works immediately.

To stop the server, type `stop` in its console.

### Java 8 selection

`start-server.bat` and `start-server.sh` only accept Java 8 (other versions are skipped). They search, in order:

1. `OPENHYPIXEL_JAVA` — full path to a Java 8 `java.exe` / `java` binary;
2. `.tools/jdk*` inside the project folder (e.g. a folder or link named `.tools/jdk8`);
3. the usual Java 8 install folders (Zulu 8, Eclipse Adoptium/Temurin 8, AdoptOpenJDK 8, Oracle `jdk1.8*`, BellSoft Liberica 8, Microsoft OpenJDK 8, `~/.jdks/*8*` on Windows; `/usr/lib/jvm/*8*` and `/usr/libexec/java_home -v 1.8` on Linux/macOS);
4. `JAVA_HOME` and `java` on `PATH`, **only if** they are Java 8.

No machine-specific paths are hard-coded. Extra JVM flags can be passed through `OPENHYPIXEL_JVM_OPTS` (defaults: `-Xms2G -Xmx4G -XX:+UseG1GC`).

### Building manually

```bash
gradle build            # or ./gradlew build
# -> build/libs/OpenHypixel.jar
```

The build requires a JDK 17+ to run Gradle and compiles with `options.release = 8`.

### Optional plugins

OpenHypixel runs completely on its own. If you install **ViaVersion** separately, OpenHypixel detects it (`softdepend: ViaVersion`) and legacy protocol support works alongside the native 1.8.8 checks. No third-party plugin is bundled or required.

## Commands

Use the compass or the NPCs in the lobby to join games. `/help` shows clickable commands in game; `/help 2` shows the admin/bot page.

| Command | Description |
|---|---|
| `/play bedwars_eight_one` | Bed Wars Solo (also `bedwars_eight_two`, `bedwars_four_three`, `bedwars_four_four`) |
| `/play solo_normal` | SkyWars Solo Normal (also `solo_insane`, `teams_normal`, `teams_insane`) |
| `/lobby` | Return to the lobby (aliases `/l`, `/hub`) |
| `/shout <message>` | Bed Wars team-mode shout chat |
| `/store` | Open the server store GUI (alias `/shopgui`) |
| `/report <player>` | Report a player to Watchdog (aliases `/wdr`, `/watchdogreport`) |
| `/anticheat` | Show or switch your personal anticheat profile |
| `/ping` | Show your latency |
| `/setping <ms\|reset>` | Set a simulated server latency for testing (0 = real ping) |
| `/help` / `/help 2` | Clickable command list / bots & Watchdog tools |

### Admin and recording commands

Requires OP or `openhypixel.admin`.

| Command | Description |
|---|---|
| `/openhypixel games` | List running games with IDs and maps |
| `/openhypixel create <mode> [map]` | Start a game on a chosen map |
| `/openhypixel bots <count> [main\|bedwars\|skywars]` | Spawn/remove idle bots in a lobby |
| `/openhypixel start` | Fill a waiting game with bots so it starts now |
| `/openhypixel join <player> <mode>` | Queue a player or bot into a game mode |
| `/openhypixel watch <gameId>` | Spectate a game |
| `/openhypixel npc <id>` | Move a lobby game-mode NPC to your position |
| `/openhypixel fillspeed <x>` | Bot queue fill speed (1 = 20–60 s like 2020) |
| `/openhypixel cheaters <percent>` | Percentage of queue bots that cheat |
| `/openhypixel bots <count>` | Number of idle lobby bots (0 = none) |
| `/openhypixel countmode <fixed\|dynamic\|fake> [count]` | Player count mode shown on NPCs, menus and scoreboards |
| `/openhypixel date <real\|2020\|MM/dd/yy>` | Scoreboard date |
| `/openhypixel rank <player> <rank> [color]` | Set a player's rank |
| `/openhypixel rotation <on\|off>` | Map rotation |
| `/openhypixel banmode <real\|none>` | Watchdog ban/kick enforcement |
| `/openhypixel match <on\|off>` | Match real players together (off = humans only play with bots) |
| `/openhypixel faketab <n>` | Fake players padded into each lobby tab (0 = real lobby bots) |
| `/openhypixel reload` | Reload the configuration |
| `/bot spawn [name] [cheat]` / `/bot list` / `/bot look <name>` / `/bot remove <name\|all>` | Bot tools |
| `/bot difficulty [0.5-1.5]` | Set the global bot skill (op; 1.0 default, 1.5 sweaty) |
| `/wd alerts` / `/wd vl <player>` / `/wd ban <player>` / `/wd announce` | Watchdog staff tools |
| `/wd top` | All-time Watchdog violation leaderboard |
| `/lb <bw\|sw> [stat]` | Player stats leaderboard (wins by default; also kills, finalkills, beds, coins, star / level) |
| `/ping` | Show your latency |
| `/setping <ms\|reset>` | Set a simulated server latency for testing |
| `/store` | Open the server store GUI (alias `/shopgui`) |

### Leaderboards

Players' stats are persisted per real player in `plugins/OpenHypixel/profiles.yml` (wins, kills, final kills, beds broken, coins, star/level for Bed Wars and SkyWars). `/lb <bw|sw> [stat]` lists the top 10 players of a game by wins or another stat; the Game Menu → Personal Settings book shows the same list. The **lobby leaderboard** (`core.leaderboard-display`, on by default) renders the top of the board next to the lobby spawn as invisible armour stands with holographic names, refreshed every minute. Players who turned real-player matching off (they only play with bots) are excluded, so the board only counts games played against other humans.

The **anticheat leaderboard** (`/wd top [mode]`, `/wd resetleaderboard [mode]`) tracks all-time violations in `plugins/OpenHypixel/watchdog-scores.yml` under two mechanisms at once (`anticheat.leaderboard` selects how it is shown):

- `multiplier` (default) — one merged board: each violation is weighted by the multiplier of the strongest active anticheat mode at the time (vanilla 0×, vanilla-edit 0.3×, nopp 0.35×, hypixel2020 0.7×, hypixel2026 / openhypixel 1×) and summed into a single **total score**.
- `separate` — one board per anticheat mode; pass the mode to `/wd top <mode>` (and to `/wd resetleaderboard <mode>` to clear just that board).

### Anticheat commands

Personal settings (every player, `openhypixel.anticheat` required only when `anticheat.require-permission: true`):

| Command | Description |
|---|---|
| `/anticheat` | Show the profile(s) active for you right now |
| `/anticheat <mode[,mode...]>` | Set your own personal setting (one setting, shared by the lobby and every game) |
| `/anticheat reset` | Clear your personal setting and fall back to the shared/per-game default |

Admin subcommands (OP or `openhypixel.admin`):

| Command | Description |
|---|---|
| `/anticheat default <modes>` | Set the shared server default (lobby + every game without an override) |
| `/anticheat default <gameType> <modes>` | Override the shared default for one `/play` mode only (`bedwars_eight_one`, `solo_normal`, ...) |
| `/anticheat default reset <gameType>` | Remove a per-game override (back to the shared default) |
| `/anticheat player <player> <modes\|reset>` | Change another player's personal setting |
| `/anticheat ban <none\|real>` | Ban enforcement mode |
| `/anticheat reload` | Reload the anticheat defaults and personal settings from disk |

Modes are combined with `,` or `+` (e.g. `custom+openhypixel`); `none` must be used alone. `nopp` is only accepted when the external Nopp anticheat is actually installed and loaded (Nopp 1.0.3+); otherwise the switch is rejected with a download hint.

## Configuration

The first start writes `plugins/OpenHypixel/config.yml` with full English comments. Existing files are never overwritten by updates. Main sections:

```yaml
branding:
  server-name: "Hypixel"
  server-address: "www.hypixel.net"
  store-address: "store.hypixel.net"

core:
  date: "real"                  # real | 2020 | MM/dd/yy
  real-player-prefix: "&c* "    # shown on real players only, never on bots
  match-real-players: true      # true = humans match each other; false = humans only play with bots
  simulated-ping: 0             # simulated server latency for /ping and the anticheat (0 = real)
  tab:
    header: "&bYou are playing on &e&l{ADDRESS}"
    footer: "&bRanks, Boosters & MORE! &c&l{STORE}"

players:
  count-mode: dynamic             # dynamic | fixed | fake
  fixed-count: 20000
  fake-count: 98500

bots:
  enabled: true
  only-during-game: false
  name-format: "BOT_%s"           # "" = realistic names only
  max-players: 0                  # 0 = unlimited
  cheater-percent: 0

maps:
  rotation: true
  disabled: []

store:
  mode: real                      # real (coins) | none (free products)

via:
  enabled: true

anticheat:
  default: [openhypixel]           # one shared default (lobby + every game); a player has ONE personal setting
  #per-game:                       # optional: override the shared default for one /play mode only
  #  bedwars_eight_one: [hypixel2026]
  require-permission: false
  ban-mode: real                  # real | none
```

To rebrand the server, for example:

```yaml
branding:
  server-name: "MyServer"
  server-address: "www.fakehypixel.net"
  store-address: "store.fakehypixel.net"
```

## Files and folders

| Path | Purpose |
|---|---|
| `src/main/java/net/openhypixel/` | Plugin source (core, lobby, games, bots, maps, watchdog, store) |
| `src/main/resources/config.yml` | Default configuration with English comments |
| `src/main/resources/plugin.yml` | Plugin descriptor and commands |
| `maps/` | Bundled Bed Wars and SkyWars maps |
| `server-defaults/` | Default `server.properties` and `spigot.yml` used on first start |
| `start-server.bat` / `start-server.sh` | Build-if-needed, install and launch Paper 1.8.8 on Java 8 |
| `run/` | Server directory created locally (ignored by Git): server jar, worlds, `plugins/OpenHypixel/` data |
| `scripts/` | Optional helper scripts (map import, RCON) |

Runtime data in `run/plugins/OpenHypixel/`:

- `config.yml` — main configuration
- `anticheat-players.yml` — per-player anticheat settings
- `profiles.yml`, `pvp-stats.yml` — player profiles and stats
- `watchdog.log` — every anticheat flag
- `lobby-npcs.yml`, `skins.json`, `maps/` — lobby NPCs and installed maps

## Server defaults

`server-defaults/server.properties` is used only when `run/server.properties` does not exist:

- `online-mode=false` — offline mode, intended for local play, bots and LAN testing; set `online-mode=true` before exposing the server publicly;
- `allow-flight=true` — required so anticheat mode changes and lobby flight do not kick players;
- RCON enabled on port 25575 with a random password generated by the start script (used by `scripts/rcon.py`);
- flat world, no Nether, 200 slots, view distance 8.

## Troubleshooting

- **"Java 8 was not found":** install a Java 8 JDK and point `OPENHYPIXEL_JAVA` at its `java`/`java.exe`, or place it under `.tools/jdk8`. The scripts intentionally refuse Java 9+.
- **Gradle build failed:** building needs JDK 17+ and Gradle 9 (`gradle --version`). `start-server` still launches the server on Java 8.
- **"Server jar not found":** put `paper-1.8.8-445.jar` (or `spigot-1.8.8.jar`) in `run/`.
- **Can't connect:** use a Minecraft 1.8.9 client and join `localhost` while the server console shows `Done`.
- **Anticheat kicks you:** check your personal profile with `/anticheat`, or switch to `none` / `vanilla` (which allow flight). The server default is in `config.yml` under `anticheat.default`.

## Credits and license

OpenHypixel is a fork of [discursion/hypixel2020](https://github.com/discursion/hypixel2020) (MIT License) and additionally ports the Duels, The Pit, Friend and Party/Social modules from [FSOracle/ProjectLegacy](https://github.com/FSOracle/ProjectLegacy) (MIT License, `Copyright (c) 2026 discursion`). Every ported file carries the upstream copyright header, and the original MIT copyright and permission notice is preserved in [LICENSE-MIT](LICENSE-MIT); see [LICENSE](LICENSE) for how the MIT portions coexist with this project's Unlicense.

This project's own code and documentation are released into the public domain under **The Unlicense** — see [LICENSE](LICENSE). The world files under `maps/` were built by Hypixel's build team and are not covered by these licenses; Hypixel's names, trademarks, map and game designs, Minecraft/Mojang assets and the Paper/Spigot server are excluded as well.
