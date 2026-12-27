package net.openhypixel.core;

import net.openhypixel.api.bot.CheatProfile;
import net.openhypixel.api.core.Rank;
import net.openhypixel.api.game.GameType;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/** Snapshot of the "core:" config section. Re-read on /openhypixel reload. */
public final class CoreConfig {
    public String date = "real";
    public Rank defaultRank = Rank.MVP_PLUS;
    public ChatColor defaultPlusColor = ChatColor.RED;
    public int defaultLevel = 87;
    /** Prefix shown in front of real players' names only (red "* " by default); bots never get it. */
    public String realPlayerPrefix = "&c* ";
    // branding
    public String serverName = "Hypixel";
    public String serverAddress = "www.hypixel.net";
    public String storeAddress = "store.hypixel.net";
    public String rawTabHeader = "&bYou are playing on &e&l{ADDRESS}";
    public String rawTabFooter = "&bRanks, Boosters & MORE! &c&l{STORE}";
    public String tabHeader = "";
    public String tabFooter = "";
    public int lobbyNumber = 3;
    public int lobbyCount = 12;
    public int lobbyBots = 15;
    /** Fake entries padded into each lobby tab list so the server looks busy (no real entities). 0 = off. */
    public int lobbyFakeTab = 70;
    public boolean fakePlayerCounts = false;
    // players.count-mode: fixed | dynamic | fake
    public String countMode = "dynamic";
    public int fixedCount = 20000;
    public int fakeCount = 98500;
    // bots
    public boolean botsEnabled = true;
    public boolean botsOnlyDuringGame = false;
    public String botNameFormat = "";
    public int botsMaxPlayers = 0;
    public double botsCheaterPercent = 0;
    public final List<CheatProfile> botsCheatTypes = new ArrayList<>();
    // maps
    public boolean mapRotation = true;
    public final List<String> disabledMaps = new ArrayList<String>();
    public int backgroundGames = 0;
    public final List<GameType> backgroundTypes = new ArrayList<>();
    /** Game types hidden from the lobby menus and rejected by queue: this server does not provide them. */
    public final List<GameType> hiddenGames = new ArrayList<>();
    public boolean botFill = true;
    public double fillMinSeconds = 20, fillMaxSeconds = 60, fillSpeed = 1.0;
    public double cheaterPercent = 0;
    public final List<CheatProfile> cheatTypes = new ArrayList<>();
    public double requeueChance = 0.55, lobbyChance = 0.25, leaveAfterElimination = 0.7;
    public String npcSkinBedwars = "", npcSkinSkywars = "";
    /** Players connecting from this machine (localhost) are made op on join, so a fresh server is usable at once. */
    public boolean opLocalPlayers = true;
    /** Match real players together. false = humans only ever share a game with bots (never other humans). */
    public boolean matchRealPlayers = true;
    /** Simulated server latency set by /setping (ms); used everywhere a ping is shown or tolerated. */
    public int simulatedPing = 0;

    private JavaPlugin plugin;

