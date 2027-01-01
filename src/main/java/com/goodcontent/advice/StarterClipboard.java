package com.goodcontent.advice;

import com.goodcontent.lineage.api.LineageApi;
import com.goodcontent.lineage.api.LineagePlayerDataApi;
import com.goodcontent.scoutyourspawn.integration.PlayerStartFinalizedEvent;
import com.mojang.logging.LogUtils;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class StarterClipboard {
    private static final ResourceLocation KEY = Advice.id("starter_clipboard");
    private static final String PENDING = KEY + "_pending";
    private static final String RETRY_AT = KEY + "_retry_at";
    private static final long RETRY_DELAY_MILLIS = 60_000L;

    // Kits can clear the inventory. Wait for Scout to commit the start, then release the player.
    @SubscribeEvent public static void ready(PlayerStartFinalizedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer || !Advice.STARTER_CLIPBOARD.get()) return;
        var data = player.getPersistentData();
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putByte(PENDING, (byte) 1);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    @SubscribeEvent public static void deliver(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 20 != 0 || player.isSpectator() || !player.isAlive()) return;
        var data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) return;
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        byte state = persisted.getByte(PENDING);
        if (state == 0 || !Advice.STARTER_CLIPBOARD.get()) return;
        // Backoff follows the persisted grant, not the age of the current player entity.
        long now = System.currentTimeMillis();
        if (state == 2 && !retryDue(now, persisted.getLong(RETRY_AT))) return;
        int slot = player.getInventory().getFreeSlot();
        if (slot < 0) return; // Never replace kit contents or drop paperwork into the world.
        try {
            var receipt = LineagePlayerDataApi.read(player.server, KEY, player.getUUID());
            long generation = LineageApi.snapshot(player.server).generation();
            // Pre-generation receipts represent the initial kit. Only a later generation can reissue.
            if (ActionItems.due(receipt.getBoolean("Issued"), receipt.getLong("Generation"), generation)) {
                var stack = writtenClipboard();
                // Fail closed on storage errors. The server thread owns the reserved empty slot.
                receipt.putBoolean("Issued", true);
                receipt.putLong("Generation", generation);
                LineagePlayerDataApi.write(player.server, KEY, player.getUUID(), receipt);
                player.getInventory().setItem(slot, stack);
                player.getInventory().setChanged();
                player.inventoryMenu.broadcastChanges();
            }
            persisted.remove(PENDING);
            persisted.remove(RETRY_AT);
        } catch (IOException | RuntimeException ex) {
            persisted.putByte(PENDING, (byte) 2);
            persisted.putLong(RETRY_AT, now + RETRY_DELAY_MILLIS);
            if (state != 2) LogUtils.getLogger().error("Cannot issue starter clipboard to {}; deferring", player.getUUID(), ex);
        }
    }

    static boolean retryDue(long now, long retryAt) {
        // No old timestamp, elapsed backoff, or a clock reset far beyond the scheduled window.
        return retryAt <= now || retryAt - now > RETRY_DELAY_MILLIS;
    }

    private static ItemStack writtenClipboard() throws IOException {
        var item = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("create", "clipboard"));
        if (item == null || item == net.minecraft.world.item.Items.AIR) throw new IOException("Create clipboard missing");
        var stack = new ItemStack(item);
        var entries = ActionItems.draw(ThreadLocalRandom.current()).stream()
            .map(line -> new ClipboardEntry(false, Component.literal(line))).toList();
        ClipboardEntry.saveAll(List.of(entries), stack);
        ClipboardOverrides.switchTo(ClipboardOverrides.ClipboardType.WRITTEN, stack);
        return stack;
    }
}
