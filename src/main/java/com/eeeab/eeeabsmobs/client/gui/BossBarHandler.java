package com.eeeab.eeeabsmobs.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.BossEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

public class BossBarHandler {

    public static void renderBossBar(CustomizeGuiOverlayEvent.BossEventProgress event, BossBarConfig config) {
        GuiGraphicsExtractor guiGraphics = event.getGuiGraphics();
        int y = event.getY();
        int w = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int j = y - 9;
        // 基础血条
        Profiler.get().push("modBossBarBase");
        drawBar(guiGraphics, event.getX() + 1, y + config.getBaseOffsetY(), event.getBossEvent(), config);
        Component component = event.getBossEvent().getName().copy().withStyle(config.getTextColor());
        Profiler.get().pop();
        // 文字
        int k = Minecraft.getInstance().font.width(component);
        int l = w / 2 - k / 2;
        guiGraphics.text(Minecraft.getInstance().font, component, l, j, 0xFFFFFFFF, true);
        // 血条外层
        if (config.hasOverlay()) {
            Profiler.get().push("modBossBarOverlay");
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, config.getOverlayTexture(),
                    event.getX() + 1 + config.getOverlayOffsetX(),
                    y + config.getOverlayOffsetY() + config.getBaseOffsetY(),
                    0.0F, 0.0F,
                    config.getOverlayWidth(), config.getOverlayHeight(),
                    config.getOverlayWidth(), config.getOverlayHeight());
            Profiler.get().pop();
        }
        event.setIncrement(config.getVerticalIncrement());
    }

    private static void drawBar(GuiGraphicsExtractor guiGraphics, int x, int y, BossEvent event, BossBarConfig config) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, config.getBaseTexture(), x, y, 0.0F, 0.0F, 182, config.getBaseHeight(), 256, config.getBaseTextureHeight());
        int i = (int) (event.getProgress() * 183.0F);
        if (i > 0) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, config.getBaseTexture(), x, y, 0.0F, (float) config.getBaseHeight(), i, config.getBaseHeight(), 256, config.getBaseTextureHeight());
        }
    }
}