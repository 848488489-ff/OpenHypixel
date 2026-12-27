/*
 * Ported from discursion/hypixel2020 (FSOracle/ProjectLegacy) under the MIT License.
 * Copyright (c) 2026 discursion.
 */
package net.openhypixel.duels;

import net.openhypixel.api.bot.AimIntent;
import net.openhypixel.api.game.GameState;
import net.openhypixel.api.game.GameType;
import net.openhypixel.bots.ai.brain.GameBrain;
import net.openhypixel.bots.ai.combat.Combat;
import net.openhypixel.bots.ai.inv.Inv;
import net.openhypixel.bots.ai.motor.BlockPlacer;
import net.openhypixel.bots.ai.motor.Motor;
import net.openhypixel.bots.ai.world.Shape;
import net.openhypixel.bots.ai.world.WorldView;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Bot opponent for Duels. Melee modes reuse the shared combat AI with mode-appropriate options (Boxing: sword only;
 * NoDebuff: splash heals; Classic: rod/bow/flint). Bridge pushes for the enemy goal along the deck and turns to
 * fight when the opponent threatens its own goal or hits it at close range.
 */
public final class DuelBrain extends GameBrain {
    private final DuelGame g;
    private long lastHurtTick = -1000;
    private boolean configured, defending;
    private int tntCooldown = 60;
    private BlockPlacer placer;

    DuelBrain(DuelGame g) { super(g); this.g = g; }

    private void configure() {
        if (configured) return;
        configured = true;
        Combat c = ctx.combat;
        c.leash = 100;
        c.allowPearl = false;
        c.allowFireball = false;
        c.allowThrowables = false;
        switch (g.type) {
            case DUELS_BOXING:
                c.allowRod = false; c.allowBow = false; c.allowGapple = false;
                c.items.allowPotions = false; c.items.allowLava = false; c.items.allowFire = false;
                break;
            case DUELS_NODEBUFF:
                c.allowRod = false; c.allowBow = false; c.allowGapple = false;
                c.items.allowPotions = true; c.items.allowLava = false; c.items.allowFire = false;
                break;
            case DUELS_BRIDGE:
                c.allowRod = false; c.allowBow = true; c.allowGapple = true;
                c.items.allowLava = false; c.items.allowFire = false;
                break;
            case DUELS_UHC:
            case DUELS_OP:
                // enchanted duels: bots use their bow and eat golden apples to heal (no natural regen)
                c.allowRod = false; c.allowBow = true; c.allowGapple = true;
                c.items.allowLava = false; c.items.allowFire = false;
                break;
            case DUELS_SUMO:
            case DUELS_FIST:
                // bare-knuckle: no projectiles, no consumables, just close combat
                c.allowRod = false; c.allowBow = false; c.allowGapple = false;
                c.items.allowPotions = false; c.items.allowLava = false; c.items.allowFire = false;
                break;
            case DUELS_TNT:
                // TNT Duel: close combat plus primed TNT thrown at the opponent (no bow, no heals)
                c.allowRod = false; c.allowBow = false; c.allowGapple = false;
                c.items.allowPotions = false; c.items.allowLava = false; c.items.allowFire = false;
                break;
            default:
                c.allowRod = true; c.allowBow = true; c.allowGapple = false;
                c.items.allowLava = false; c.items.allowFire = true;
        }
    }

    @Override protected void onGameStart() { configure(); }

    @Override
    public void onHurt(Player attacker, double damage) {
        super.onHurt(attacker, damage);
        if (ctx != null) lastHurtTick = ctx.tick;
    }

    @Override
    protected void think() {
        pollState();
        configure();
        if (g.state != GameState.PLAYING || g.paused) {
            if (ctx.combat.engaged()) ctx.combat.disengage();
            if (ctx.tick % 200 == 0) ctx.chat.lobbyIdle(); // occasional chat while waiting for an opponent
            return;
        }
        Player opp = g.opponent(ctx.player);
        if (opp == null || !opp.isOnline() || opp.getWorld() != ctx.player.getWorld()) return;
        if (g.type == GameType.DUELS_PARKOUR) {
            // run the course to the gold finish pad instead of fighting
            if (ctx.combat.engaged()) ctx.combat.disengage();
            walk(g.arena.goals[0].center(g.world));
            return;
        }
        if (g.type == GameType.DUELS_TNT) {
            tnt(opp);
            return;
        }
        if (g.type != GameType.DUELS_BRIDGE) { fight(opp); return; }
        int side = g.side(ctx.player);
        if (side < 0) return;
        Location me = ctx.pos();
        Location myGoal = g.arena.goals[side].center(g.world);
        double oppToMyGoal = hd(opp.getLocation(), myGoal), meToMyGoal = hd(me, myGoal);
        boolean defend = oppToMyGoal < 12 && oppToMyGoal < meToMyGoal + 4;
        boolean threatened = ctx.tick - lastHurtTick < 60 && me.distance(opp.getLocation()) < 5;
        if (defend != defending) { defending = defend; if (defend) g.log("DUELS_BOT_DEFEND game=" + g.id() + " bot=" + ctx.player.getName() + " oppToGoal=" + Math.round(oppToMyGoal)); }
        if (defend || threatened) { fight(opp); return; }
        if (ctx.combat.engaged()) ctx.combat.disengage();
        Location enemy = g.arena.goals[1 - side].center(g.world);
        double gx = enemy.getX();
        Location target;
        if (Math.abs(me.getX() - gx) > 3.5) target = new Location(g.world, gx - Math.signum(gx) * 3.0, DuelArena.FLOOR + 1, 1.5);
        else target = new Location(g.world, gx, DuelArena.FLOOR + 1, enemy.getZ());
        walk(target);
    }

