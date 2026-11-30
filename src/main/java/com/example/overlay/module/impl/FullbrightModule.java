package com.example.overlay.module.impl;

import com.example.overlay.mixin.SimpleOptionAccessor;
import com.example.overlay.module.Category;
import com.example.overlay.module.OverlayModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

/**
 * Setzt die Helligkeit über den normalen Maximalwert hinaus.
 * Der ursprüngliche Wert wird beim Ausschalten und beim Beenden wiederhergestellt.
 */
public final class FullbrightModule extends OverlayModule {
    private static final double TARGET_GAMMA = 16.0;

    private double previousGamma = 0.5;
    private boolean applied;

    public FullbrightModule() {
        super("Fullbright", "Maximum brightness, also in dark caves.", Category.VISUAL);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.options == null) {
            return;
        }
        SimpleOption<Double> gamma = mc.options.getGamma();
        if (gamma.getValue() != TARGET_GAMMA) {
            if (!applied) {
                previousGamma = gamma.getValue();
                applied = true;
            }
            setRaw(gamma, TARGET_GAMMA);
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null || !applied) {
            return;
        }
        // Falls vorher schon ein ungültiger Wert gespeichert war, auf den Slider-Bereich begrenzen.
        mc.options.getGamma().setValue(Math.min(previousGamma, 1.0));
        applied = false;
    }

    @SuppressWarnings("unchecked")
    private static void setRaw(SimpleOption<Double> option, double value) {
        ((SimpleOptionAccessor<Double>) (Object) option).overlay$setRawValue(value);
    }
}
