package com.example.overlay.module.impl;

import com.example.overlay.module.Category;
import com.example.overlay.module.OverlayModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Kleiner FPS-Zähler oben rechts. */
public final class FpsModule extends OverlayModule {
    public FpsModule() {
        super("FPS", "Shows the current frame rate in the top right corner.", Category.GENERAL);
    }

    @Override
    public void onHudRender(DrawContext context, MinecraftClient mc) {
        String text = mc.getCurrentFps() + " FPS";
        int x = context.getScaledWindowWidth() - mc.textRenderer.getWidth(text) - 6;
        context.drawTextWithShadow(mc.textRenderer, text, x, 6, 0xFFFFFFFF);
    }
}
