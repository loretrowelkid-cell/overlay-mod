package com.example.overlay.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Erlaubt es, den Wert einer SimpleOption direkt zu setzen, ohne den Slider-Bereich
 * (0.0 bis 1.0 bei der Helligkeit) zu validieren.
 */
@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor<T> {
    @Accessor("value")
    void overlay$setRawValue(T value);
}