    /**
     * TNT Duel: throw primed TNT at the opponent by placing it into a free cell near their feet (the placement
     * itself is lit immediately by DuelsModule.onPlace -> DuelGame.igniteTnt, so the bot only needs to place the
     * block). While placing we hold still; the moment the block count grows the TNT is away and we cool down.
     */
    private void tnt(Player opp) {
        if (placer != null && placer.active()) {
            int before = g.placed.size();
            BlockPlacer.Result r = placer.tick();
            if (g.placed.size() > before) {
                g.log("DUELS_TNT_PLACED game=" + g.id() + " bot=" + ctx.player.getName());
                placer.cancel();
                tntCooldown = 80 + ctx.rng.nextInt(60);
            } else if (r != BlockPlacer.Result.RUNNING) {
                placer.cancel();
                tntCooldown = 40 + ctx.rng.nextInt(40);
            }
            return; // stand still while placing, then resume the melee pressure
        }
        if (--tntCooldown > 0) { fight(opp); return; }
        double d = hd(ctx.pos(), opp.getLocation());
        if (d < 3 || d > 16 || !Inv.has(ctx.player, Inv.TNT)) { fight(opp); return; }
        int[] cell = findTntCell(opp);
        if (cell == null) { tntCooldown = 20; fight(opp); return; }
        if (placer == null) placer = new BlockPlacer(ctx);
        placer.start(cell[0], cell[1], cell[2], Inv.TNT);
        g.log("DUELS_TNT_THROW game=" + g.id() + " bot=" + ctx.player.getName()
                + " at=" + cell[0] + "," + cell[1] + "," + cell[2]);
        int before = g.placed.size();
        BlockPlacer.Result r = placer.tick();
        if (g.placed.size() > before) { placer.cancel(); tntCooldown = 80 + ctx.rng.nextInt(60); }
        else if (r != BlockPlacer.Result.RUNNING) { placer.cancel(); tntCooldown = 40 + ctx.rng.nextInt(40); }
    }

    /** A free, support-backed air cell near the opponent (not on top of the bot), inside the bot's reach. */
    private int[] findTntCell(Player opp) {
        WorldView wv = ctx.world();
        Location me = ctx.pos();
        Location ol = opp.getLocation();
        int ox = ol.getBlockX(), oy = ol.getBlockY(), oz = ol.getBlockZ();
        int[] best = null;
        double bestOpp = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 0) continue;
                int x = ox + dx, y = oy, z = oz + dz;
                if (!Shape.passable(wv.shape(x, y, z))) continue;
                byte below = wv.shape(x, y - 1, z);
                if (below != Shape.FULL && below != Shape.HIGH && below != Shape.LOW) continue;
                if (BlockPlacer.interactable(wv.type(x, y - 1, z))) continue;
                double ex = x + 0.5 - me.getX(), ey = y + 0.5 - me.getY(), ez = z + 0.5 - me.getZ();
                if (Math.sqrt(ex * ex + ey * ey + ez * ez) > 4.0) continue;
                if (!BlockPlacer.cellFree(new Location(g.world, x, y, z))) continue;
                double toOpp = Math.sqrt(dx * dx + dz * dz);
                if (toOpp < bestOpp) { bestOpp = toOpp; best = new int[]{x, y, z}; }
            }
        }
        return best;
    }

    private void fight(Player opp) {
        if (ctx.combat.target() != opp) ctx.combat.engage(opp);
        ctx.combat.tick();
        if (!ctx.combat.engaged()) walk(opp.getLocation());
    }

    private void walk(Location t) {
        Location me = ctx.pos();
        ctx.motor.aimPoint(Motor.P_TASK, t.clone().add(0, 1.4, 0), AimIntent.NAVIGATE, 4.0);
        ctx.motor.moveToward(t.getX() - me.getX(), t.getZ() - me.getZ());
        ctx.motor.sprint(true);
        ctx.motor.jump(ctx.c.collidedHorizontally());
    }

    private static double hd(Location a, Location b) {
        double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Override public String toString() { return "DuelBrain[" + g.type.id() + "]"; }
}
