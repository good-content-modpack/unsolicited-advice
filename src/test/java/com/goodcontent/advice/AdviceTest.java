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
    @Test void everyEditionHasCopyAndAStableIdentity() {
        var ids = new HashSet<String>();
        for (Circular e : Circular.values()) {
            var copy=e.copy(14,0);
            assertTrue(ids.add(e.id()));
            assertFalse(copy.title().isBlank() || copy.text().isBlank() || copy.close().isBlank());
            assertFalse(copy.text().contains("{"));
            assertTrue(copy.text().length()+copy.close().length()<335,e.id());
        }
        assertEquals(100,ids.size());
        assertEquals(40,Arrays.stream(Circular.values()).filter(e -> e.signal == null).count());
        assertTrue(ONION.copy(14,0).text().contains("14 different"));
    }
    @Test void allSixtyUtilityRoutesAreDistinctPersonalAndSuppressible() {
        var routes = new HashSet<String>();
        var products = new HashSet<String>();
        var dealers = new HashMap<String,Integer>();
        for (var ad : Circular.values()) if (ad.signal != null) {
            assertTrue(ad.signal.matches("(set|take|smelt|make|eat):[a-z_]+:[a-z0-9_]+"),ad.signal);
            assertTrue(routes.add(ad.signal));
            assertTrue(products.add(ad.product));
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
        for(int i=0;i<100;i++) assertEquals(0,c.opened(42));
        c.active+=1801;
        for(int i=0;i<14;i++) assertEquals(0,c.opened(i));
        assertEquals(0,c.opened(12));
        assertEquals(14,c.opened(5));
        assertEquals(0,c.opened(5));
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
        assertFalse(new Customer(next.snapshot()).eligible(FALL,86_400_001L));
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
        zones.change(first,false);
        assertTrue(zones.covers(first.east(64)));
        zones.change(second,false);
        assertFalse(zones.covers(first.east(64)));
    }
}
