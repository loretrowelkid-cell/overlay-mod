package com.example.overlay.module;

import com.example.overlay.module.impl.CoordinatesModule;
import com.example.overlay.module.impl.FpsModule;
import com.example.overlay.module.impl.FullbrightModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();

    private final List<OverlayModule> modules = new ArrayList<>();

    private ModuleManager() {
        register(new CoordinatesModule());
        register(new FpsModule());
        register(new FullbrightModule());
    }

    public static ModuleManager get() {
        return INSTANCE;
    }

    private void register(OverlayModule module) {
        modules.add(module);
    }

    public List<OverlayModule> all() {
        return Collections.unmodifiableList(modules);
    }

    public List<OverlayModule> byCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).toList();
    }

    public void tick(MinecraftClient mc) {
        for (OverlayModule module : modules) {
            if (module.isEnabled()) {
                module.onTick(mc);
            }
        }
    }

    public void renderHud(DrawContext context, MinecraftClient mc) {
        if (mc.player == null) {
            return;
        }
        for (OverlayModule module : modules) {
            if (module.isEnabled()) {
                module.onHudRender(context, mc);
            }
        }
    }

    public void shutdown() {
        modules.forEach(OverlayModule::onShutdown);
    }
}
