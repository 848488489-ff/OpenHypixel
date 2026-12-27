/*
 * Ported from discursion/hypixel2020 (FSOracle/ProjectLegacy) under the MIT License.
 * Copyright (c) 2026 discursion.
 */
package net.openhypixel.pit;

import net.openhypixel.api.bot.AimIntent;
import net.openhypixel.api.bot.Bot;
import net.openhypixel.api.bot.BotBrain;
import net.openhypixel.bots.ai.BotContext;
import net.openhypixel.bots.ai.motor.Motor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/** Dedicated Pit brain. Not a BaseBrain, so global lobby reconciliation leaves it alone. */
final class PitBrain implements BotBrain {
    private final PitBotManager owner;
    private BotContext ctx;
    private Player selected;
    private Player lastTarget;
    private boolean wasAlive = true;
    PitBrain(PitBotManager owner) { this.owner = owner; }
    public void start(Bot b) {
        ctx = new BotContext(b);
        ctx.combat.allowPearl = false;
        ctx.combat.allowFireball = false;
        ctx.combat.allowThrowables = false;
        ctx.combat.allowRod = false;
        ctx.combat.allowBow = false;
        ctx.combat.allowGapple = false;
        ctx.combat.items.allowPotions = false;
        ctx.combat.items.allowLava = false;
        ctx.combat.items.allowFire = false;
    }
    public void tick(Bot b) {
        if (ctx == null || b.isRemoved()) return;
        ctx.tick++;
        ctx.motor.beginTick();
        ctx.chat.tick(); // flush queued chat (this brain is not a BaseBrain, so the global tick hook does not run)
        Location pos = ctx.pos();
        boolean alive = ctx.player.isOnline() && !ctx.player.isDead() && ctx.player.getHealth() > 0;
        if (!alive) {
            if (wasAlive) ctx.chat.died(true, false, false); // bots in the Pit usually die to another player
            wasAlive = false;
            ctx.motor.halt(); return;
        }
        wasAlive = true;
        // The bot finished off the player it was fighting: one gg / ez line, spaced by the Chatter cooldown.
        if (lastTarget != null && (lastTarget.isDead() || !lastTarget.isOnline() || lastTarget.getWorld() != pos.getWorld())) {
            ctx.chat.kill(false);
            lastTarget = null;
        }
        if (PitLayout.isSafe(pos.getX(), pos.getY(), pos.getZ())) {
            selected = null;
            lastTarget = null;
            ctx.combat.disengage();
            if (ctx.tick % 300 == 0) ctx.chat.lobbyIdle(); // occasional idle line, low chance
            walk(new Location(pos.getWorld(), 0.5, pos.getY(), 0.5));
        } else {
            if (selected != null && (selected == ctx.player || !owner.validTarget(selected)
                    || selected.getWorld() != pos.getWorld() || selected.getLocation().distanceSquared(pos) > 1024)) {
                selected = null;
                ctx.combat.disengage();
            }
            // Staggered re-evaluation limits ray casts and avoids constant target thrashing.
            if (ctx.tick % 10 == 0) {
                Player best = null;
                double bestScore = 1024;
                for (Player p : pos.getWorld().getPlayers()) {
                    if (p == ctx.player || !owner.validTarget(p)) continue;
                    double distance = p.getLocation().distanceSquared(pos);
                    if (distance > 1024) continue;
                    // A modest preference for the current opponent avoids oscillating.
                    double score = distance * (p == selected ? 0.81 : 1.0);
                    if (score < bestScore && ctx.player.hasLineOfSight(p)) {
                        bestScore = score;
                        best = p;
                    }
                }
                selected = best;
            }
            if (selected == null) ctx.combat.disengage();
            else {
                if (selected != lastTarget && !selected.isDead()) lastTarget = selected;
                ctx.perception.tick();
                if (ctx.combat.target() != selected) ctx.combat.engage(selected);
                ctx.combat.tick();
                if (!ctx.combat.engaged()) walk(selected.getLocation());
            }
        }
        ctx.motor.flush();
    }
    private void walk(Location target) {
        Location pos = ctx.pos();
        ctx.motor.aimPoint(Motor.P_TASK, target.clone().add(0, 1.4, 0), AimIntent.NAVIGATE, 4.0);
        ctx.motor.moveToward(target.getX() - pos.getX(), target.getZ() - pos.getZ());
        ctx.motor.sprint(true);
        ctx.motor.jump(ctx.c.collidedHorizontally());
    }
    public void stop(Bot b) {
        if (ctx == null) return;
        ctx.combat.disengage();
        ctx.nav.stop();
        ctx.motor.halt();
    }
}
