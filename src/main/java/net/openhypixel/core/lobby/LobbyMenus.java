package net.openhypixel.core.lobby;

import net.openhypixel.api.game.GameFamily;
import net.openhypixel.api.game.GameType;
import net.openhypixel.api.OpenHypixel;
import net.openhypixel.core.Core;
import net.openhypixel.core.HypixelFormat;
import net.openhypixel.core.gui.ItemBuilder;
import net.openhypixel.core.gui.Menu;
import net.openhypixel.core.profile.ProfileData;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

/** The 2020 lobby GUIs: Game Menu, Play Bed Wars / Play SkyWars, Lobby Selector, My Profile, Collectibles, Shop. */
public final class LobbyMenus {
    private static final String CONNECT = ChatColor.GREEN + "▸ Click to Connect";
    private final Core core;

    public LobbyMenus(Core core) { this.core = core; }

    private static void click(Player p) { p.playSound(p.getLocation(), Sound.CLICK, 1f, 1f); }

    private static Menu.Click unavailable(final String what) {
        return new Menu.Click() {
            @Override public void click(Player p, ClickType type) {
                p.sendMessage(ChatColor.RED + what + " is not available on this server!");
                p.closeInventory();
            }
        };
    }

    // ---------------- Game Menu ----------------

    public void openGameMenu(Player p) {
        Menu m = new Menu("Game Menu", 6);
        m.set(4, new ItemBuilder(Material.SKULL_ITEM, 1, 3).skullOwner(p.getName())
                .name(ChatColor.GREEN + HypixelFormat.serverName())
                .lore(ChatColor.GRAY + "Players online: " + ChatColor.GREEN + HypixelFormat.commas(core.counts.network()), "",
                        ChatColor.GRAY + "Select a game below to connect", ChatColor.GRAY + "to its lobby!").build());

        m.set(11, gameIcon(new ItemBuilder(Material.BED), "Bed Wars", "Team Survival",
                "Protect your bed and destroy the enemy beds. Upgrade yourself and your team by collecting Iron, Gold, Emerald, and Diamond from generators to access powerful upgrades.",
                core.counts.count(GameFamily.BEDWARS), true), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { pl.closeInventory(); core.lobby.connectFamily(pl, GameFamily.BEDWARS); }
        });
        m.set(13, gameIcon(new ItemBuilder(Material.EYE_OF_ENDER), "SkyWars", "Solo/Team Survival",
                "Gather resources and equipment on your island in order to eliminate every other player. Go to the center island for special chests with special items!",
                core.counts.count(GameFamily.SKYWARS), true), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { pl.closeInventory(); core.lobby.connectFamily(pl, GameFamily.SKYWARS); }
        });
        m.set(15, deco(new ItemBuilder(Material.SAPLING, 1, 3), "SkyBlock", "Sandbox", "Collect resources, craft items, and grow your island in the brand-new SkyBlock world!", 31000, 1));

        m.set(19, deco(new ItemBuilder(Material.BOW), "Murder Mystery", "Social Deduction", "Can you find the Murderer before everyone is killed?", 12500, 2));
        m.set(20, gameIcon(new ItemBuilder(Material.IRON_SWORD), "Duels", "1v1 Combat",
                "Fight your opponents in a variety of 1v1 modes: Classic, Boxing, NoDebuff and Bridge.",
                core.counts.count(GameFamily.DUELS), true), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { pl.closeInventory(); core.lobby.connectFamily(pl, GameFamily.DUELS); }
        });
        m.set(21, deco(new ItemBuilder(Material.WORKBENCH), "Build Battle", "Creative Building", "Build a masterpiece on a given theme and vote on everyone's builds!", 2600, 4));
        m.set(22, deco(new ItemBuilder(Material.GOLDEN_APPLE), "UHC Champions", "Survival PvP", "Gather resources, craft gear and fight to be the last one standing in the Ultra Hardcore world.", 900, 5));
        m.set(23, deco(new ItemBuilder(Material.DIAMOND_SWORD), "Blitz Survival Games", "Survival PvP", "Loot chests, choose a kit, and survive. Grab the Blitz Star to unleash a powerful ability!", 700, 6));
        m.set(24, deco(new ItemBuilder(Material.SOUL_SAND), "Mega Walls", "Team Survival", "Gather resources and prepare for the walls to fall. Protect your Wither and destroy the others!", 1400, 7));
        m.set(25, deco(new ItemBuilder(Material.SLIME_BALL), "Arcade Games", "Party Games", "Play a variety of fun mini games, including Party Games, Hide and Seek, Zombies and more!", 3300, 8));

        m.set(28, deco(new ItemBuilder(Material.TNT), "TNT Games", "Classic Minigames", "TNT Run, PVP Run, Bow Spleef, TNT Tag and TNT Wizards!", 1500, 9));
        m.set(29, deco(new ItemBuilder(Material.JUKEBOX), "Classic Games", "Retro Games", "Play the classics: VampireZ, Quakecraft, Paintball, The Walls, Arena Brawl and more!", 600, 10));
        m.set(30, deco(new ItemBuilder(Material.IRON_BARDING), "Cops and Crims", "Team Combat", "Defend the bomb site or plant the bomb in this team-based shooter!", 300, 11));
        m.set(31, deco(new ItemBuilder(Material.STONE_AXE), "Warlords", "Team Combat", "Choose a class and fight in a large scale battle to capture the flag!", 350, 12));
        m.set(32, deco(new ItemBuilder(Material.SKULL_ITEM, 1, 0), "Smash Heroes", "Arena Brawler", "Knock your opponents off the map using unique heroes and abilities!", 250, 13));
        m.set(33, gameIcon(new ItemBuilder(Material.DIRT), "The Pit", "Survival PvP",
                "Jump in the Pit and fight! Earn gold, upgrades and prestige.",
                pitCount(), true), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { pl.closeInventory(); pl.performCommand("pit"); }
        });
        m.set(34, deco(new ItemBuilder(Material.DARK_OAK_DOOR_ITEM), "Housing", "Creative", "Build your own house, invite your friends and visit others!", 1900, 15));

        m.set(40, new ItemBuilder(Material.BOOK)
                .name(ChatColor.GREEN + "Personal Settings")
                .lore(ChatColor.GRAY + "Real-player matching, leaderboard", ChatColor.GRAY + "and other personal options.",
                        "", ChatColor.YELLOW + "Click to open!").build(), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { openSettings(pl); }
        });

        m.set(41, gameIcon(new ItemBuilder(Material.IRON_SWORD), "Anticheat Test", "Watchdog Testing",
                "A separate test platform to try to cheat and watch the Watchdog catch you. Your own profile applies there.",
                0, true), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { pl.closeInventory(); core.atest.send(pl); }
        });

        m.set(49, new ItemBuilder(Material.BOOKSHELF).name(ChatColor.GREEN + "Main Lobby")
                .lore(ChatColor.GRAY + "Return to the main lobby.", "", CONNECT).build(), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) { pl.closeInventory(); core.lobby.connectFamily(pl, null); }
        });
        m.open(p);
        click(p);
    }

    private ItemStack gameIcon(ItemBuilder b, String name, String sub, String desc, int count, boolean available) {
        b.name(ChatColor.GREEN + name).lore(ChatColor.DARK_GRAY + sub, "").wrap(ChatColor.GRAY.toString(), desc);
        b.lore("", CONNECT, ChatColor.GRAY + HypixelFormat.commas(count) + " currently playing!");
        return b.hideAll().build();
    }

    /** Real players currently inside The Pit world (0 if it has not been generated yet). */
    private int pitCount() {
        return core.counts.countPit();
    }

    private ItemStack deco(ItemBuilder b, String name, String sub, String desc, int base, int salt) {
        int c = core.counts.decorative(base, salt);
        b.name(ChatColor.GREEN + name).lore(ChatColor.DARK_GRAY + sub, "").wrap(ChatColor.GRAY.toString(), desc);
        b.lore("", ChatColor.RED + "Not available on this server", ChatColor.GRAY + HypixelFormat.commas(c) + " currently playing!");
        return b.hideAll().build();
    }

    // ---------------- Play Bed Wars / Play SkyWars ----------------

    public void openModeSelect(Player p, GameFamily family) {
        if (family == GameFamily.BEDWARS) {
            Menu m = new Menu("Play Bed Wars", 4);
            mode(m, 10, GameType.BEDWARS_SOLO, new ItemBuilder(Material.BED), "Bed Wars (Solo)", "Solo",
                    "Play Bed Wars by yourself. 8 players, 8 teams, 1 winner.");
            mode(m, 12, GameType.BEDWARS_DOUBLES, new ItemBuilder(Material.BED, 2, 0), "Bed Wars (Doubles)", "Doubles",
                    "Team up with a friend or a random player. 16 players, 8 teams of 2.");
            mode(m, 14, GameType.BEDWARS_3V3V3V3, new ItemBuilder(Material.BED, 3, 0), "Bed Wars (3v3v3v3)", "3v3v3v3",
                    "Four teams of three fight for the last bed standing.");
            mode(m, 16, GameType.BEDWARS_4V4V4V4, new ItemBuilder(Material.BED, 4, 0), "Bed Wars (4v4v4v4)", "4v4v4v4",
                    "Four teams of four. Bigger maps, bigger fights.");
            close(m, 31);
            m.open(p);
        } else if (family == GameFamily.DUELS) {
            Menu m = new Menu("Play Duels", 4);
            mode(m, 10, GameType.DUELS_CLASSIC, new ItemBuilder(Material.IRON_SWORD), "Classic Duel", "Classic",
                    "A sword and bow duel in the ruined courtyard. Two players, one winner.");
            mode(m, 11, GameType.DUELS_BOXING, new ItemBuilder(Material.WOOL, 1, 14), "Boxing Duel", "Boxing",
                    "First to 100 hits wins in the ring. No items, just fists and quick feet.");
            mode(m, 12, GameType.DUELS_NODEBUFF, new ItemBuilder(Material.NETHERRACK), "NoDebuff Duel", "NoDebuff",
                    "Sword fight in the Nether keep. No potions, no projectiles.");
            mode(m, 13, GameType.DUELS_BRIDGE, new ItemBuilder(Material.STAINED_CLAY), "Bridge Duel", "Bridge",
                    "Build across the void and score 5 goals in the enemy portal to win.");
            mode(m, 14, GameType.DUELS_SUMO, new ItemBuilder(Material.QUARTZ_BLOCK), "Sumo Duel", "Sumo",
                    "Fists only on a small ring. Knock the other player off the edge to win.");
            mode(m, 15, GameType.DUELS_UHC, new ItemBuilder(Material.GOLDEN_APPLE), "UHC Duel", "UHC",
                    "Enchanted diamond gear and no natural regeneration. Only golden apples heal.");
            mode(m, 16, GameType.DUELS_BLITZ, new ItemBuilder(Material.CHEST), "Blitz Duel", "Blitz",
                    "A quick kit fight in the overgrown courtyard. No natural regeneration.");
            mode(m, 19, GameType.DUELS_OP, new ItemBuilder(Material.DIAMOND_SWORD).glow(), "OP Duel", "OP",
                    "Maximum enchanted gear. Sharpness V, Protection IV and no natural regeneration.");
            mode(m, 20, GameType.DUELS_FIST, new ItemBuilder(Material.WOOD), "Fist Duel", "Fist",
                    "Punches only on the wooden yard. Natural regeneration is on.");
            mode(m, 21, GameType.DUELS_ARENA, new ItemBuilder(Material.SANDSTONE), "Arena Duel", "Arena",
                    "Sword, bow and rod in the sandy colosseum. No natural regeneration.");
            mode(m, 22, GameType.DUELS_BOW, new ItemBuilder(Material.BOW), "Bow Duel", "Bow",
                    "Bows only on the archery range. No armor, no natural regeneration.");
            mode(m, 23, GameType.DUELS_COMBO, new ItemBuilder(Material.STICK).glow(), "Combo Duel", "Combo",
                    "Knockback sword and speed on a small ring. Combo your opponent off. No natural regeneration.");
            mode(m, 24, GameType.DUELS_PARKOUR, new ItemBuilder(Material.GOLD_BLOCK), "Parkour Duel", "Parkour",
                    "Race across the floating course to the gold pad. Falling off the course loses.");
            mode(m, 25, GameType.DUELS_TNT, new ItemBuilder(Material.TNT), "TNT Duel", "TNT",
                    "Blow your opponent up in the stone pit. No natural regeneration.");
            close(m, 35);
            m.open(p);
        } else {
            Menu m = new Menu("Play SkyWars", 4);
            mode(m, 10, GameType.SKYWARS_SOLO_NORMAL, new ItemBuilder(Material.EYE_OF_ENDER), "SkyWars (Solo Normal)", "Solo Normal",
                    "Normal mode: standard loot, 12 players, every player for themselves.");
            mode(m, 12, GameType.SKYWARS_SOLO_INSANE, new ItemBuilder(Material.EYE_OF_ENDER).glow(), "SkyWars (Solo Insane)", "Solo Insane",
                    "Insane mode: overpowered loot and enchantments, 12 players.");
            mode(m, 14, GameType.SKYWARS_TEAMS_NORMAL, new ItemBuilder(Material.EYE_OF_ENDER, 2, 0), "SkyWars (Teams Normal)", "Teams Normal",
                    "Team up with a partner on your island. 8 teams of 2, standard loot.");
            mode(m, 16, GameType.SKYWARS_TEAMS_INSANE, new ItemBuilder(Material.EYE_OF_ENDER, 2, 0).glow(), "SkyWars (Teams Insane)", "Teams Insane",
                    "Teams of 2 with overpowered loot. 8 teams, 1 winner.");
            close(m, 31);
            m.open(p);
        }
        click(p);
    }

    private void mode(Menu m, int slot, final GameType type, ItemBuilder b, String name, String sub, String desc) {
        if (core.config.isHidden(type)) return; // not provided on this server: keep the menu slot empty
        b.name(ChatColor.GREEN + name).lore(ChatColor.DARK_GRAY + sub, "").wrap(ChatColor.GRAY.toString(), desc);
        b.lore("", ChatColor.YELLOW + "Click to play!", ChatColor.GRAY + HypixelFormat.commas(core.counts.count(type)) + " currently playing!");
        m.set(slot, b.hideAll().build(), new Menu.Click() {
            @Override public void click(Player p, ClickType ct) {
                p.closeInventory();
                core.games.queue(p, type);
            }
        });
    }

    private static void close(Menu m, int slot) {
        m.set(slot, new ItemBuilder(Material.BARRIER).name(ChatColor.RED + "Close").build(), new Menu.Click() {
            @Override public void click(Player p, ClickType type) { p.closeInventory(); }
        });
    }

    // ---------------- Lobby Selector ----------------

    public void openLobbySelector(final Player p) {
        final GameFamily family = core.lobby.familyOf(p.getWorld());
        boolean main = core.lobby.isMainLobby(p.getWorld());
        String title = main ? "Lobby Selector" : (family == GameFamily.BEDWARS ? "Bed Wars Lobby Selector" : "SkyWars Lobby Selector");
        int count = core.config.lobbyCount;
        int rows = Math.min(6, 2 + (count + 6) / 7);
        Menu m = new Menu(title, rows);
        ProfileData d = core.profiles.data(p);
        int real = p.getWorld().getPlayers().size();
        for (int i = 0; i < count; i++) {
            final int number = i + 1;
            int slot = 10 + (i / 7) * 9 + (i % 7);
            if (slot >= rows * 9) break;
            boolean current = number == d.lobbyNumber;
            int players = current ? real : fakeLobbyPlayers(number, family);
            if (current) {
                m.set(slot, new ItemBuilder(Material.STAINED_CLAY, number, 14).name(ChatColor.RED + "Lobby #" + number)
                        .lore(ChatColor.GRAY + "Players: " + players + "/100", "", ChatColor.RED + "Already connected!").build(),
                        new Menu.Click() {
                            @Override public void click(Player pl, ClickType type) { pl.sendMessage(ChatColor.RED + "You are already connected to this server!"); }
                        });
            } else if (players >= 100) {
                m.set(slot, new ItemBuilder(Material.STAINED_CLAY, number, 14).name(ChatColor.RED + "Lobby #" + number)
                        .lore(ChatColor.GRAY + "Players: 100/100", "", ChatColor.RED + "This lobby is full!").build());
            } else {
                m.set(slot, new ItemBuilder(Material.QUARTZ_BLOCK, number, 0).name(ChatColor.GREEN + "Lobby #" + number)
                        .lore(ChatColor.GRAY + "Players: " + players + "/100", "", ChatColor.YELLOW + "Click to connect!").build(),
                        new Menu.Click() {
                            @Override public void click(Player pl, ClickType type) {
                                pl.closeInventory();
                                core.profiles.data(pl).lobbyNumber = number;
                                core.lobby.connectFamily(pl, core.lobby.familyOf(pl.getWorld()));
                            }
                        });
            }
        }
        m.open(p);
        click(p);
    }

    private static int fakeLobbyPlayers(int number, GameFamily family) {
        long seed = (System.currentTimeMillis() / 60000L) * 31 + number * 7 + (family == null ? 0 : family.ordinal() + 1);
        java.util.Random r = new java.util.Random(seed);
        return 35 + r.nextInt(66);
    }

    // ---------------- Personal Settings (the book in the Game Menu) ----------------

    /** Personal options in one place: real-player matching (per player), leaderboards. */
    public void openSettings(Player p) {
        Menu m = new Menu("Personal Settings", 4);
        m.set(13, new ItemBuilder(Material.SKULL_ITEM, 1, 3).skullOwner(p.getName())
                .name(ChatColor.GREEN + "Personal Settings")
                .lore(ChatColor.GRAY + "Options that only affect you.", "",
                        ChatColor.GRAY + "Click an option below to change it.").build());
        m.set(10, new ItemBuilder(Material.WATCH)
                .name(ChatColor.GREEN + "Real Player Matching")
                .lore(matchLore(p)).lore("", ChatColor.YELLOW + "Click to cycle!").build(), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) {
                Boolean cur = core.profiles.data(pl).matchRealPlayers;
                // OFF -> server default -> ON -> OFF ...
                Boolean next = cur == null ? Boolean.FALSE : (cur ? null : Boolean.TRUE);
                core.profiles.setMatchReal(pl, next);
                pl.sendMessage(next == null
                        ? ChatColor.GRAY + "Real-player matching: " + ChatColor.GREEN + "server default"
                        : (next ? ChatColor.GREEN + "Real-player matching: ON (you match other real players)"
                                : ChatColor.RED + "Real-player matching: OFF (you only play with bots)"));
                pl.playSound(pl.getLocation(), Sound.CLICK, 1f, 1f);
                openSettings(pl);
            }
        });
        m.set(12, new ItemBuilder(Material.BOOKSHELF)
                .name(ChatColor.GREEN + "Leaderboards")
                .lore(ChatColor.GRAY + "Top players of each game", ChatColor.GRAY + "by wins or another stat.", "",
                        ChatColor.YELLOW + "Click to view!").build(), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) {
                openLeaderboards(pl);
            }
        });
        m.set(14, new ItemBuilder(Material.IRON_SWORD)
                .name(ChatColor.GREEN + "Anticheat Profile")
                .lore(ChatColor.GRAY + "Which Watchdog profile you", ChatColor.GRAY + "play under (lobby only).", "",
                        ChatColor.GRAY + "Matching keeps players on the", ChatColor.GRAY + "same profile together.",
                        "", ChatColor.YELLOW + "Click to choose!").build(), new Menu.Click() {
            @Override public void click(Player pl, ClickType type) {
                openAnticheat(pl);
            }
        });
        if (p.isOp() || p.hasPermission("openhypixel.admin")) {
            m.set(16, new ItemBuilder(Material.ANVIL)
                    .name(ChatColor.GREEN + "Allow Modify")
                    .lore(allowModifyLore(p))
                    .lore("", ChatColor.YELLOW + "Click to toggle!").build(), new Menu.Click() {
                @Override public void click(Player pl, ClickType type) {
                    boolean on = !core.profiles.allowModify(pl);
                    core.profiles.setAllowModify(pl, on);
                    pl.sendMessage(on
                            ? ChatColor.GREEN + "Allow Modify: ON. You may switch game modes / modify the world."
                            : ChatColor.RED + "Allow Modify: OFF. Game-mode switching and world editing are blocked.");
                    pl.playSound(pl.getLocation(), Sound.CLICK, 1f, 1f);
                    openSettings(pl);
                }
            });
        }
        close(m, 31);
        m.open(p);
        click(p);
    }

    /** Lobby anticheat-profile picker: one click sets the player's personal mode (persisted), lobby only. */
    public void openAnticheat(Player p) {
        net.openhypixel.watchdog.AnticheatService ac = OpenHypixel.find(net.openhypixel.watchdog.AnticheatService.class);
        if (ac == null) {
            p.sendMessage(ChatColor.RED + "Anticheat is not available.");
            return;
        }
        String current = ac.effectiveModeList(p);
        Menu m = new Menu("Anticheat Profile", 4);
        String[] ids = {"hypixel2026", "openhypixel", "hypixel2020", "vanilla-edit", "vanilla", "custom", "none"};
        String[] names = {"Hypixel2026", "OpenHypixel", "Hypixel2020", "Vanilla (Edit)", "Vanilla", "Custom", "None"};
        String[] desc = {
                "Strictest. Rebuilt 2026 checks:",
                "The 2026 reference (full checks).",
                "The 2020 Watchdog. Moderate checks.",
                "Vanilla plus movement checks, editable.",
                "Only basic movement checks.",
                "Custom checks via /anticheat custom.",
                "Anticheat off. Matched separately."};
        Material[] mats = {Material.DIAMOND_SWORD, Material.GOLD_SWORD, Material.IRON_SWORD, Material.WOOD_SWORD,
                Material.WOOD, Material.CHEST, Material.BARRIER};
        for (int i = 0; i < ids.length; i++) {
            final String id = ids[i];
            m.set(10 + i + (i >= 4 ? 2 : 0), new ItemBuilder(mats[i])
                    .name(ChatColor.GREEN + names[i])
                    .lore(ChatColor.GRAY + desc[i], "",
                            ChatColor.GRAY + "Your current setting: " + current,
                            "", ChatColor.YELLOW + "Click to select!").build(), new Menu.Click() {
                @Override public void click(Player pl, ClickType type) {
                    java.util.EnumSet<net.openhypixel.watchdog.AnticheatService.Mode> modes =
                            java.util.EnumSet.noneOf(net.openhypixel.watchdog.AnticheatService.Mode.class);
                    net.openhypixel.watchdog.AnticheatService.Mode mode =
                            net.openhypixel.watchdog.AnticheatService.Mode.parse(id);
                    if (mode != null) modes.add(mode);
                    ac.setPlayerModes(pl, modes);
                    pl.sendMessage(ChatColor.GREEN + "Anticheat profile set to " + id + ". "
                            + ChatColor.GRAY + "Matching will place you with players on the same profile.");
                    pl.playSound(pl.getLocation(), Sound.CLICK, 1f, 1f);
                    pl.closeInventory();
                    openAnticheat(pl);
                }
            });
        }
        close(m, 31);
        m.open(p);
        click(p);
    }

    private String[] allowModifyLore(Player p) {
        boolean on = core.profiles.allowModify(p);
        return new String[]{
                ChatColor.GRAY + "Allow switching game mode and",
                ChatColor.GRAY + "modifying the world (creative etc.).",
                ChatColor.GRAY + "Off by default to stop griefing.",
                "",
                ChatColor.GREEN + "Current: " + (on ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF"),
                ChatColor.GRAY + "Persists per player."
        };
    }

    private String[] matchLore(Player p) {
        Boolean cur = core.profiles.data(p).matchRealPlayers;
        boolean server = core.config.matchRealPlayers;
        String state = cur == null ? (server ? "ON (server default)" : "OFF (server default)")
                : (cur ? "ON" : "OFF");
        return new String[]{
                ChatColor.GRAY + "Whether you are matched into",
                ChatColor.GRAY + "games with other real players.",
                ChatColor.GRAY + "OFF = you only ever play with bots.",
                "",
                ChatColor.GREEN + "Current: " + ChatColor.WHITE + state,
                ChatColor.GRAY + "Server default: " + (server ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF")
        };
    }

    /** Game selector for the leaderboard: pick Bed Wars, SkyWars or Duels, then the stat. */
    private void openLeaderboards(Player p) {
        Menu m = new Menu("Leaderboards", 2);
        m.set(2, new ItemBuilder(Material.BED).name(ChatColor.GREEN + "Bed Wars")
                .lore(ChatColor.GRAY + "Top Bed Wars players.", "", ChatColor.YELLOW + "Click!").build(),
                new Menu.Click() { @Override public void click(Player pl, ClickType type) { openLeaderboardStats(pl, "bw"); } });
        m.set(4, new ItemBuilder(Material.IRON_SWORD).name(ChatColor.GREEN + "SkyWars")
                .lore(ChatColor.GRAY + "Top SkyWars players.", "", ChatColor.YELLOW + "Click!").build(),
                new Menu.Click() { @Override public void click(Player pl, ClickType type) { openLeaderboardStats(pl, "sw"); } });
        m.set(6, new ItemBuilder(Material.DIAMOND_SWORD).name(ChatColor.GREEN + "Duels")
                .lore(ChatColor.GRAY + "Top Duels players.", "", ChatColor.YELLOW + "Click!").build(),
                new Menu.Click() { @Override public void click(Player pl, ClickType type) { openLeaderboardStats(pl, "duels"); } });
        m.open(p);
    }

    /** Stat selector for a game, then the leaderboard shows in chat. */
    private void openLeaderboardStats(Player p, String game) {
        Menu m = new Menu(gameName(game) + " Leaderboard", 2);
        String[] stats = game.equals("bw") ? new String[]{"wins", "kills", "finalkills", "beds", "coins", "star"}
                : game.equals("duels") ? new String[]{"wins", "kills", "deaths"}
                : new String[]{"wins", "kills", "coins", "level"};
        int slot = 2;
        for (final String st : stats) {
            m.set(slot, new ItemBuilder(Material.PAPER).name(ChatColor.GREEN + capitalize(st))
                    .lore(ChatColor.GRAY + "Top players by " + st + ".", "", ChatColor.YELLOW + "Click!").build(),
                    new Menu.Click() { @Override public void click(Player pl, ClickType type) { showTop(pl, game, st); } });
            slot += 2;
        }
        m.open(p);
    }

    private static String gameName(String game) {
        return game.equals("bw") ? "Bed Wars" : game.equals("duels") ? "Duels" : "SkyWars";
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void showTop(Player p, String game, String stat) {
        p.closeInventory();
        java.util.List<String[]> top = core.profiles.leaderboard(game, stat, 10);
        p.sendMessage(ChatColor.GOLD + gameName(game) + " leaderboard - " + stat.toLowerCase());
        if (top.isEmpty()) { p.sendMessage(ChatColor.GRAY + "  no players yet"); return; }
        int i = 1;
        for (String[] e : top) {
            ChatColor col = i == 1 ? ChatColor.GOLD : i == 2 ? ChatColor.GRAY : i == 3 ? ChatColor.DARK_AQUA : ChatColor.WHITE;
            p.sendMessage(col + "#" + i + " " + ChatColor.WHITE + e[0] + ChatColor.GRAY + " - " + col + e[1]);
            i++;
        }
        p.sendMessage(ChatColor.DARK_GRAY + "Sorted by " + stat.toLowerCase() + ". Full list: /lb " + game + " " + stat);
    }

    // ---------------- My Profile ----------------

    public void openProfile(Player p) {
        ProfileData d = core.profiles.data(p);
        Menu m = new Menu("My Profile", 6);
        int need = HypixelFormat.networkExpForLevel(d.networkLevel);
        int toGo = (int) Math.round(need * (1 - d.levelProgress));
        m.set(13, new ItemBuilder(Material.SKULL_ITEM, 1, 3).skullOwner(p.getName())
                .name(ChatColor.GREEN + "Character Information")
                .lore(ChatColor.GRAY + "Rank: " + HypixelFormat.rankName(d.rank, d.plusColor),
                        ChatColor.GRAY + HypixelFormat.serverName() + " Level: " + ChatColor.GOLD + d.networkLevel,
                        ChatColor.GRAY + "Experience until next Level: " + ChatColor.GOLD + HypixelFormat.commas(toGo),
                        ChatColor.GRAY + "Achievement Points: " + ChatColor.YELLOW + HypixelFormat.commas(d.achievementPoints),
                        ChatColor.GRAY + "Quests Completed: " + ChatColor.GOLD + HypixelFormat.commas(d.achievementPoints / 7),
                        ChatColor.GRAY + "Karma: " + ChatColor.LIGHT_PURPLE + HypixelFormat.commas(d.karma)).build());
        m.set(28, new ItemBuilder(Material.PAPER).name(ChatColor.GREEN + "Bed Wars Stats")
                .lore(ChatColor.GRAY + "Level: " + HypixelFormat.bedwarsStar(d.bwStar),
                        ChatColor.GRAY + "Wins: " + ChatColor.GREEN + HypixelFormat.commas(d.bwWins),
                        ChatColor.GRAY + "Kills: " + ChatColor.GREEN + HypixelFormat.commas(d.bwKills),
                        ChatColor.GRAY + "Final Kills: " + ChatColor.GREEN + HypixelFormat.commas(d.bwFinalKills),
                        ChatColor.GRAY + "Beds Broken: " + ChatColor.GREEN + HypixelFormat.commas(d.bwBedsBroken),
                        ChatColor.GRAY + "Coins: " + ChatColor.GOLD + HypixelFormat.commas(d.bwCoins)).build());
        m.set(29, new ItemBuilder(Material.PAPER).name(ChatColor.GREEN + "SkyWars Stats")
                .lore(ChatColor.GRAY + "Level: " + HypixelFormat.skywarsLevel(d.swLevel),
                        ChatColor.GRAY + "Wins: " + ChatColor.GREEN + HypixelFormat.commas(d.swWins),
                        ChatColor.GRAY + "Kills: " + ChatColor.GREEN + HypixelFormat.commas(d.swKills),
                        ChatColor.GRAY + "Coins: " + ChatColor.GOLD + HypixelFormat.commas(d.swCoins),
                        ChatColor.GRAY + "Souls: " + ChatColor.AQUA + HypixelFormat.commas(d.swSouls)).build());
        m.set(30, new ItemBuilder(Material.DIAMOND).name(ChatColor.GREEN + "Achievements")
                .lore(ChatColor.GRAY + "Track your progress as you unlock", ChatColor.GRAY + "achievements across the network.", "",
                        ChatColor.GRAY + "Points: " + ChatColor.YELLOW + HypixelFormat.commas(d.achievementPoints)).build(), unavailable("Achievements"));
        m.set(31, new ItemBuilder(Material.BOOK).name(ChatColor.GREEN + "Quests & Challenges")
                .lore(ChatColor.GRAY + "Complete quests and challenges to", ChatColor.GRAY + "earn " + HypixelFormat.serverName() + " Experience and coins.").build(), unavailable("Quests"));
        m.set(32, new ItemBuilder(Material.SKULL_ITEM, 1, 3).name(ChatColor.GREEN + "Social")
                .lore(ChatColor.GRAY + "Manage your friends, party and guild.").build(), unavailable("Social"));
        m.set(33, new ItemBuilder(Material.POTION, 1, 8227).name(ChatColor.GREEN + "Network Boosters")
                .lore(ChatColor.GRAY + "Activate Network Boosters to give", ChatColor.GRAY + "everyone in a game triple coins!").build(), unavailable("Network Boosters"));
        m.set(34, new ItemBuilder(Material.REDSTONE_COMPARATOR).name(ChatColor.GREEN + "Settings & Visibility")
                .lore(ChatColor.GRAY + "Customise your " + HypixelFormat.serverName() + " experience.").build(), unavailable("Settings"));
        close(m, 49);
        m.open(p);
        click(p);
    }

    // ---------------- Collectibles / Shop ----------------

    public void openCollectibles(Player p) {
        Menu m = new Menu("Collectibles", 6);
        String[][] cats = {
                {"BONE", "Pets", "Cute pets that follow you around the lobby."},
                {"SADDLE", "Mounts", "Ride around the lobby in style."},
                {"PISTON_BASE", "Gadgets", "Fun gadgets to use in the lobby."},
                {"BLAZE_POWDER", "Particle Packs", "Particles that trail behind you."},
                {"GOLD_HELMET", "Hats", "Show off a hat on your head."},
                {"LEATHER_CHESTPLATE", "Clothing", "Dress up in outfits and armor."},
                {"BANNER", "Banners", "Wear a banner as a cape."},
                {"MONSTER_EGG", "Morphs", "Disguise yourself as a mob."},
                {"FIREWORK", "Emotes", "Express yourself with emotes."},
                {"ENDER_CHEST", "Mystery Vault", "Open Mystery Boxes to unlock cosmetics!"}};
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 21, 22, 23};
        for (int i = 0; i < cats.length; i++) {
            Material mat = Material.matchMaterial(cats[i][0]);
            if (mat == null) mat = Material.CHEST;
            int unlocked = ThreadLocalRandom.current().nextInt(3, 40);
            m.set(slots[i], new ItemBuilder(mat).name(ChatColor.GREEN + cats[i][1])
                    .lore(ChatColor.GRAY + cats[i][2], "",
                            ChatColor.GRAY + "Unlocked: " + ChatColor.GREEN + unlocked + "/" + (unlocked + ThreadLocalRandom.current().nextInt(20, 120)),
                            "", ChatColor.YELLOW + "Click to view!").hideAll().build(), unavailable(cats[i][1]));
        }
        close(m, 49);
        m.open(p);
        click(p);
    }

    public void openShop(Player p, GameFamily family) {
        boolean bw = family == GameFamily.BEDWARS;
        ProfileData d = core.profiles.data(p);
        Menu m = new Menu(bw ? "Bed Wars Shop" : "SkyWars Shop", 5);
        String[][] items = bw
                ? new String[][]{{"MONSTER_EGG", "Shopkeeper Skins"}, {"BOW", "Projectile Trails"}, {"DIAMOND_SWORD", "Kill Effects"},
                {"GOLD_SWORD", "Kill Messages"}, {"STAINED_GLASS", "Glyphs"}, {"BED", "Bed Destroys"}, {"FIREWORK", "Victory Dances"}, {"NOTE_BLOCK", "Sprays"}}
                : new String[][]{{"IRON_SWORD", "Kits"}, {"BLAZE_POWDER", "Perks"}, {"GLASS", "Cages"}, {"DIAMOND_SWORD", "Kill Effects"},
                {"GOLD_SWORD", "Kill Messages"}, {"ARROW", "Projectile Trails"}, {"FIREWORK", "Victory Dances"}, {"NOTE_BLOCK", "Sprays"}};
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 22};
        for (int i = 0; i < items.length; i++) {
            Material mat = Material.matchMaterial(items[i][0]);
            if (mat == null) mat = Material.CHEST;
            int data = mat == Material.MONSTER_EGG ? 120 : 0;
            m.set(slots[i], new ItemBuilder(mat, 1, data).name(ChatColor.GREEN + items[i][1])
                    .lore(ChatColor.GRAY + "Browse " + items[i][1] + ".", "", ChatColor.YELLOW + "Click to browse!").hideAll().build(), unavailable(items[i][1]));
        }
        m.set(40, new ItemBuilder(Material.EMERALD).name(ChatColor.GRAY + "Total Coins: " + ChatColor.GOLD + HypixelFormat.commas(bw ? d.bwCoins : d.swCoins))
                .lore(ChatColor.GOLD + HypixelFormat.storeUrl()).build());
        m.open(p);
        click(p);
    }
}
