package com.goodcontent.advice;

import net.minecraft.nbt.CompoundTag;
import java.util.*;

/** Durable correspondence, short-lived evidence. Never save an outstanding sales call. */
final class Customer {
    static final int MINUTE = 1200;
    static final long DAY_MS = 86_400_000L;
    final CompoundTag history;
    private final EnumMap<Circular,Deque<Long>> counts = new EnumMap<>(Circular.class);
    private final Deque<Opening> searches = new ArrayDeque<>();
    private record Opening(long time, long location) {}
    long active, due, quiet, deadline, retry, combatUntil;
    Circular pending;
    int detail, meals;
    String lastMeal = "";
    UUID merchant;
    int reopens, tools, frame = -1;
    long triedBed = -1, boxClick = -1, traderClick = -1, boxPos;
    String lastTool = "";
    boolean busy, failed;
    long lastSave;

    Customer(CompoundTag history) {
        this.history = history;
        active = history.getLong("Active");
        quiet = Math.max(20L * MINUTE, history.getLong("Quiet"));
        lastSave = active;
    }
    CompoundTag snapshot() {
        history.putLong("Active", active);
        history.putLong("Quiet", quiet);
        lastSave = active;
        return history.copy();
    }
    boolean suspended(long now) { return now < history.getLong("Until"); }
    boolean eligible(Circular e, long now) {
        return !failed && !busy && pending == null && active >= quiet && !suspended(now)
            && active >= history.getLong(e.id()) && !history.getBoolean("learned_" + e.id());
    }
    void learned(Circular e) {
        history.putBoolean("learned_" + e.id(), true);
        if (pending == e) pending = null;
    }
    boolean repeated(Circular e, int n, int seconds, int separation) {
        var times = counts.computeIfAbsent(e, k -> new ArrayDeque<>());
        while (!times.isEmpty() && active-times.getFirst() > seconds*20L) times.removeFirst();
        if (!times.isEmpty() && active-times.getLast() < separation) return false;
        times.addLast(active);
        if (times.size() < n) return false;
        times.clear();
        return true;
    }
    int opened(long pos) {
        while (!searches.isEmpty() && active-searches.getFirst().time > 1800) searches.removeFirst();
        if (searches.size() == 64) searches.removeFirst();
        searches.addLast(new Opening(active,pos));
        int distinct = (int)searches.stream().mapToLong(Opening::location).distinct().count();
        if (distinct < 10 || searches.size() < distinct+2) return 0;
        searches.clear();
        return distinct;
    }
    void book(Circular e, int quantity, int delay) {
        pending = e;
        detail = e == Circular.FALL ? history.getInt("StairLetters") : quantity;
        due = active + delay;
        retry = due;
        deadline = due + 2*MINUTE;
    }
    void sent(Circular edition) {
        pending = null;
        boolean sequel = edition == Circular.FALL && detail<2;
        if (edition == Circular.FALL) history.putInt("StairLetters",sequel ? detail+1 : 0);
        history.putLong(edition.id(), sequel ? quiet : active + 360L*MINUTE);
    }
    Circular killed(long now) {
        int n = history.getInt("Turnover") + 1;
        history.putInt("Turnover", n % 3);
        if (n == 3) {
            pending = null;
            history.putLong("Until", now + DAY_MS);
            return Circular.STRIKE;
        }
        return n == 1 ? Circular.REPLACEMENT : Circular.HIRING;
    }
}
