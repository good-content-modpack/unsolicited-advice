package com.goodcontent.advice;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Per-dimension sign index: never load a sign's chunk to honour the sign. */
final class Exclusions extends SavedData {
    private final Map<Long, Set<BlockPos>> cells = new HashMap<>();
    static Exclusions get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(Exclusions::load, Exclusions::new, Advice.ID + "_signs");
    }
    void change(BlockPos p, boolean add) {
        long key = SectionPos.asLong(p.getX() >> 6, p.getY() >> 6, p.getZ() >> 6);
        if (add) cells.computeIfAbsent(key, k -> new HashSet<>()).add(p.immutable());
        else if (cells.containsKey(key)) {
            var bucket = cells.get(key);
            bucket.remove(p);
            if (bucket.isEmpty()) cells.remove(key);
        }
        setDirty();
    }
    boolean covers(BlockPos p) {
        if (cells.isEmpty()) return false;
        int x = p.getX() >> 6, y = p.getY() >> 6, z = p.getZ() >> 6;
        for (int i=x-1;i<=x+1;i++) for (int j=y-1;j<=y+1;j++) for (int k=z-1;k<=z+1;k++) {
            var signs = cells.get(SectionPos.asLong(i,j,k));
            if (signs != null) for (var sign : signs) if (sign.distSqr(p) <= 64*64) return true;
        }
        return false;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("Signs", cells.values().stream().flatMap(Collection::stream).mapToLong(BlockPos::asLong).toArray());
        return tag;
    }
    static Exclusions load(CompoundTag tag) {
        var result = new Exclusions();
        for (long l : tag.getLongArray("Signs")) result.change(BlockPos.of(l),true);
        result.setDirty(false);
        return result;
    }
}
