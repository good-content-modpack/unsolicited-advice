package com.goodcontent.advice;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.level.ChunkEvent;

/** Per-dimension sign index: never load a sign's chunk to honour the sign. */
final class Exclusions extends SavedData {
    private final Map<Long, Set<BlockPos>> cells = new HashMap<>();
    private final Map<Long, Set<BlockPos>> byChunk = new HashMap<>();
    static Exclusions get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(Exclusions::load, Exclusions::new, Advice.ID + "_signs");
    }
    void change(BlockPos p, boolean add) {
        long key = SectionPos.asLong(p.getX() >> 6, p.getY() >> 6, p.getZ() >> 6);
        long chunk = ChunkPos.asLong(p);
        if (add) {
            p = p.immutable();
            if (!byChunk.computeIfAbsent(chunk, ignored -> new HashSet<>()).add(p)) return;
            cells.computeIfAbsent(key, ignored -> new HashSet<>()).add(p);
        } else {
            if (!removeFrom(byChunk, chunk, p)) return;
            removeFrom(cells, key, p);
        }
        setDirty();
    }

    private static boolean removeFrom(Map<Long, Set<BlockPos>> index, long key, BlockPos p) {
        var bucket = index.get(key);
        if (bucket == null || !bucket.remove(p)) return false;
        if (bucket.isEmpty()) index.remove(key);
        return true;
    }

    void reconcile(ChunkPos chunk, Set<BlockPos> notices) {
        var known = byChunk.getOrDefault(chunk.toLong(), Set.of());
        for (var pos : List.copyOf(known)) if (!notices.contains(pos)) change(pos, false);
        for (var pos : notices) if (ChunkPos.asLong(pos) == chunk.toLong()) change(pos, true);
    }

    static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) return;
        var server = level.getServer();
        if (server.isSameThread()) {
            reconcileLoadedChunk(level, chunk);
        } else {
            // A provider may post off-thread. Never scan or edit saved data there; skip a replaced chunk.
            server.execute(() -> {
                var pos = chunk.getPos();
                if (level.getChunkSource().getChunkNow(pos.x, pos.z) == chunk) reconcileLoadedChunk(level, chunk);
            });
        }
    }

    private static void reconcileLoadedChunk(ServerLevel level, LevelChunk chunk) {
        var notices = new HashSet<BlockPos>();
        var notice = Advice.SIGN.get();
        var pos = chunk.getPos();
        var sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            var section = sections[i];
            if (!section.maybeHas(state -> state.is(notice))) continue;
            int yBase = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                if (section.getBlockState(x, y, z).is(notice)) {
                    notices.add(new BlockPos(pos.getMinBlockX() + x, yBase + y, pos.getMinBlockZ() + z));
                }
            }
        }
        get(level).reconcile(pos, notices);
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
