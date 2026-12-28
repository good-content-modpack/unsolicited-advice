package com.goodcontent.advice;

import com.goodcontent.deathsdoor.api.event.InjuryEvent;
import com.goodcontent.depthscaledcaveencounters.api.event.CavePressureStartedEvent;
import com.goodcontent.heatpipes.api.event.*;
import com.goodcontent.heatpipes.food.FoodThermalService;
import com.goodcontent.nutritionandmetabolism.api.event.MetabolicDiscoveryEvent;
import com.goodcontent.oredeposits.api.event.DepositSurveyEvent;
import com.goodcontent.partaffixes.api.event.RuinousFluxEvent;
import com.goodcontent.timedexpeditions.api.event.FontAggregateReturnEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import static com.goodcontent.advice.Circular.*;
import static com.goodcontent.advice.Visits.*;

/** Keep observation local to the recipient. No scans of other players, inventories or machinery. */
public final class Incidents {
    private static final TagKey<Item> TOOLS = TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("tconstruct","modifiable/multipart"));
    private static final TagKey<Block> ROCK = TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("cross_mod_fixes","knapping_surfaces"));
    private static String id(ItemStack stack) { return String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem())); }
    private static void repeat(ServerPlayer p, Circular ad, int n, int seconds, int separationTicks) {
        var c = customer(p);
        if (c != null && c.eligible(ad,System.currentTimeMillis()) && c.repeated(ad,n,seconds,separationTicks)) pitch(p,ad);
    }
    // Index actual outcomes by actor and registry key. No world scans, party inference or ad rolls.
    private static final java.util.Map<String,Circular> LEADS = new java.util.HashMap<>();
    private static final java.util.Map<String,Circular> PRODUCTS = new java.util.HashMap<>();
    static {
        for (var ad : Circular.values()) if (ad.signal != null) {
            if (LEADS.put(ad.signal, ad) != null || PRODUCTS.put(ad.product, ad) != null)
                throw new IllegalStateException("Duplicate utility route: " + ad.id());
        }
    }
    private static void outcome(ServerPlayer p, String action, String key) {
        var c = customer(p);
        if (c == null || p instanceof net.minecraftforge.common.util.FakePlayer) return;
        var known = PRODUCTS.get(key);
        if (known != null) c.learned(known);
        var ad = LEADS.get(action + key);
        if (ad == null || !c.eligible(ad,System.currentTimeMillis()) || !c.repeated(ad,ad.threshold,600,1)) return;
        for (var stack : p.getInventory().items) {
            if (!stack.isEmpty() && ad.product.equals(id(stack))) { c.learned(ad); return; }
        }
        pitch(p,ad);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void placed(net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof ServerPlayer p)
            outcome(p,"set:",String.valueOf(ForgeRegistries.BLOCKS.getKey(e.getPlacedBlock().getBlock())));
    }
    @SubscribeEvent public static void smelted(PlayerEvent.ItemSmeltedEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) outcome(p,"smelt:",id(e.getSmelting()));
    }
    @SubscribeEvent public static void food(FoodThermalEpisodeEvent e) {
        if (e.getStage()==FoodThermalEpisodeEvent.Stage.FROZEN_USE_REJECTED) pitch(e.getPlayer(),FROZEN);
        else learned(e.getPlayer(),FROZEN);
    }
    @SubscribeEvent public static void sugar(MetabolicDiscoveryEvent e) {
        if (e.kind()==MetabolicDiscoveryEvent.Kind.SUGAR_CRASH && e.getEntity() instanceof ServerPlayer p) pitch(p,SUGAR);
    }
    @SubscribeEvent public static void temperature(BodyTemperatureEpisodeEvent e) {
        switch (e.getStage()) {
            case STRESSED_COLD -> pitch(e.getPlayer(),COLD);
            case STRESSED_HOT -> pitch(e.getPlayer(),HOT);
            default -> { }
        }
    }
    @SubscribeEvent public static void injury(InjuryEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var c = customer(p);
        if (c == null) return;
        if (e instanceof InjuryEvent.TraumaIncreased hit && hit.amplifiedExistingInjury()) pitch(p,TRAUMA);
        if (e instanceof InjuryEvent.EnteredDoor) pitch(p,DOOR);
        if (e instanceof InjuryEvent.FinalDeath death) {
            String cause = death.source().getEntity() instanceof Mob mob ? String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType())) : "";
            boolean same = !cause.isEmpty() && cause.equals(c.history.getString("LastMob"));
            c.history.putString("LastMob",cause);
            c.pending = null;
            c.clearInteractionEvidence();
            pitch(p,same ? NEMESIS : DEATH);
            save(p,c);
        }
    }
    @SubscribeEvent public static void flux(RuinousFluxEvent e) { if (e.getDestroyed()) pitch(e.getPlayer(),FLUX); }
    @SubscribeEvent public static void heat(CoolantSafetyEvent e) {
        if (e.getStage()==CoolantSafetyEvent.Stage.EXCESS_HEAT_OBSERVED) pitch(e.getPlayer(),HEAT);
    }
    @SubscribeEvent public static void deposit(DepositSurveyEvent e) {
        if (e.kind()==DepositSurveyEvent.Kind.SAMPLE_READ) repeat(e.player(),SAMPLE,3,300,20);
    }
    @SubscribeEvent public static void expedition(FontAggregateReturnEvent e) { pitch(e.getPlayer(),FONT); }
    @SubscribeEvent public static void cave(CavePressureStartedEvent e) { pitch(e.player,CAVE); }

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getAmount()<=0) return;
        var c = customer(p);
        if (c==null) return;
        c.combatUntil=c.active+400;
        var d=e.getSource();
        if (d.is(DamageTypes.FALL) && e.getAmount()>=2) repeat(p,FALL,2,600,40);
        else if (d.is(DamageTypes.DROWN)) repeat(p,DROWN,2,600,120);
        else if (d.is(DamageTypes.LIGHTNING_BOLT)) pitch(p,LIGHTNING);
        else if (d.is(DamageTypeTags.IS_FIRE)) repeat(p,FIRE,2,600,300);
        else if (d.is(DamageTypeTags.IS_PROJECTILE) && d.getEntity()==p) pitch(p,RETURN);
        else if (d.is(DamageTypes.FALLING_BLOCK) || d.is(DamageTypes.FALLING_ANVIL)) pitch(p,ROOF);
    }
    @SubscribeEvent public static void attack(AttackEntityEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            var c=customer(p);
            if (c!=null) c.combatUntil=c.active+400;
        }
    }
    @SubscribeEvent public static void finish(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var c = customer(p);
        if (c==null) return;
        var stack=e.getItem();
        String item=id(stack);
        if ((stack.is(Items.POTION) && PotionUtils.getPotion(stack)==Potions.WATER) || item.equals("thirst:terracotta_water_bowl")) {
            var tag=stack.getTag();
            if (tag==null || !tag.contains("Purity")) return;
            if (tag.getInt("Purity")!=3) repeat(p,DIRTY,2,900,20);
            else {
                learned(p,DIRTY);
                CuriosApi.getCuriosInventory(p).resolve().flatMap(h -> h.getStacksHandler("water")).ifPresent(slot -> {
                    if (slot.getStacks().getSlots() == 0) return;
                    if (slot.getStacks().getStackInSlot(0).isEmpty()) repeat(p,MANUAL,3,1200,20);
                    else learned(p,MANUAL);
                });
            }
        } else if (stack.isEdible()) {
            c.meals=item.equals(c.lastMeal) ? c.meals+1 : 1;
            c.lastMeal=item;
            if (item.equals("heat_pipes:spoiled_meat") || item.equals("heat_pipes:spoiled_produce")
                    || FoodThermalService.INSTANCE.stage(stack).ordinal()>=FoodThermalService.Stage.SPOILED.ordinal()) pitch(p,SPOILED);
            else if (c.meals < 5 || !pitch(p,MENU)) outcome(p,"eat:",item);
        }
    }
    private static void learned(ServerPlayer p,Circular ad) {
        var c=customer(p);
        if (c!=null) c.learned(ad);
    }
    @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var result=e.getCrafting();
        outcome(p,"make:",id(result));
        if (result.is(Items.CRAFTING_TABLE)) repeat(p,TABLES,3,1200,10);
        else if (id(result).equals("tconstruct:crafting_station")) learned(p,TABLES);
        else if (result.is(Items.TORCH)) repeat(p,TORCH,6,600,1);
        else if (result.is(TOOLS)) {
            var c=customer(p);
            if (c==null) return;
            for (int i=0;i<e.getInventory().getContainerSize();i++) {
                var input = e.getInventory().getItem(i);
                if (input.is(result.getItem())) {
                    if (changedToolMaterials(input.getTag(), result.getTag())) learned(p,REPLACE);
                    return; // Repair alone is not a part replacement or repeated tool crafting.
                }
            }
            if (!id(result).equals(c.lastTool)) { c.lastTool=id(result); c.tools=0; }
            if (++c.tools>=3) pitch(p,REPLACE);
        }
    }
    static boolean changedToolMaterials(net.minecraft.nbt.CompoundTag before, net.minecraft.nbt.CompoundTag after) {
        if (before == null || after == null) return false;
        var original = before.getList("tic_materials", net.minecraft.nbt.Tag.TAG_STRING);
        var replacement = after.getList("tic_materials", net.minecraft.nbt.Tag.TAG_STRING);
        return !original.isEmpty() && original.size() == replacement.size() && !original.equals(replacement);
    }

    record TradeClick(long tick, WanderingTrader trader) {}
    record BoxClick(long tick, BlockEntity storage) {}
    record FrameClick(ItemFrame frame, InteractionHand hand, ItemStack before) {}

    @SubscribeEvent public static void attemptedSleep(PlayerSleepInBedEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getPos() != null) {
            var c = customer(p);
            if (c != null) c.triedBed = c.active;
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void clicked(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var c=customer(p);
        if (c==null) return;
        c.boxClick = null;
        var state=p.level().getBlockState(e.getPos());
        if (e.isCanceled()) {
            if (e.getCancellationResult().consumesAction() && e.getItemStack().is(Items.FLINT) && state.is(ROCK))
                repeat(p,FLINT,4,120,1);
            return;
        }
        if (e.getUseBlock() == Event.Result.DENY) return;
        var blockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (state.is(net.minecraftforge.common.Tags.Blocks.CHESTS) || state.is(net.minecraft.world.level.block.Blocks.BARREL) ||
                (blockId != null && blockId.getNamespace().equals("sophisticatedstorage"))) {
            var storage = p.level().getBlockEntity(e.getPos());
            if (storage != null) c.boxClick = new BoxClick(c.active, storage);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void interact(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var c=customer(p);
        if (c==null) return;
        if (e.getTarget() instanceof WanderingTrader t) c.tradeClick = new TradeClick(c.active, t);
        if (e.getTarget() instanceof ItemFrame frame && frame.getItem().isEmpty() && e.getItemStack().is(Advice.PAPER.get()))
            c.frameClick = new FrameClick(frame, e.getHand(), e.getItemStack().copy());
    }
    @SubscribeEvent public static void opened(PlayerContainerEvent.Open e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var c=customer(p);
        if (c==null) return;
        var trade = c.tradeClick;
        var box = c.boxClick;
        c.tradeClick = null;
        c.boxClick = null;
        if (trade != null && trade.tick() == c.active && e.getContainer() instanceof MerchantMenu menu) {
            var trader = trade.trader();
            if (trader.getTradingPlayer() == p && menu.getOffers() == trader.getOffers()) {
                if (!trader.getUUID().equals(c.merchant) || c.active - c.previousTrade > 1800) c.reopens = 0;
                c.merchant = trader.getUUID();
                c.previousTrade = c.active;
                if (++c.reopens >= 4) pitch(p, TRADE);
            }
        }
        if (box != null && box.tick() == c.active && c.eligible(ONION,System.currentTimeMillis())
                && matchesStorage(e.getContainer(), box.storage())) {
            int boxes=c.opened(p.level().dimension().location().toString(), box.storage().getBlockPos().asLong());
            if (boxes>0) pitch(p,ONION,boxes);
        }
    }
    private static boolean matchesStorage(AbstractContainerMenu menu, BlockEntity storage) {
        if (menu instanceof ChestMenu chest && storage instanceof Container expected) {
            var actual = chest.getContainer();
            return actual == expected || actual instanceof CompoundContainer pair && pair.contains(expected);
        }
        // Optional provider, stable native getter. Never infer its backing block from slot types.
        for (Class<?> type = menu.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageContainerMenu")) continue;
            try { return type.getMethod("getStorageBlockEntity").invoke(menu) == storage; }
            catch (ReflectiveOperationException | LinkageError unavailable) { return false; }
        }
        return false;
    }
    @SubscribeEvent public static void pickup(PlayerEvent.ItemPickupEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (e.getStack().is(Advice.PAPER.get())) {
            if (p.getInventory().countItem(Advice.PAPER.get())>=8) pitch(p,COLLECT);
        } else {
            if (p.getInventory().getFreeSlot()==-1) repeat(p,FULL,3,600,200);
            outcome(p,"take:",id(e.getStack()));
        }
    }
    @SubscribeEvent public static void toss(ItemTossEvent e) {
        if (e.getPlayer() instanceof ServerPlayer p && e.getEntity().getItem().is(Advice.PAPER.get())) pitch(p,TOSS);
    }
    @SubscribeEvent public static void held(LivingEquipmentChangeEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var tool=e.getTo();
        var known=PRODUCTS.get(id(tool));
        if (known!=null) learned(p,known);
        if (tool.is(TOOLS) && tool.isDamageableItem() && tool.getDamageValue()*10>=tool.getMaxDamage()*9)
            repeat(p,WORN,2,600,200);
    }
    static boolean displayedFromHand(ItemStack before, ItemStack after, ItemStack framed) {
        if (framed.isEmpty() || !ItemStack.isSameItemSameTags(before, framed)) return false;
        return before.getCount() == 1 ? after.isEmpty()
            : after.getCount() == before.getCount() - 1 && ItemStack.isSameItemSameTags(before, after);
    }
    // Wait until vanilla has finished the interaction, rather than assuming a click succeeded.
    static void settle(ServerPlayer p, Customer c) {
        c.tradeClick = null;
        c.boxClick = null;
        var click = c.frameClick;
        c.frameClick = null;
        if (click != null && !click.frame().isRemoved() && click.frame().level() == p.level()
                && displayedFromHand(click.before(), p.getItemInHand(click.hand()), click.frame().getItem())) pitch(p, DISPLAY);
        if (c.triedBed>=0 && c.active-c.triedBed>=2) {
            if (!p.isSleeping()) repeat(p,SLEEP,3,300,20);
            c.triedBed=-1;
        }
    }
}
