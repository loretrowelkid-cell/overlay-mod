package com.example.overlay.module.impl;

import com.example.overlay.module.Category;
import com.example.overlay.module.OverlayModule;
import com.example.overlay.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.Locale;

/** Zeigt Position, Blickrichtung und optional das Biom oben links an. */
public final class CoordinatesModule extends OverlayModule {
    private static final int TEXT = 0xFFFFFFFF;

    private final BoolSetting showDirection = addSetting(new BoolSetting("Direction", true));
    private final BoolSetting showBiome = addSetting(new BoolSetting("Biome", false));

    public CoordinatesModule() {
        super("Coordinates", "Shows your position on the HUD.", Category.GENERAL);
    }

    @Override
    public void onHudRender(DrawContext context, MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }

        int y = 6;
        context.drawTextWithShadow(mc.textRenderer,
                String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ()),
                6, y, TEXT);
        y += 11;

        if (showDirection.get()) {
            String facing = player.getHorizontalFacing().asString();
            String label = Character.toUpperCase(facing.charAt(0)) + facing.substring(1);
            context.drawTextWithShadow(mc.textRenderer, "Facing: " + label, 6, y, TEXT);
            y += 11;
        }

        if (showBiome.get()) {
            String biome = mc.world.getBiome(player.getBlockPos())
                    .getKey()
                    .map(key -> key.getValue().getPath())
                    .orElse("unknown");
            context.drawTextWithShadow(mc.textRenderer, "Biome: " + biome, 6, y, TEXT);
        }
    }
}
