package net.openhypixel.core;

import net.openhypixel.api.OpenHypixel;
import net.openhypixel.api.Module;
import net.openhypixel.api.core.ProfileService;
import net.openhypixel.api.core.ScoreboardService;
import net.openhypixel.api.game.GameManager;
import net.openhypixel.core.command.AdminCommand;
import net.openhypixel.core.command.LobbyCommand;
import net.openhypixel.core.command.PlayCommand;
import net.openhypixel.core.gui.MenuListener;
import net.openhypixel.core.lobby.LobbyBots;
import net.openhypixel.core.lobby.LobbyManager;
import net.openhypixel.core.lobby.npc.NpcManager;
import net.openhypixel.core.packet.PacketInjector;
import net.openhypixel.core.profile.ChatListener;
import net.openhypixel.core.profile.ProfileServiceImpl;
import net.openhypixel.core.profile.StatsListener;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Core: Netty packet injection, profiles/ranks/chat, scoreboards/nametags/tab, matchmaking + bot queue filler,
 * the main/Bed Wars/SkyWars lobbies (items, menus, NPCs, protection, idle bots) and the /play, /lobby, /openhypixel commands.
 */
public final class CoreModule implements Module {
    private Core core;
    private PacketInjector injector;
    private net.openhypixel.core.scoreboard.TabListService tabList;
    private final java.util.List<Listener> listeners = new java.util.ArrayList<>();

    @Override public String name() { return "core"; }

    /** Set the fake scoreboard date everywhere. */
    public static void applyDate(String date) { HypixelFormat.setDate(date); }

    @Override
    public void enable(JavaPlugin plugin) {
        CoreConfig config = new CoreConfig();
        config.load(plugin);
        applyDate(config.date);

        core = new Core(plugin, config);
        core.scoreboards.setDefaultTab(config.tabHeader, config.tabFooter);
        core.lobby = new LobbyManager(core);
        core.games.setLobbyHooks(core.lobby);
        core.npcs = new NpcManager(core);
        core.lobbyBots = new LobbyBots(core);
        core.leaderboardDisplay = new net.openhypixel.core.lobby.LeaderboardDisplay(core);
        core.profiles.setChangeListener(new ProfileServiceImpl.ChangeListener() {
            @Override public void profileChanged(Player p) { core.lobby.profileChanged(p); }
        });

        OpenHypixel.register(ProfileService.class, core.profiles);
        OpenHypixel.register(ScoreboardService.class, core.scoreboards);
        OpenHypixel.register(GameManager.class, core.games);

        injector = new PacketInjector(plugin.getLogger());
        // order matters within a priority: profiles/scoreboards first so the lobby can use them on join
        register(plugin, injector);
        register(plugin, core.profiles);
        register(plugin, core.scoreboards);
        register(plugin, new ChatListener(core));
        register(plugin, new StatsListener(core.profiles));
        register(plugin, core.games);
        register(plugin, new MenuListener());
        register(plugin, core.lobby);
        register(plugin, core.npcs);
        net.openhypixel.core.combat.Knockback knockback = new net.openhypixel.core.combat.Knockback();
        knockback.load(plugin.getConfig().getConfigurationSection("core.knockback"));
        register(plugin, knockback);

        // per-world tab list isolation + red "*" marker for real players; the lobby tab is padded with fake
        // entries only when real lobby bots are not running (lobby-bots: 0), so the tab count is honest
        int fakeTab = config.lobbyBots > 0 ? 0 : config.lobbyFakeTab;
        tabList = new net.openhypixel.core.scoreboard.TabListService(plugin, config.realPlayerPrefix, fakeTab);
        core.tabList = tabList;
        register(plugin, tabList);
        tabList.start();

        // ViaVersion soft compatibility notice
        if (plugin.getConfig().getBoolean("via.enabled", true)) {
            if (Bukkit.getPluginManager().getPlugin("ViaVersion") != null) {
                plugin.getLogger().info("[via] ViaVersion detected - legacy protocol compatibility enabled (1.8.x NMS checks stay active).");
            } else {
                plugin.getLogger().info("[via] ViaVersion not installed; running native 1.8.8 protocol only.");
            }
        }

        // store GUI (/store)
        net.openhypixel.core.store.StoreCommand storeCmd = new net.openhypixel.core.store.StoreCommand(core.store);
        PluginCommand sc = plugin.getCommand("store");
        if (sc != null) { sc.setExecutor(storeCmd); sc.setTabCompleter(storeCmd); }

        register(plugin, new net.openhypixel.core.command.HelpMenu());
        command(plugin, "play", new PlayCommand(core));
        command(plugin, "lobby", new LobbyCommand(core));
        command(plugin, "ping", new net.openhypixel.core.command.PingCommand(core));
        command(plugin, "setping", new net.openhypixel.core.command.PingCommand(core));
        command(plugin, "lb", new net.openhypixel.core.command.LeaderboardCommand(core));
        AdminCommand admin = new AdminCommand(core);
        PluginCommand h = plugin.getCommand("openhypixel");
        if (h != null) { h.setExecutor(admin); h.setTabCompleter(admin); }
        PluginCommand play = plugin.getCommand("play");
        if (play != null) play.setTabCompleter(new PlayCommand(core));

        injector.injectAll();
        core.filler.start();
        // everything below needs the other modules (maps, bots) which enable after core
        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override public void run() {
                core.lobby.applyWorldSettings();
                core.lobby.start();
                core.npcs.start();
                core.lobbyBots.start();
                if (core.leaderboardDisplay != null) {
                    core.leaderboardDisplay.configure(plugin.getConfig().getConfigurationSection("core.leaderboard-display"));
                    core.leaderboardDisplay.start();
                }
                core.atest.configure(plugin.getConfig().getConfigurationSection("core.actest"));
                core.atest.start();
            }
        });
        Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            @Override public void run() { core.profiles.saveAll(); }
        }, 20L * 300, 20L * 300);
    }

    private void register(JavaPlugin plugin, Listener l) {
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(l, plugin);
        listeners.add(l);
    }

    private static void command(JavaPlugin plugin, String name, org.bukkit.command.CommandExecutor ex) {
        PluginCommand c = plugin.getCommand(name);
        if (c != null) c.setExecutor(ex);
    }

    @Override
    public void disable() {
        if (core == null) return;
        try { core.games.shutdownAll(); } catch (Throwable ignored) {}
        try { core.npcs.stop(); } catch (Throwable ignored) {}
        try { if (core.leaderboardDisplay != null) core.leaderboardDisplay.stop(); } catch (Throwable ignored) {}
        try { core.atest.stop(); } catch (Throwable ignored) {}
        core.profiles.saveAll();
        if (injector != null) injector.uninjectAll();
        if (tabList != null) tabList.stop();
        core.scoreboards.shutdown();
        for (Listener l : listeners) HandlerList.unregisterAll(l);
        listeners.clear();
        core = null;
    }
}
