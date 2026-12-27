# OpenHypixel

[English](README.md) | **简体中文**

一个开源、全配置化的 **Bed Wars**、**SkyWars**、**Duels** 与 **The Pit** 复刻项目，还原 2020 年夏季 Hypixel 的玩法，外加好友与队伍系统，以单个插件的形式运行在 **Paper 1.8.8**（Java 8）上。

OpenHypixel 基于 [discursion/hypixel2020](https://github.com/discursion/hypixel2020) 与 [FSOracle/ProjectLegacy](https://github.com/FSOracle/ProjectLegacy) 构建，保留 2020 年的游戏复刻、1.8.8 虚拟客户端 Bot 与内置自研 Watchdog 反作弊（上游的 NoCheatPlus 有意不引入），并围绕配置化进行了重构：服务器品牌、地址、消息、玩家数量、Bot、地图、商店 GUI 和反作弊配置都可以在不修改代码的情况下调整。

- **单个插件，无外部依赖。** 只需把 `OpenHypixel.jar` 放进 `plugins/`，在 Java 8 上启动 Paper 1.8.8 即可。不需要额外的反作弊、经济、权限或优化插件。
- **内置 Bed Wars、SkyWars 与 Duels 地图。** `maps/` 目录包含 Bed Wars 单挑、双人、3v3v3v3、4v4v4v4 以及 SkyWars 单人和团队地图；十四个 Duels 竞技场（Classic、Boxing、NoDebuff、Bridge、Sumo、UHC、Blitz、OP、Fist、Arena、Bow、Combo、Parkour、TNT）在启动时烘焙成地图模板，对局只需复制世界。Pit 世界与所有大厅世界在首次启动时自动生成。
- **拟人化 Bot。** 每个 Bot 都是模拟的 1.8.8 服务端客户端，拥有独立的瞄准、CPS、搭桥、搜刮、聊天行为和可选的作弊配置。

> 本项目与 Hypixel Inc. 及 Mojang AB 无关。Hypixel、Minecraft 及相关名称归各自权利人所有。

## 功能特性

### Bed Wars

支持单挑（Solo）、双人（Doubles）、3v3v3v3 和 4v4v4v4。包含物品商店、团队升级与陷阱、资源生成点、床、蠹虫与梦境守卫、火球、TNT、搭桥蛋、`/shout`，以及 2020 年中期（v1.6）的价格。

### SkyWars

支持单人与团队、普通（Normal）与疯狂（Insane）模式。包含笼子、职业（Kits）、战利品表、补给（Refills）、末日/终局阶段以及观战。

### Duels

十四个 1v1 模式——**Classic、Boxing、NoDebuff、Bridge、Sumo、UHC、Blitz、OP、Fist、Arena、Bow、Combo、Parkour、TNT**——各有独立代码生成的竞技场（废墟庭院、拳击台、下界要塞、搭桥岛屿、石英道场、草地、苔藓庭院、黑曜石神殿、木台、沙岩斗兽场、射箭场、连击环、浮空跑酷道、石制 TNT 坑）。竞技场在**启动时预烘焙成地图模板**，对局只需复制世界文件夹，而不是每局重建方块。对局支持 Bot（`/duels bots <mode> on|off`）、5 秒倒计时、击杀/弃权/掉出判胜；Bridge 额外支持搭桥、进球得分和回合间方块还原。UHC、Blitz、OP、Arena、Bow、Combo、TNT 决斗**无自然回血**（仅金苹果回血）；Parkour 是抢先抵达金台的竞速，Fist/Sumo 为击出擂台。对局结束后玩家回到 **Duels 大厅**继续排队。

### The Pit

一个持久化的生存 PvP 世界（`/pit`）：击杀玩家赚金币、升级、购买技能，冲击声望段位。统计（金币、XP、击杀、死亡）持久化在 SQLite 存储中；世界有所有权守卫并在首次启动时生成。

### 好友与队伍

`/friend`（别名 `/f`）：添加、接受、删除好友，查看在线状态，打开 `/f` 菜单。`/party`（别名 `/p`）：创建、邀请、踢出、解散队伍，`/pchat` 队伍聊天与队伍列表。`/chat` 切换聊天频道。

### Bot 与玩家数量

- Bot 是真正的 1.8.8 虚拟玩家，具备 AI：会排队进入对局、战斗、搜刮、搭桥、聊天，并可使用作弊配置（Kill Aura、Reach、Auto Clicker、Fly、Speed、Scaffold、Velocity、NoFall、Fast Place）。
- Bot 以类似真人的节奏涓流进入等待中的对局（每个对局有目标填充时间，指数间隔），只在有对局时按需生成，不会一次性批量生成。
- Bot 数量、排队填充速度、作弊比例和名称格式均可配置（`bots.name-format`，默认 `BOT_%s`）。全局 Bot 强度可由 OP 实时调整（`/bot difficulty <0.5-1.5>`，或 config.yml 的 `bots.difficulty`）。
- 真实玩家在 Tab 列表、聊天和头顶名称前会带有红色 `*` 前缀；Bot 永远不会带此前缀。
- Tab 列表按世界隔离：对局中的玩家只看到该对局内的参与者（不会看到所有在线玩家）；大厅只显示本大厅的玩家。大厅 Tab 列表会用伪装条目填充（`core.lobby-fake-tab`，默认 70，实时命令 `/openhypixel faketab <n>`），让服务器看起来人很多但零成本——真正的 Bot 只在进入对局时才加载。
- 真人匹配默认开启：真人玩家会被排入有真人玩家的对局。每个玩家都可以在**游戏菜单的「个人设置」书**里单独覆盖（关 / 跟随服务器默认 / 开）；`/openhypixel match <on|off>` 设置服务器默认。关闭真人匹配的玩家只会与 Bot 同场，且其战绩不计入排行榜。
- Bed Wars 对局中，手持物品右键点击自己队伍的箱子（或末影箱）会把物品存入其中并提示，而不是打开箱子。
- NPC、菜单和计分板上的网络玩家数量支持三种模式：`dynamic`（真实在线人数）、`fixed`（固定数值）、`fake`（接近 Hypixel 规模的模拟人数，带轻微浮动）。

### 内置 Watchdog 反作弊

Watchdog 模块是专为 1.8.8 编写的完整数据包级反作弊，包含移动、战斗、方块、背包和封包检查。全部内置——不需要也不捆绑 AAC/ACA/ACC、GrimAC 或 NoCheatPlus。

可选的**外部反作弊 [Nopp](https://github.com/848488489-ff/Nopp-AntiCheat)** 可以按玩家集成：`/anticheat nopp`（需要 **Nopp 1.0.3+** 与 packetevents，且必须真正加载——否则切换会被拒绝并提示下载地址）。Nopp 是**选择加入（opt-in）**——除非玩家选择了 nopp 模式，否则它不会扫描任何人——并且**从不作为 Bot 怀疑评分的依据**（它不稳定、检查少）；我们自己的 Watchdog 才是「该玩家是否作弊」的唯一判定来源。

每个玩家都有**独立**的反作弊设置（**一个设置**，大厅与所有玩法共用），保存在 `plugins/OpenHypixel/anticheat-players.yml`；服务器有一个共享默认（`anticheat.default`），任何单个 `/play` 玩法都可以覆盖它（`anticheat.per-game`）。多个配置可以组合使用。可用配置如下：

| 配置 | 行为 |
|---|---|
| `none` | **只记录、不惩罚**：检查仍会运行、违规等级仍会累计（所以即使切到 `none`，Bot 的怀疑评分也能抓到作弊者），但玩家**永远不会被拉回、踢出或封禁**——`none` 的意思是「不干预」，而不是「不看」。飞行不受影响。 |
| `hypixel2020` | 2020 年 Watchdog 配置：启用全部检查、保留 2020 年旧版盲区、无反击退检查。 |
| `openhypixel` | 严格的 1.8.9 风格配置：启用全部检查并包含反击退（`VelocityCheck`）。 |
| `hypixel2026` | Hypixel2026 配置：**启用全部检查**（完整严格检查集，同 `openhypixel`），并叠加还原的 2026 年作弊客户端检查 —— HitBox、BackTrack、多目标 KillAura、GhostHand、Nuker 与 ChestAura。禁止飞行，无 2020 旧版盲区。 |
| `vanilla` | 仅原版检查（飞行、创造飞行、NoFall）；允许玩家飞行。 |
| `vanilla-edit` | 类似 `vanilla`，但禁止飞行。 |
| `custom` | 仅启用 `anticheat.custom.checks` 中列出的检查，并可选开启旧版盲区。 |
| `nopp` | 外部 nopp 反作弊集成（可选）：需要 Nopp 1.0.3+。我们自己的检查仍会运行，并继续作为怀疑评分的依据（nopp 不稳定、检查少）。 |

反作弊遵循 Hypixel 自家 Watchdog 的设计，`hypixel2026` 配置是对一个 2026 年作弊客户端的精确还原：客户端的 HitBox（扩大碰撞箱）、BackTrack/FakeLag/LagRange（位置回退）、多目标 KillAura、GhostHand/FreeCam（超距交互）、Nuker（多方向挖掘）与 ChestAura（快速开箱）行为被逆向分析后转写为服务端检查（`FIGHT_HITBOX`、`FIGHT_BACKTRACK`、`FIGHT_MULTITARGET`、`FIGHT_GHOSTHAND`、`BLOCKBREAK_NUKER`、`INVENTORY_CHESTAURA`）。由于 `hypixel2026` 运行**所有**检查，使用飞行、杀戮光环或任何其他作弊方式的作弊者都会被与严格配置相同的检查抓住——该配置并不局限于这六个新检查。

其他可配置项：一个共享服务器默认（`anticheat.default`）、可选的按玩法覆盖（`anticheat.per-game`，例如 `bedwars_eight_one: [hypixel2026]`）、`anticheat.require-permission`（玩家更改自己的模式是否需要 `openhypixel.anticheat` 权限）、`ban-mode: real|none`（是否执行封禁/踢出，或允许作弊者继续游玩）。大厅与所有玩法共用同一个默认，除非某个玩法有覆盖。

为了让网络更有真实感，`watchdog.random-ban-bots`（默认关闭）会让 Watchdog 每隔几分钟「抓住」一个 Bot 并封禁：会触发真实的「[WD] ... 已被封禁」公告、其所在对局的「一名玩家已被移出对局」提示和 Hypixel 封禁界面。它永远不会封禁真人玩家。

**反作弊测试服务器**是**主菜单里的一个玩法**（「Anticheat Test」）：一个独立的**纯虚空世界**（既不是大厅也不是对局），建在石制平台上——没有地形、没有生物、没有结构，完全不占用主世界资源。加入后试着作弊：你自己的反作弊配置会在那里像真实对局一样抓住你，而不影响正常大厅/对局。进入时物品栏会被清空并换成一套预设测试物品（钻石剑、金苹果、弓与箭、末影珍珠、方块……），计分板和 Tab 列表也会切换到测试服务器。死亡不会把你丢回主世界：你会重生在平台上，掉下平台边缘也会被直接拉回。每次 Watchdog 标记都会实时显示给你（聊天 + 计分板，含违规等级 VL）。右键 **Return to Main Lobby** 床即可返回大厅。

### Hypixel2026 风格挖掘处理

Hypixel2026 风格的挖掘处理始终开启：挖掘速度**连续不对**（FastBreak）的玩家会被**标记**，被标记玩家的挖掘会被回弹（方块实际不会被挖掉）——速搭 / 快速挖掘反弹。

### Bot 会举报作弊者

每个对局内的 Bot 每秒扫描一次作弊者：对它能真正看到的每个敌人（已识别、置信度 > 0.4、40 格以内），读取其**所有可用 Watchdog 检查中的最高违规等级（VL）**，**VL ≥ 40** 即视为疑似作弊者。由于评分读取的是*所有*检查——而非固定子集——无论作弊者选了哪种反作弊模式都能被抓住；又因为 `none` / `nopp` **不是豁免**，即使切到 `none` 或 `nopp` 的玩家也仍会被我们自己的 Watchdog 检查并评分（nopp 从不作为评分依据）。

当 Bot 看到疑似作弊者时，有时会用**英文喊话**：从约 29 条词库中随机抽一句（如 "i think someone is hacking"、"bro is cheating"、"cmon watchdog, he's cheating"……），35% 概率、约 60 秒冷却；它会停下脚步片刻，并有 40% 概率**@该玩家**（`@名字 ...`）。另有 15% 概率对该玩家执行 `/wdr` 举报。**目标是人类玩家**——作弊的机器人玩家只会被小概率、更低频率地喊。作弊者明显异常但**还没有 VL**（在禁飞环境飞行，或低于阈值的小额标记）时，也会被**伪装新手**喊话（"im kinda new but u definitely hacking"……），频率更低。Bot 死亡或旁观时**完全停止发言**（任何排队中的喊话都会被取消）。Bed Wars 中同样的情报会让 Bot 对高 VL 敌人更早防御，并在床被拆时用英文喊 **"defend the bed!"**。

### 商店 GUI

`/store` 打开一个完全可配置的菜单。每个商品需要消耗配置的货币（Bed Wars 金币、SkyWars 金币或免费）。每个商品的名称、图标、槽位、价格、描述、授予的权限组以及控制台/玩家命令都在 `config.yml` 中定义。

### 全配置化

所有配置都在 `plugins/OpenHypixel/config.yml` 中：

- **品牌** —— 服务器名称、服务器地址和商店地址。默认为 `www.hypixel.net` 和 `store.hypixel.net`，可任意修改，例如 `www.fakehypixel.net` 和 `store.fakehypixel.net`。
- **Tab 列表** —— 页眉/页脚模板支持 `{SERVER}`、`{ADDRESS}`、`{STORE}` 占位符；真实玩家处处带红色 `*` 前缀，Bot 不带。
- **计分板日期** —— `real`（当天日期，`MM/dd/yy`）、`2020`（2020 年夏季）或任意指定日期（`MM/dd/yy`）。
- **地图** —— 通过 `maps.rotation` / `maps.disabled` 控制轮换和禁用指定地图。
- **Bot** —— 开关、名称格式、全局上限、作弊比例、大厅 Bot 数量、排队填充速度、后台对局、对局结束后 Bot 去向。
- **玩家数量** —— `players.count-mode: dynamic|fixed|fake`。
- **击退、权限组、大厅设置、NPC 皮肤与位置**等。

## 运行环境

| 用途 | 版本要求 |
|---|---|
| 运行服务器 | **Java 8**（必需；插件编译为 Java 8 字节码，Paper 1.8.8 原生运行于 Java 8） |
| 构建插件 | JDK 17 或更高版本 + Gradle 9（编译目标为 Java 8 字节码） |
| 服务端 | **Paper 1.8.8**（已在 build 445 上测试）或 Spigot 1.8.8 |
| 客户端 | 推荐 Minecraft 1.8.9（ViaVersion 为可选项，见下文） |

## 快速开始

1. **获取项目**

   下载最新 Release，或克隆本仓库。

2. **放入服务端 jar**

   将 Paper 1.8.8 服务端 jar 放到 `run/paper-1.8.8-445.jar`（或 `run/spigot-1.8.8.jar`）。存在 Paper 时启动脚本会优先使用 Paper；脚本不会替你下载服务端 jar。

3. **启动服务器**

   - **Windows：** 双击 `start-server.bat`。
   - **Linux / macOS：** 运行 `bash start-server.sh`。

   每次启动时脚本会：

   - 当 `build/libs/OpenHypixel.jar` 比源码新时直接复用，否则调用 Gradle 重新构建；
   - 将插件复制为 `run/plugins/OpenHypixel.jar`（这是脚本安装的**唯一**插件）并部署地图；
   - 首次启动时根据 `server-defaults/server.properties` 生成 `run/server.properties`（离线模式、`allow-flight=true`、RCON 开启并生成随机密码），并在你确认后写入 EULA 同意记录；
   - 查找 **Java 8** 运行时并启动 Paper 1.8.8。

4. **首次启动时同意 Minecraft EULA**（输入 `y`）。

5. **用 Minecraft 1.8.9 加入 `localhost`。** 本机连接的玩家会自动获得 OP（`core.op-local-players: true`），可立即使用 `/openhypixel`。

停止服务器：在控制台输入 `stop`。

### Java 8 查找顺序

`start-server.bat` 与 `start-server.sh` 只接受 Java 8（其他版本会被跳过），查找顺序为：

1. `OPENHYPIXEL_JAVA` —— Java 8 的 `java.exe` / `java` 完整路径；
2. 项目目录下的 `.tools/jdk*`（例如名为 `.tools/jdk8` 的目录或链接）；
3. 常见的 Java 8 安装目录（Windows：Zulu 8、Eclipse Adoptium/Temurin 8、AdoptOpenJDK 8、Oracle `jdk1.8*`、BellSoft Liberica 8、Microsoft OpenJDK 8、`~/.jdks/*8*`；Linux/macOS：`/usr/lib/jvm/*8*` 与 `/usr/libexec/java_home -v 1.8`）；
4. `JAVA_HOME` 和 `PATH` 上的 `java`，**仅当**它们指向 Java 8 时。

脚本中没有硬编码任何本机路径。可通过 `OPENHYPIXEL_JVM_OPTS` 传入额外的 JVM 参数（默认：`-Xms2G -Xmx4G -XX:+UseG1GC`）。

### 手动构建

```bash
gradle build            # 或 ./gradlew build
# -> build/libs/OpenHypixel.jar
```

构建需要 JDK 17+ 运行 Gradle，编译选项为 `options.release = 8`。

### 可选插件

OpenHypixel 可以完全独立运行。如果你自行安装 **ViaVersion**，OpenHypixel 会自动检测（`softdepend: ViaVersion`），在保留原生 1.8.8 检查的同时支持旧版协议。本项目不捆绑也不要求任何第三方插件。

## 命令

在大厅中可使用指南针或 NPC 加入游戏。游戏内 `/help` 会显示可点击命令，`/help 2` 显示管理员/Bot 工具页。

| 命令 | 说明 |
|---|---|
| `/play bedwars_eight_one` | Bed Wars 单挑（另有 `bedwars_eight_two`、`bedwars_four_three`、`bedwars_four_four`） |
| `/play solo_normal` | SkyWars 单人普通（另有 `solo_insane`、`teams_normal`、`teams_insane`） |
| `/lobby` | 返回大厅（别名 `/l`、`/hub`） |
| `/shout <消息>` | Bed Wars 团队模式全体喊话 |
| `/store` | 打开服务器商店 GUI（别名 `/shopgui`） |
| `/report <玩家>` | 向 Watchdog 举报玩家（别名 `/wdr`、`/watchdogreport`） |
| `/anticheat` | 查看或切换自己的反作弊配置 |
| `/ping` | 查看自己的延迟 |
| `/setping <ms\|reset>` | 设置模拟服务器延迟用于测试（0 = 真实延迟） |
| `/help` / `/help 2` | 可点击的命令列表 / Bot 与 Watchdog 工具 |

### 管理员与录制命令

需要 OP 或 `openhypixel.admin` 权限。

| 命令 | 说明 |
|---|---|
| `/openhypixel games` | 列出正在运行的对局及其 ID 和地图 |
| `/openhypixel create <mode> [map]` | 在指定地图上创建对局 |
| `/openhypixel bots <count> [main\|bedwars\|skywars]` | 在大厅生成/移除空闲 Bot |
| `/openhypixel start` | 用 Bot 填满等待中的对局使其立即开始 |
| `/openhypixel join <player> <mode>` | 将玩家或 Bot 排入某个游戏模式 |
| `/openhypixel watch <gameId>` | 观战一局游戏 |
| `/openhypixel npc <id>` | 将大厅游戏模式 NPC 移动到你的位置 |
| `/openhypixel fillspeed <x>` | Bot 排队填充速度（1 表示 2020 年的 20–60 秒） |
| `/openhypixel cheaters <percent>` | 排队 Bot 中作弊者的百分比 |
| `/openhypixel countmode <fixed\|dynamic\|fake> [count]` | NPC、菜单与计分板显示的玩家数量模式 |
| `/openhypixel date <real\|2020\|MM/dd/yy>` | 计分板日期 |
| `/openhypixel rank <player> <rank> [color]` | 设置玩家权限组 |
| `/openhypixel rotation <on\|off>` | 地图轮换开关 |
| `/openhypixel banmode <real\|none>` | Watchdog 封禁/踢出执行方式 |
| `/openhypixel match <on\|off>` | 真人匹配开关（关 = 真人只与 Bot 同场） |
| `/openhypixel faketab <n>` | 每个大厅 Tab 列表填充的伪装人数（0 = 使用真实大厅 Bot） |
| `/openhypixel reload` | 重新加载配置 |
| `/bot spawn [name] [cheat]` / `/bot list` / `/bot look <name>` / `/bot remove <name\|all>` | Bot 工具 |
| `/bot difficulty [0.5-1.5]` | 设置全局 Bot 强度（OP；1.0 默认，1.5 更激进） |
| `/wd alerts` / `/wd vl <player>` / `/wd ban <player>` / `/wd announce` | Watchdog 管理员工具 |
| `/wd top` | Watchdog 历史违规排行榜 |
| `/lb <bw\|sw> [stat]` | 玩家战绩排行榜（默认按胜场；也可按击杀、最终击杀、床、金币、星/等级） |

### 排行榜

每个真人的战绩会持久化到 `plugins/OpenHypixel/profiles.yml`（Bed Wars 与 SkyWars 的胜场、击杀、最终击杀、破床、金币、星/等级）。`/lb <bw|sw> [stat]` 列出某游戏按胜场或其他统计的前 10 名；游戏菜单 →「个人设置」书里也能看到同一列表。**大厅排行榜**（`core.leaderboard-display`，默认开启）会把榜首显示在大厅出生点旁——用隐形盔甲架顶着悬浮名字，每分钟刷新一次。关闭真人匹配的玩家（只与 Bot 同场）会被排除，因此榜单只统计与真人对抗的对局。

**反作弊排行榜**（`/wd top [mode]`、`/wd resetleaderboard [mode]`）把所有时间的违规记录在 `plugins/OpenHypixel/watchdog-scores.yml`，同时维护两套机制（`anticheat.leaderboard` 选择如何显示）：

- `multiplier`（默认）——单一合并榜：每次违规按当时最强活动反作弊模式的倍率加权（vanilla 0×、vanilla-edit 0.3×、nopp 0.35×、hypixel2020 0.7×、hypixel2026 / openhypixel 1×），累加成一个 **total score**。
- `separate`——每个反作弊模式一个榜；用 `/wd top <mode>` 查看，`/wd resetleaderboard <mode>` 清空某个榜。

### 反作弊命令

个人设置（所有玩家可用；仅当 `anticheat.require-permission: true` 时需要 `openhypixel.anticheat` 权限）：

| 命令 | 说明 |
|---|---|
| `/anticheat` | 显示当前对你生效的配置 |
| `/anticheat <mode[,mode...]>` | 设置你自己的个人配置（一个设置，大厅与所有玩法共用） |
| `/anticheat reset` | 清除个人设置，恢复使用共享/玩法默认值 |

管理员子命令（需要 OP 或 `openhypixel.admin`）：

| 命令 | 说明 |
|---|---|
| `/anticheat default <modes>` | 设置共享服务器默认（大厅 + 无覆盖的所有玩法） |
| `/anticheat default <gameType> <modes>` | 仅对某个 `/play` 玩法覆盖共享默认（`bedwars_eight_one`、`solo_normal`……） |
| `/anticheat default reset <gameType>` | 移除某个玩法的覆盖（回到共享默认） |
| `/anticheat player <player> <modes\|reset>` | 修改其他玩家的个人设置 |
| `/anticheat ban <none\|real>` | 封禁执行模式 |
| `/anticheat reload` | 从磁盘重新加载反作弊默认值与个人设置 |

多个模式可用 `,` 或 `+` 组合（例如 `custom+openhypixel`）；`none` 只能单独使用。`nopp` 仅在外部 Nopp 反作弊真正安装并加载（Nopp 1.0.3+）时才被接受，否则切换会被拒绝并提示下载地址。

## 配置说明

首次启动会生成带完整英文注释的 `plugins/OpenHypixel/config.yml`，更新插件不会覆盖已有文件。主要配置段：

```yaml
branding:
  server-name: "Hypixel"
  server-address: "www.hypixel.net"
  store-address: "store.hypixel.net"

core:
  date: "real"                  # real | 2020 | MM/dd/yy
  real-player-prefix: "&c* "    # 仅真实玩家显示，Bot 不显示
  match-real-players: true      # true = 真人相互匹配；false = 真人只与 Bot 同场
  simulated-ping: 0             # 模拟服务器延迟，用于 /ping 与反作弊（0 = 真实延迟）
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
  name-format: "BOT_%s"           # "" = 仅使用真实风格名字
  max-players: 0                  # 0 = 不限制
  cheater-percent: 0

maps:
  rotation: true
  disabled: []

store:
  mode: real                      # real（金币）| none（免费商品）

via:
  enabled: true

anticheat:
  default: [openhypixel]           # 一个共享默认（大厅 + 所有玩法）；每个玩家只有 ONE 个个人设置
  #per-game:                       # 可选：仅对某个 /play 玩法覆盖共享默认
  #  bedwars_eight_one: [hypixel2026]
  require-permission: false
  ban-mode: real                  # real | none
```

例如，修改服务器品牌：

```yaml
branding:
  server-name: "MyServer"
  server-address: "www.fakehypixel.net"
  store-address: "store.fakehypixel.net"
```

## 文件与目录

| 路径 | 用途 |
|---|---|
| `src/main/java/net/openhypixel/` | 插件源码（core、大厅、游戏、Bot、地图、watchdog、商店） |
| `src/main/resources/config.yml` | 带英文注释的默认配置 |
| `src/main/resources/plugin.yml` | 插件描述与命令定义 |
| `maps/` | 内置 Bed Wars 与 SkyWars 地图 |
| `server-defaults/` | 首次启动使用的默认 `server.properties` 与 `spigot.yml` |
| `start-server.bat` / `start-server.sh` | 按需构建、安装并以 Java 8 启动 Paper 1.8.8 |
| `run/` | 本地服务器目录（已被 Git 忽略）：服务端 jar、世界、`plugins/OpenHypixel/` 数据 |
| `scripts/` | 可选辅助脚本（地图导入、RCON） |

`run/plugins/OpenHypixel/` 中的运行时数据：

- `config.yml` —— 主配置
- `anticheat-players.yml` —— 每个玩家的反作弊设置
- `profiles.yml`、`pvp-stats.yml` —— 玩家档案与统计
- `watchdog.log` —— 所有反作弊标记日志
- `lobby-npcs.yml`、`skins.json`、`maps/` —— 大厅 NPC 与已安装地图

## 服务器默认设置

`server-defaults/server.properties` 仅在 `run/server.properties` 不存在时使用：

- `online-mode=false` —— 离线模式，适合本地游玩、Bot 和局域网测试；公网开放前请改为 `online-mode=true`；
- `allow-flight=true` —— 确保切换反作弊模式或在大厅飞行时不会因飞行被踢出；
- RCON 开启（端口 25575），启动脚本会生成随机密码（供 `scripts/rcon.py` 使用）；
- 超平坦世界、关闭下界、200 人上限、视距 8。

## 常见问题

- **提示 “Java 8 was not found”：** 安装 Java 8 JDK，并将 `OPENHYPIXEL_JAVA` 指向其 `java`/`java.exe`，或将其放到 `.tools/jdk8`。脚本会有意拒绝 Java 9+。
- **Gradle 构建失败：** 构建需要 JDK 17+ 和 Gradle 9（`gradle --version`）。启动服务器仍然使用 Java 8。
- **提示 “Server jar not found”：** 请把 `paper-1.8.8-445.jar`（或 `spigot-1.8.8.jar`）放入 `run/`。
- **无法连接：** 请使用 Minecraft 1.8.9 客户端，并等待控制台出现 `Done` 后加入 `localhost`。
- **被反作弊踢出：** 用 `/anticheat` 查看自己的配置，或切换到允许飞行的 `none` / `vanilla`。服务器默认配置位于 `config.yml` 的 `anticheat.default`。

## 致谢与许可

OpenHypixel 基于 [discursion/hypixel2020](https://github.com/discursion/hypixel2020)（MIT License）开发，并额外从 [FSOracle/ProjectLegacy](https://github.com/FSOracle/ProjectLegacy)（MIT License，`Copyright (c) 2026 discursion`）移植了 Duels、The Pit、好友与 Party/Social 模块。每个移植文件都带有上游版权头，原始 MIT 版权与许可声明保留在 [LICENSE-MIT](LICENSE-MIT) 中；MIT 部分与本项目的 Unlicense 如何共存见 [LICENSE](LICENSE)。

本项目自身代码与文档以 **The Unlicense** 发布至公有领域——见 [LICENSE](LICENSE)。`maps/` 下的世界文件由 Hypixel 建筑团队制作，不在上述许可范围内；Hypixel 的名称、商标、地图与游戏设计、Minecraft/Mojang 资源以及 Paper/Spigot 服务端同样不在覆盖范围内。
