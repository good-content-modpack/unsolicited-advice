package com.goodcontent.advice;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value=Dist.CLIENT, modid=Advice.ID, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class Reader extends Screen {
    private final Circular ad;
    private final Circular.Copy copy;
    private static final int INK = 0xff25172a;
    private Reader(ItemStack stack) {
        super(stack.getHoverName());
        ad = Advice.edition(stack);
        var tag = stack.getTag();
        copy = ad.copy(tag==null ? 0 : tag.getInt("Boxes"),tag==null ? 0 : tag.getInt("FollowUp"));
    }
    static void open(ItemStack stack) { Minecraft.getInstance().setScreen(new Reader(stack)); }
    @SubscribeEvent public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> layer == 0 ? Advice.edition(stack).press.paper : 0xffffff, Advice.PAPER.get());
    }
    @SubscribeEvent public static void renderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Advice.RUNNER.get(), ctx -> new MobRenderer<Runner,VillagerModel<Runner>>(ctx,
            new VillagerModel<>(ctx.bakeLayer(ModelLayers.WANDERING_TRADER)), .45f) {
            @Override public ResourceLocation getTextureLocation(Runner entity) { return Advice.id("textures/entity/representative.png"); }
        });
    }
    private int paragraph(GuiGraphics g, Component text, int y, float size, int color) {
        g.pose().pushPose();
        g.pose().translate(0,y,0);
        g.pose().scale(size,size,1);
        int h = 0;
        for (FormattedCharSequence line : font.split(text, (int)(220 / size))) {
            g.drawString(font,line,-font.width(line)/2,h,color,false);
            h += 11;
        }
        g.pose().popPose();
        return y + (int)(size*h);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        float scale = Math.max(.1f, Math.min(2f,Math.min(width/268f,height/244f)));
        g.pose().pushPose();
        g.pose().translate(width/2f,height/2f,0);
        g.pose().scale(scale,scale,1);
        g.fill(-126,-114,126,114,0xff000000 | ad.press.paper);
        g.renderOutline(-122,-110,244,220,INK);
        g.renderOutline(-120,-108,240,216,INK);
        paragraph(g,Component.literal(ad.press.imprint),-98,1,INK);
        g.hLine(-110,110,-84,INK);
        int y = paragraph(g,Component.literal(copy.title()).withStyle(net.minecraft.ChatFormatting.BOLD),-75,1.4f,0xff791327);
        y = paragraph(g,Component.literal(copy.text()),y+10,1,INK);
        g.hLine(-40,40,y+5,INK);
        paragraph(g,Component.literal(copy.close()).withStyle(net.minecraft.ChatFormatting.ITALIC),y+15,1,INK);
        if (ad.dealer != null) paragraph(g,Component.literal(ad.stockist()),94,.9f,INK);
        g.pose().popPose();
    }
    @Override public Component getNarrationMessage() {
        return narration(ad, copy);
    }
    static Component narration(Circular edition, Circular.Copy copy) {
        var text = Component.literal(copy.title()).append(". ").append(copy.text()).append(" ").append(copy.close());
        return edition.dealer == null ? text : text.append(" ").append(edition.stockist());
    }
    @Override public boolean isPauseScreen() { return false; }
}
