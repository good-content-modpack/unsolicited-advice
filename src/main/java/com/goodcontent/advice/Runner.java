package com.goodcontent.advice;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** A temporary courier, deliberately not a villager: no trading, POI, raids, reputation or saves. */
final class Runner extends PathfinderMob {
    private static final String[] NAMES = {"Bert", "Egbert", "Cecil", "Mavis", "Agnes", "Horace", "Edna", "Reginald"};
    private ServerPlayer recipient;
    private Customer customer;
    private Circular edition;
    private int detail;
    private BlockPos start;
    private int leaving;
    private int overloadedTicks;
    Runner(EntityType<? extends Runner> type, Level level) { super(type,level); }
    static AttributeSupplier attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,10).add(Attributes.MOVEMENT_SPEED,.35)
            .add(Attributes.FOLLOW_RANGE,54).build();
    }
    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity other) {}
    @Override protected void doPush(Entity other) {}
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void onRemovedFromWorld() {
        if (customer != null) customer.busy = false;
        super.onRemovedFromWorld();
    }
    static void dispatch(ServerPlayer p, Customer c) {
        var level = p.serverLevel();
        var zones = Exclusions.get(level);
        Runner r = new Runner(Advice.RUNNER.get(),level);
        for (int attempt=0; attempt<4; attempt++) {
            double angle = p.getRandom().nextDouble()*Math.PI*2;
            int range = 24 + p.getRandom().nextInt(25);
            var sample = BlockPos.containing(p.getX()+range*Math.cos(angle),p.getY(),p.getZ()+range*Math.sin(angle));
            if (!level.hasChunkAt(sample)) continue;
            var pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,sample);
            if (!level.getWorldBorder().isWithinBounds(pos) || Math.abs(pos.getY()-p.getY())>8 || zones.covers(pos)
                    || !level.getFluidState(pos).isEmpty() || !level.getBlockState(pos.below()).isSolidRender(level,pos.below())) continue;
            r.moveTo(pos,0,0);
            if (!level.noCollision(r) || !r.hasLineOfSight(p)) continue;
            // moveTo does not set onGround. GroundPathNavigation refuses the initial path
            // before the first physics tick unless the spawn actually has footing.
            if (level.noCollision(r, r.getBoundingBox().move(0, -.01, 0))) continue;
            r.setOnGround(true);
            var path = r.getNavigation().createPath(p,1);
            if (path == null || !path.canReach()) continue;
            r.recipient = p;
            r.customer = c;
            r.edition = c.pending;
            r.detail = c.detail;
            r.start = pos;
            r.setCustomName(Component.literal(NAMES[level.random.nextInt(NAMES.length)] + ", Sales"));
            if (level.addFreshEntity(r)) {
                com.mojang.logging.LogUtils.getLogger().debug("Advice runner {} dispatched: {}", r.getId(), r.edition);
                c.busy = true;
                c.pending = null;
                c.quiet = c.active + (45L + level.random.nextInt(31))*Customer.MINUTE;
                r.getNavigation().moveTo(path,1.35);
                Visits.save(p,c);
            }
            return;
        }
    }
    private void toss(Circular ad, int count) {
        var target = recipient == null ? position() : recipient.position();
        Vec3 v = target.subtract(position()).multiply(1,0,1).normalize().scale(.18);
        var drop = new ItemEntity(level(),getX(),getEyeY()-.3,getZ(),Advice.print(ad,count,detail),v.x,.13,v.z);
        drop.setPickUpDelay(30);
        level().addFreshEntity(drop);
    }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || !isAlive()) return;
        if (recipient == null || tickCount>500 || recipient.isRemoved() || !recipient.isAlive() || recipient.level()!=level
                || Visits.customer(recipient)!=customer || customer.failed || customer.suspended(System.currentTimeMillis())) {
            discard(); return;
        }
        if (leaving>0) {
            if (++leaving>105 || distanceToSqr(recipient)>26*26 || Exclusions.get(level).covers(blockPosition())) discard();
            return;
        }
        var zones = Exclusions.get(level);
        if (zones.covers(blockPosition()) || zones.covers(recipient.blockPosition()) || distanceToSqr(recipient)>60*60
                || customer.history.getBoolean("learned_"+edition.id())) {
            discard(); return;
        }
        // Keep the existing dispatch veto. Once en route, don't throw away an hour's
        // cooldown on one slow sample. No additional path requests under pressure.
        boolean overloaded = level.getServer().getAverageTickTime()>50;
        overloadedTicks = overloaded ? overloadedTicks + 1 : 0;
        if (overloadedTicks >= 100 || (tickCount%20 == 0 && !Visits.safe(recipient,customer))) {
            com.mojang.logging.LogUtils.getLogger().debug("Advice runner {} aborted at tick {}, overloaded ticks {}", getId(),tickCount,overloadedTicks);
            discard(); return;
        }
        if (distanceToSqr(recipient)<4 && hasLineOfSight(recipient)) {
            if (!Visits.safe(recipient,customer)) { discard(); return; }
            if (overloaded) { getNavigation().stop(); return; }
            // Mimic a shoulder bump with our own recoil; never move the other player.
            swing(InteractionHand.MAIN_HAND);
            setDeltaMovement(position().subtract(recipient.position()).normalize().scale(.28));
            toss(edition,edition==Circular.TOSS ? 3 : 1+random.nextInt(3));
            playSound(SoundEvents.VILLAGER_YES,1,.88f);
            customer.sent(edition);
            Visits.save(recipient,customer);
            leaving=1;
            getNavigation().moveTo(start.getX()+.5,start.getY(),start.getZ()+.5,1.4);
        } else if (!overloaded && tickCount%20==0) getNavigation().moveTo(recipient,1.35);
    }
    @Override protected void dropAllDeathLoot(DamageSource source) {
        if (!(level() instanceof ServerLevel level)) return;
        Circular insert = null;
        if (getKillCredit() instanceof ServerPlayer killer) {
            Customer c = Visits.customer(killer);
            if (c != null && !c.failed && !c.suspended(System.currentTimeMillis())) {
                insert = c.killed(System.currentTimeMillis());
                Visits.save(killer,c);
            }
        }
        if (!Exclusions.get(level).covers(blockPosition()) && edition!=null) {
            toss(edition,5+random.nextInt(5));
            if (insert!=null) toss(insert,1);
        }
    }
}
