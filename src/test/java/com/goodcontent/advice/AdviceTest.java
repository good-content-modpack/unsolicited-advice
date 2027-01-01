package com.goodcontent.advice;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.goodcontent.advice.Circular.*;

class AdviceTest {
    private Customer ready() {
        var c = new Customer(new CompoundTag());
        c.active = 20L*Customer.MINUTE;
        return c;
    }
    @Test void starterPaperworkIsOncePerGenerationNotPerLife() {
        assertTrue(ActionItems.due(false, 0, 0));
        assertFalse(ActionItems.due(true, 0, 0));
        assertTrue(ActionItems.due(true, 0, 1));
        assertFalse(ActionItems.due(true, 1, 1));
        assertFalse(ActionItems.due(true, 2, 1));
        assertTrue(ActionItems.due(true, 1, 4));
    }

    @Test void everyEditionHasCopyAndAStableIdentity() {
        var ids = new HashSet<String>();
        for (Circular e : Circular.values()) {
            var copy=e.copy(14,0);
            assertTrue(ids.add(e.id()));
            assertSame(e, Circular.byId(e.id()));
            assertFalse(copy.title().isBlank() || copy.text().isBlank() || copy.close().isBlank());
            assertFalse(copy.text().contains("{"));
            assertTrue(copy.text().length()+copy.close().length()<335,e.id());
        }
        assertEquals(100,ids.size());
        assertEquals(40,Arrays.stream(Circular.values()).filter(e -> e.signal == null).count());
        assertTrue(ONION.copy(14,0).text().contains("14 different"));
        assertSame(FULL, Circular.byId(null));
        assertSame(FULL, Circular.byId(""));
        assertSame(FULL, Circular.byId("unrecognized"));
    }
    @Test void narrationIncludesResolvedFollowUpAndStockist() {
        var copy = FALL.copy(0, 2);
        String followUp = Reader.narration(FALL, copy).getString();
        assertTrue(followUp.contains(copy.title()) && followUp.contains(copy.text()) && followUp.contains(copy.close()));
        assertNotEquals(Reader.narration(FALL, FALL.copy(0, 0)).getString(), followUp);
        var stockist = MILL.copy(0, 0);
        String dealer = Reader.narration(MILL, stockist).getString();
        assertTrue(dealer.contains(stockist.text()) && dealer.contains(stockist.close()) && dealer.contains(MILL.stockist()));
    }
    @Test void allSixtyUtilityRoutesAreDistinctPersonalAndSuppressible() {
        var routes = new HashSet<String>();
        var products = new HashSet<String>();
        var dealers = new HashMap<String,Integer>();
        for (var ad : Circular.values()) if (ad.signal != null) {
            assertTrue(ad.signal.matches("(set|take|smelt|make|eat):[a-z_]+:[a-z0-9_]+"),ad.signal);
            assertTrue(routes.add(ad.signal));
            assertTrue(products.add(ad.product));
            assertFalse(ad.product.startsWith("exposure:"));
            assertFalse(ad.signal.endsWith(":"+ad.product));
            dealers.merge(ad.dealer,1,Integer::sum);
            var c=ready();
            for(int i=1;i<=ad.threshold;i++) {
                c.active++;
                assertEquals(i==ad.threshold,c.repeated(ad,ad.threshold,600,1));
            }
            c.book(ad,0,400);
            c.learned(ad);
            assertNull(c.pending);
            assertFalse(new Customer(c.snapshot()).eligible(ad,0));
            assertTrue(ready().eligible(ad,0));
        }
        assertEquals(Map.of("Power",12,"Motion",12,"Endurance",12,"Control",12,"Renewal",12),dealers);
    }
    @Test void searchRequiresDistinctLocationsAndRevisitsInsideTheWindow() {
        Customer c=ready();
        for(int i=0;i<100;i++) assertEquals(0,c.opened("minecraft:overworld",42));
        c.active+=1801;
        for(int i=0;i<14;i++) assertEquals(0,c.opened("minecraft:overworld",i));
        assertEquals(0,c.opened("minecraft:overworld",12));
        assertEquals(14,c.opened("minecraft:overworld",5));
        assertEquals(0,c.opened("minecraft:overworld",5));
    }
    @Test void equalCoordinatesInDifferentDimensionsAreDistinctStorageVisits() {
        Customer c = ready();
        for (int i = 0; i < 5; i++) {
            assertEquals(0, c.opened("minecraft:overworld", i));
            assertEquals(0, c.opened("minecraft:the_nether", i));
        }
        assertEquals(0, c.opened("minecraft:overworld", 0));
        assertEquals(10, c.opened("minecraft:the_nether", 0));
    }
    @Test void inactiveCourierExpiresAndCannotReleaseItsReplacement() {
        var c = ready();
        var oldCourier = UUID.randomUUID();
        var newCourier = UUID.randomUUID();
        c.startCourier(oldCourier);
        c.active += 500;
        assertNull(c.expireCourier());
        assertTrue(c.busy());
        c.active++;
        assertEquals(oldCourier, c.expireCourier());
        assertFalse(c.busy());
        c.startCourier(newCourier);
        c.removeCourier(oldCourier);
        assertTrue(c.ownsCourier(newCourier));
        c.removeCourier(newCourier);
        assertFalse(c.busy());
    }
    @Test void ineligibleBurnDoesNotEraseTossAndReturnNoticeSurvivesAnUnsentBooking() {
        var c = ready();
        c.book(TOSS, 0, 400);
        c.history.putLong(BURN.id(), c.active + 1);
        assertFalse(c.eligible(BURN, 0));
        assertSame(TOSS, c.pending);
        c.active++;
        assertTrue(c.eligible(BURN, 0));
        c.book(BURN, 0, 400);
        assertSame(BURN, c.pending);
        c.pending = null;
        c.history.putLong("Until", 42);
        c.book(BACK, 0, 400);
        var reloaded = new Customer(c.snapshot());
        assertTrue(reloaded.history.contains("Until"));
        assertTrue(reloaded.eligible(BACK, 42));
        reloaded.sent(BACK);
        assertFalse(reloaded.history.contains("Until"));
    }
    @Test void incidentsDoNotDoubleCountDamageTicksOrStaleMistakes() {
        Customer c=ready();
        assertFalse(c.repeated(FALL,2,60,20));
        c.active+=10;
        assertFalse(c.repeated(FALL,2,60,20));
        c.active+=1200;
        assertFalse(c.repeated(FALL,2,60,20));
        c.active+=20;
        assertTrue(c.repeated(FALL,2,60,20));
        assertFalse(c.repeated(FALL,2,60,20));
    }
    @Test void onePendingNoBacklogAndLearningCancelsAPitch() {
        Customer c=new Customer(new CompoundTag());
        assertFalse(c.eligible(MANUAL,0));
        c.active=c.quiet;
        assertTrue(c.eligible(MANUAL,0));
        c.book(MANUAL,0,400);
        assertFalse(c.eligible(FALL,0));
        assertNull(new Customer(c.snapshot()).pending);
        c.learned(MANUAL);
        assertTrue(c.eligible(FALL,0));
        assertFalse(new Customer(c.snapshot()).eligible(MANUAL,0));
    }
    @Test void threeDeathsSuspendOnlyTheKillerAcrossReloadsForExactlyOneRealDay() {
        var c=ready();
        assertEquals(REPLACEMENT,c.killed(0));
        assertEquals(HIRING,c.killed(1));
        var next=new Customer(c.snapshot());
        next.book(ONION,12,500);
        assertEquals(STRIKE,next.killed(2));
        assertNull(next.pending);
        next = new Customer(next.snapshot());
        assertFalse(next.eligible(FALL,86_400_001L));
        assertTrue(next.eligible(FALL,86_400_002L));
        assertTrue(ready().eligible(FALL,2));
        assertEquals(REPLACEMENT,next.killed(86_400_003L));
    }
    @Test void correspondenceRemembersLandingsNotUnsentDrafts() {
        Customer c=ready();
        var headings=new HashSet<String>();
        for(int i=0;i<3;i++) {
            assertTrue(c.eligible(FALL,1));
            c.book(FALL,0,500);
            assertEquals(i,c.detail);
            assertTrue(headings.add(FALL.copy(0,c.detail).title()));
            c.quiet=c.active+45L*Customer.MINUTE;
            c.sent(FALL);
            c=new Customer(c.snapshot());
            assertFalse(c.eligible(ONION,1));
            c.active=c.quiet;
        }
        assertFalse(c.eligible(FALL,1));
        assertTrue(c.eligible(ONION,1));
    }
    @Test void reconcilesRestoredAndRemovedNoticesInOnlyTheLoadedChunk() {
        var chunk = new net.minecraft.world.level.ChunkPos(-5, 8);
        var stale = new BlockPos(chunk.getMinBlockX(), -60, chunk.getMinBlockZ());
        var restored = stale.above(200);
        var other = stale.east(200);
        var zones = new Exclusions();
        zones.change(stale, true);
        zones.change(other, true);
        zones = Exclusions.load(zones.save(new CompoundTag()));
        assertTrue(zones.covers(stale));
        assertFalse(zones.covers(restored));
        zones.reconcile(chunk, java.util.Set.of(restored));
        assertFalse(zones.covers(stale));
        assertTrue(zones.covers(restored));
        assertTrue(zones.covers(other));
        zones = Exclusions.load(zones.save(new CompoundTag()));
        assertTrue(zones.covers(restored));
        assertTrue(zones.covers(other));
        assertFalse(zones.isDirty());
        zones.reconcile(chunk, java.util.Set.of(restored));
        assertFalse(zones.isDirty(), "consistent chunk reload must not rewrite saved data");
    }

    @Test void signBoundaryOverlapAndReload() {
        var zones=new Exclusions();
        var first=new BlockPos(-1,78,-65);
        var second=first.east(128);
        zones.change(first,true);
        assertTrue(zones.covers(first.east(64)));
        assertTrue(zones.covers(first.below(64)));
        assertFalse(zones.covers(first.east(64).above()));
        assertFalse(zones.covers(first.east(65)));
        zones.change(second,true);
        zones=Exclusions.load(zones.save(new CompoundTag()));
        assertTrue(zones.covers(first.west(1)));
        assertTrue(zones.covers(second.east(1)));
        zones.change(first,false);
        assertTrue(zones.covers(first.east(64)));
        zones.change(second,false);
        assertFalse(zones.covers(first.east(64)));
    }
}