    public void load(JavaPlugin plugin) {
        this.plugin = plugin;
        ConfigurationSection c = plugin.getConfig().getConfigurationSection("core");
        if (c == null) c = new MemoryConfiguration();
        date = c.getString("date", date);
        Rank r = parseEnum(Rank.class, c.getString("default-rank"));
        if (r != null) defaultRank = r;
        ChatColor pc = parseEnum(ChatColor.class, c.getString("default-plus-color"));
        if (pc != null) defaultPlusColor = pc;
        defaultLevel = c.getInt("default-level", defaultLevel);
        if (c.isString("real-player-prefix")) realPlayerPrefix = c.getString("real-player-prefix");
        // branding
        ConfigurationSection b = plugin.getConfig().getConfigurationSection("branding");
        if (b != null) {
            serverName = b.getString("server-name", serverName);
            serverAddress = b.getString("server-address", serverAddress);
            storeAddress = b.getString("store-address", storeAddress);
        }
        HypixelFormat.setBrand(serverName, serverAddress, storeAddress);
        rawTabHeader = c.getString("tab.header", rawTabHeader);
        rawTabFooter = c.getString("tab.footer", rawTabFooter);
        // Every branding value comes from config.yml; templates only substitute placeholders.
        tabHeader = color(HypixelFormat.applyBrand(rawTabHeader));
        tabFooter = color(HypixelFormat.applyBrand(rawTabFooter));
        lobbyNumber = Math.max(1, c.getInt("lobby-number", lobbyNumber));
        lobbyCount = Math.max(1, Math.min(28, c.getInt("lobby-count", lobbyCount)));
        lobbyBots = Math.max(0, c.getInt("lobby-bots", lobbyBots));
        lobbyFakeTab = Math.max(0, c.getInt("lobby-fake-tab", lobbyFakeTab));
        fakePlayerCounts = c.getBoolean("fake-player-counts", fakePlayerCounts);
        // players section: fixed | dynamic | fake
        ConfigurationSection pl = plugin.getConfig().getConfigurationSection("players");
        if (pl != null) {
            countMode = pl.getString("count-mode", countMode).toLowerCase(java.util.Locale.ROOT);
            fixedCount = Math.max(0, pl.getInt("fixed-count", fixedCount));
            fakeCount = Math.max(0, pl.getInt("fake-count", fakeCount));
        }
        if (fakePlayerCounts && "dynamic".equals(countMode)) countMode = "fake";
        if (!countMode.equals("fixed") && !countMode.equals("fake")) countMode = "dynamic";
        // bots section (overrides / extends core.bot-fill and core.lobby-bots)
        ConfigurationSection bt = plugin.getConfig().getConfigurationSection("bots");
        if (bt != null) {
            botsEnabled = bt.getBoolean("enabled", botsEnabled);
            botsOnlyDuringGame = bt.getBoolean("only-during-game", botsOnlyDuringGame);
            botNameFormat = bt.getString("name-format", botNameFormat);
            botsMaxPlayers = Math.max(0, bt.getInt("max-players", botsMaxPlayers));
            if (bt.contains("cheater-percent")) botsCheaterPercent = Math.max(0, Math.min(100, bt.getDouble("cheater-percent", botsCheaterPercent)));
            else botsCheaterPercent = cheaterPercent;
            List<String> names = bt.getStringList("cheat-types");
            if (!names.isEmpty()) {
                for (String s : names) {
                    CheatProfile cp = parseEnum(CheatProfile.class, s);
                    if (cp != null && cp != CheatProfile.NONE) botsCheatTypes.add(cp);
                }
            }
        }
        if (botsCheatTypes.isEmpty()) botsCheatTypes.addAll(cheatTypes);
        cheaterPercent = botsCheaterPercent;
        if (!botsCheatTypes.isEmpty()) { cheatTypes.clear(); cheatTypes.addAll(botsCheatTypes); }
        // maps section
        ConfigurationSection mp = plugin.getConfig().getConfigurationSection("maps");
        if (mp != null) {
            mapRotation = mp.getBoolean("rotation", mapRotation);
            disabledMaps.clear();
            for (String s : mp.getStringList("disabled")) if (s != null && !s.trim().isEmpty()) disabledMaps.add(s.trim().toLowerCase(java.util.Locale.ROOT));
        }
        backgroundGames = Math.max(0, c.getInt("background-games", backgroundGames));
        backgroundTypes.clear();
        for (String s : c.getStringList("background-types")) {
            GameType t = GameType.byId(s);
            if (t != null) backgroundTypes.add(t);
        }
        if (backgroundTypes.isEmpty()) {
            backgroundTypes.add(GameType.BEDWARS_SOLO);
            backgroundTypes.add(GameType.SKYWARS_SOLO_NORMAL);
        }
        hiddenGames.clear();
        for (String s : c.getStringList("hidden-games")) {
            GameType t = GameType.byId(s);
            if (t != null && !hiddenGames.contains(t)) hiddenGames.add(t);
        }
        botFill = c.getBoolean("bot-fill.enabled", botFill);
        fillMinSeconds = Math.max(1, c.getDouble("bot-fill.min-seconds", fillMinSeconds));
        fillMaxSeconds = Math.max(fillMinSeconds, c.getDouble("bot-fill.max-seconds", fillMaxSeconds));
        fillSpeed = Math.max(0.05, c.getDouble("bot-fill.speed", fillSpeed));
        cheaterPercent = Math.max(0, Math.min(100, c.getDouble("bot-fill.cheater-percent", cheaterPercent)));
        cheatTypes.clear();
        for (String s : c.getStringList("bot-fill.cheat-types")) {
            CheatProfile cp = parseEnum(CheatProfile.class, s);
            if (cp != null && cp != CheatProfile.NONE) cheatTypes.add(cp);
        }
        if (cheatTypes.isEmpty()) {
            for (CheatProfile cp : CheatProfile.values()) if (cp != CheatProfile.NONE) cheatTypes.add(cp);
        }
        requeueChance = c.getDouble("bot-churn.requeue-chance", requeueChance);
        lobbyChance = c.getDouble("bot-churn.lobby-chance", lobbyChance);
        leaveAfterElimination = c.getDouble("bot-churn.leave-after-elimination", leaveAfterElimination);
        npcSkinBedwars = c.getString("npc-skins.bedwars", "");
        npcSkinSkywars = c.getString("npc-skins.skywars", "");
        opLocalPlayers = c.getBoolean("op-local-players", opLocalPlayers);
        matchRealPlayers = c.getBoolean("match-real-players", matchRealPlayers);
        simulatedPing = Math.max(0, Math.min(1000, c.getInt("simulated-ping", simulatedPing)));
        CoreUtil.simulatedPingMs = simulatedPing;
    }

    /** True when this game type is hidden (not provided by this server). */
    public boolean isHidden(GameType type) {
        return type != null && hiddenGames.contains(type);
    }

    /** Persist the fake date (used by /openhypixel date). */
    public void saveDate(String newDate) {
        date = newDate;
        plugin.getConfig().set("core.date", newDate);
        plugin.saveConfig();
    }

    public static String color(String s) { return s == null ? "" : ChatColor.translateAlternateColorCodes('&', s); }

    public static <E extends Enum<E>> E parseEnum(Class<E> type, String s) {
        if (s == null) return null;
        try { return Enum.valueOf(type, s.trim().toUpperCase().replace(' ', '_').replace("+", "_PLUS")); }
        catch (IllegalArgumentException e) { return null; }
    }
}
