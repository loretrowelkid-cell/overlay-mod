package com.example.overlay.module;

import com.example.overlay.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Basisklasse für alle Module. Ein Modul hat Name, Beschreibung, Kategorie,
 * einen An/Aus-Zustand und optional Einstellungen.
 */
public abstract class OverlayModule {
    private final String name;
    private final String description;
    private final Category category;
    private final List<BoolSetting> settings = new ArrayList<>();
    private boolean enabled;

    protected OverlayModule(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <T extends BoolSetting> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public List<BoolSetting> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    /** Wird beim Laden der Config benutzt: setzt den Zustand, ohne onEnable() auszulösen. */
    public void setEnabledQuietly(boolean enabled) {
        this.enabled = enabled;
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Wird jeden Client-Tick aufgerufen, solange das Modul aktiv ist. */
    public void onTick(MinecraftClient mc) {
    }

    /** Wird jeden Frame aufgerufen, solange das Modul aktiv ist und ein Spieler existiert. */
    public void onHudRender(DrawContext context, MinecraftClient mc) {
    }

    /** Aufräumen beim Beenden des Spiels (ändert den gespeicherten Zustand nicht). */
    public void onShutdown() {
        if (enabled) {
            onDisable();
        }
    }
}
