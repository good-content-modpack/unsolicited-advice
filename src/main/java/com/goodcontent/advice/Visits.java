package com.goodcontent.advice;

import com.goodcontent.deathsdoor.RevivalManager;
import com.goodcontent.lineage.api.LineagePlayerDataApi;
import com.goodcontent.pillagerscouts.api.CampaignStatusApi;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.io.IOException;
import java.util.*;

public final class Visits {
    private static final Map<UUID,Customer> online = new HashMap<>();
    private static final Set<UUID> failedLoads = new HashSet<>();
    private static final net.minecraft.resources.ResourceLocation KEY = Advice.id("mail");
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && Advice.ENABLED.get()) loadOnce(p);
    }
    private static void loadOnce(ServerPlayer p) {
        if (p instanceof FakePlayer || online.containsKey(p.getUUID()) || failedLoads.contains(p.getUUID())) return;
        try {
            online.put(p.getUUID(), new Customer(LineagePlayerDataApi.read(p.server, KEY, p.getUUID())));
        } catch (IOException | RuntimeException ex) {
            failedLoads.add(p.getUUID());
            LogUtils.getLogger().error("Cannot read correspondence; skipping visits this session", ex);
        }
    }
    static void save(ServerPlayer p, Customer c) {
        if (c == null || c.failed) return;
        try { LineagePlayerDataApi.write(p.server, KEY, p.getUUID(), c.snapshot()); }
        catch (IOException | RuntimeException ex) {
            c.failed = true;
            c.pending = null;
            LogUtils.getLogger().error("Cannot save correspondence; suspending visits this session", ex);
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            save(p,online.remove(p.getUUID()));
            failedLoads.remove(p.getUUID());
        }
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { online.clear(); failedLoads.clear(); }
    @SubscribeEvent public static void moved(PlayerEvent.PlayerChangedDimensionEvent e) {
        var c = online.get(e.getEntity().getUUID());
        if (c != null) {
            c.pending = null;
            c.clearInteractionEvidence();
        }
    }
    static Customer customer(ServerPlayer p) {
        return (!Advice.ENABLED.get() || p.isCreative() || p.isSpectator()) ? null : online.get(p.getUUID());
    }
    static boolean pitch(ServerPlayer p, Circular ad) { return pitch(p,ad,0); }
    static boolean pitch(ServerPlayer p, Circular ad, int boxes) {
        var c = customer(p);
        if (c == null) return false;
        // Customer admits BURN as a possible replacement without dropping a valid TOSS on rejection.
        if (!c.eligible(ad,System.currentTimeMillis()) || Exclusions.get(p.serverLevel()).covers(p.blockPosition())) return false;
        c.book(ad,boxes,400+p.getRandom().nextInt(1401));
        return true;
    }
    static boolean safe(ServerPlayer p, Customer c) {
        var body=RevivalManager.snapshot(p);
        if (body.atDoor() || body.serverTick()<body.healingLockedUntil() || body.traumaCount()>0) return false;
        var pressure=CampaignStatusApi.state(p);
        if (pressure==CampaignStatusApi.PressureState.APPROACHING || pressure==CampaignStatusApi.PressureState.MATERIALIZED) return false;
        return !c.failed && p.isAlive() && !p.isPassenger() && !p.isSleeping() && !p.isFallFlying()
            && p.onGround() && !p.isInWaterOrBubble() && !p.isInLava() && !p.isOnFire() && !p.isFreezing()
            && p.getHealth() >= p.getMaxHealth()*.75 && p.containerMenu == p.inventoryMenu
            && c.active >= c.combatUntil
            && !p.serverLevel().isRaided(p.blockPosition())
            && p.serverLevel().getEntities(p,p.getBoundingBox().inflate(16,8,16), e -> e instanceof Enemy && e.isAlive()).isEmpty();
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !Advice.ENABLED.get()) return;
        if (!p.isCreative() && !p.isSpectator()) loadOnce(p);
        var c = customer(p);
        if (c == null || c.failed || !p.isAlive()) return;
        c.active++;
        Incidents.settle(p,c);
        if (c.active-c.lastSave >= Customer.MINUTE*5) save(p,c);
        if (c.active % 20 != 0) return;
        UUID expired = c.expireCourier();
        if (expired != null && p.serverLevel().getEntity(expired) instanceof Runner runner) runner.discard();
        if (c.busy()) return;
        long now = System.currentTimeMillis();
        // A blocked or aborted visit must leave the return notice pending until actual delivery.
        if (c.history.contains("Until") && !c.suspended(now) && c.active>=c.quiet) pitch(p,Circular.BACK);
        if (c.pending == null) return;
        var level = p.serverLevel();
        if (c.active > c.deadline || c.suspended(now) || Exclusions.get(level).covers(p.blockPosition())) {
            c.pending = null;
            return;
        }
        if (c.active < c.retry || p.server.getAverageTickTime() > 50 || !safe(p,c)) return;
        c.retry = c.active + 200;
        if (level.getEntitiesOfClass(Runner.class,p.getBoundingBox().inflate(72)).isEmpty()) Runner.dispatch(p,c);
    }
}
