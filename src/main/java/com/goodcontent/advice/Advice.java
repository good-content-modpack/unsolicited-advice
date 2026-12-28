package com.goodcontent.advice;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(Advice.ID)
public final class Advice {
    static final String ID = "unsolicited_advice";
    static ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath(ID, name); }
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final RegistryObject<Item> PAPER = ITEMS.register("circular", Leaflet::new);
    static final RegistryObject<Block> SIGN = BLOCKS.register("no_soliciting", Notice::new);
    static final RegistryObject<EntityType<Runner>> RUNNER = ENTITIES.register("representative", () ->
        EntityType.Builder.of(Runner::new, MobCategory.MISC).sized(.6f, 1.95f).noSave().noSummon()
            .build(id("representative").toString()));
    static final ForgeConfigSpec.BooleanValue ENABLED, STARTER_CLIPBOARD;
    private static final ForgeConfigSpec CONFIG;
    static {
        var builder = new ForgeConfigSpec.Builder();
        ENABLED = builder.comment("Disable visits without removing existing signs or correspondence.").define("visits", true);
        STARTER_CLIPBOARD = builder.comment("Issue a reusable Create clipboard after initial spawn selection, independently of visits.")
            .define("starterClipboard", true);
        CONFIG = builder.build();
    }

    public Advice() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register("no_soliciting", () -> new BlockItem(SIGN.get(), new Item.Properties()) {
            @Override public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> out, TooltipFlag flag) {
                out.add(Component.translatable("unsolicited_advice.radius"));
                out.add(Component.translatable("unsolicited_advice.law").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        });
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(RUNNER.get(), Runner.attributes()));
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, CONFIG);
        MinecraftForge.EVENT_BUS.addListener(Exclusions::onChunkLoad);
        MinecraftForge.EVENT_BUS.register(Visits.class);
        MinecraftForge.EVENT_BUS.register(Incidents.class);
        MinecraftForge.EVENT_BUS.register(StarterClipboard.class);
    }

    static ItemStack print(Circular edition, int count, int boxes) {
        ItemStack stack = new ItemStack(PAPER.get(), count);
        stack.getOrCreateTag().putString("Edition", edition.id());
        if (edition == Circular.ONION) stack.getOrCreateTag().putInt("Boxes", boxes);
        if (edition == Circular.FALL && boxes>0) stack.getOrCreateTag().putInt("FollowUp",boxes);
        return stack;
    }

    static Circular edition(ItemStack stack) {
        var tag = stack.getTag();
        return tag == null ? Circular.FULL : Circular.byId(tag.getString("Edition"));
    }

    static final class Leaflet extends Item {
        Leaflet() { super(new Properties()); }
        @Override public Component getName(ItemStack stack) {
            return Component.literal(edition(stack).copy(0, stack.hasTag() ? stack.getTag().getInt("FollowUp") : 0).title());
        }
        @Override public int getBurnTime(ItemStack stack, RecipeType<?> type) { return 100; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            var stack = p.getItemInHand(hand);
            if (level.isClientSide) Reader.open(stack);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        @Override public void onDestroyed(ItemEntity entity) {
            if (entity.getOwner() instanceof ServerPlayer p && (entity.isOnFire() || entity.isInLava() ||
                entity.getBlockStateOn().is(net.minecraft.tags.BlockTags.FIRE) || entity.level().getBlockState(entity.blockPosition()).is(net.minecraft.tags.BlockTags.FIRE)))
                Visits.pitch(p, Circular.BURN);
        }
    }

    static final class Notice extends HorizontalDirectionalBlock {
        Notice() { super(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion().strength(1).pushReaction(PushReaction.BLOCK)); }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
            return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }
        @Override public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return state.getValue(FACING).getAxis() == net.minecraft.core.Direction.Axis.X ? box(6,0,0,10,16,16) : box(0,0,6,16,16,10);
        }
        @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
            if (level instanceof ServerLevel server && !old.is(this)) Exclusions.get(server).change(pos,true);
        }
        @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
            if (level instanceof ServerLevel server && !next.is(this)) Exclusions.get(server).change(pos,false);
            super.onRemove(state,level,pos,next,moving);
        }
    }
}
