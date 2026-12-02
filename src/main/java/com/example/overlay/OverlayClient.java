package com.example.overlay;

import com.example.overlay.config.ConfigManager;
import com.example.overlay.gui.ClickGui;
import com.example.overlay.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class OverlayClient implements ClientModInitializer {
    public static final String MOD_ID = "overlay";
    public static final KeyBinding.Category OVERLAY_CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

    @Override
    public void onInitializeClient() {
        ModuleManager modules = ModuleManager.get();
        ConfigManager.load(modules);

        KeyBinding openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.overlay.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                OVERLAY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGui());
                }
            }
            modules.tick(client);
        });

        // HudRenderCallback ist in neueren Fabric-API-Versionen als deprecated markiert,
        // funktioniert aber weiterhin. Alternative: HudLayerRegistrationCallback.
        HudRenderCallback.EVENT.register((context, tickCounter) ->
                modules.renderHud(context, MinecraftClient.getInstance()));

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigManager.save(modules);
            modules.shutdown();
        });
    }
}
