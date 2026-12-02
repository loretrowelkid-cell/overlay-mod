package com.example.overlay.gui;

import com.example.overlay.config.ConfigManager;
import com.example.overlay.module.Category;
import com.example.overlay.module.ModuleManager;
import com.example.overlay.module.OverlayModule;
import com.example.overlay.setting.BoolSetting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Klick-GUI mit einem Panel pro Kategorie.
 * Linksklick auf ein Modul: an/aus. Rechtsklick: Einstellungen ein-/ausklappen.
 * Header: ziehen zum Verschieben, Rechtsklick zum Einklappen.
 */
public final class ClickGui extends Screen {
    private static final int WIDTH = 120;
    private static final int HEADER_H = 20;
    private static final int ROW_H = 16;

    private static final int COL_HEADER = 0xF0101015;
    private static final int COL_ROW = 0xD01C1D24;
    private static final int COL_ROW_HOVER = 0xD0272833;
    private static final int COL_ACCENT = 0xE03B82F6;
    private static final int COL_SUB = 0xD0151620;
    private static final int COL_SUB_HOVER = 0xD01F2030;
    private static final int COL_TEXT = 0xFFFFFFFF;
    private static final int COL_TEXT_DIM = 0xFF9CA3AF;
    private static final int COL_ON = 0xFF4ADE80;
    private static final int COL_OFF = 0xFFF87171;

    private final ModuleManager manager = ModuleManager.get();
    private final List<Panel> panels = new ArrayList<>();

    public ClickGui() {
        super(Text.literal("Overlay"));
        int x = 20;
        for (Category category : Category.values()) {
            panels.add(new Panel(category, x, 20));
            x += WIDTH + 12;
        }
    }

    @Override
    public boolean shouldPause() {
        return false; // Spiel läuft im Hintergrund weiter, Änderungen sind sofort sichtbar
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x70000000); // nur abdunkeln, kein Blur
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        OverlayModule hovered = null;
        for (Panel panel : panels) {
            context.fill(panel.x, panel.y, panel.x + WIDTH, panel.y + HEADER_H, COL_HEADER);
            context.fill(panel.x, panel.y + HEADER_H - 1, panel.x + WIDTH, panel.y + HEADER_H, COL_ACCENT);
            context.drawTextWithShadow(textRenderer, panel.category.label(), panel.x + 6, panel.y + 6, COL_TEXT);

            if (panel.collapsed) {
                continue;
            }
            for (Row row : rows(panel)) {
                boolean over = inside(mouseX, mouseY, panel.x, row.y, WIDTH, ROW_H);
                if (row.setting == null) {
                    int bg = row.module.isEnabled() ? COL_ACCENT : (over ? COL_ROW_HOVER : COL_ROW);
                    context.fill(panel.x, row.y, panel.x + WIDTH, row.y + ROW_H, bg);
                    context.drawTextWithShadow(textRenderer, row.module.getName(), panel.x + 6, row.y + 4, COL_TEXT);
                    if (!row.module.getSettings().isEmpty()) {
                        String mark = panel.expanded.contains(row.module) ? "-" : "+";
                        context.drawTextWithShadow(textRenderer, mark, panel.x + WIDTH - 12, row.y + 4, COL_TEXT_DIM);
                    }
                    if (over) {
                        hovered = row.module;
                    }
                } else {
                    context.fill(panel.x, row.y, panel.x + WIDTH, row.y + ROW_H, over ? COL_SUB_HOVER : COL_SUB);
                    context.drawTextWithShadow(textRenderer, row.setting.getName(), panel.x + 14, row.y + 4, COL_TEXT);
                    boolean on = row.setting.get();
                    String state = on ? "ON" : "OFF";
                    context.drawTextWithShadow(textRenderer, state,
                            panel.x + WIDTH - 6 - textRenderer.getWidth(state), row.y + 4, on ? COL_ON : COL_OFF);
                }
            }
        }

        context.drawCenteredTextWithShadow(textRenderer,
                "Left click: toggle  |  Right click: settings / collapse  |  Drag headers to move",
                width / 2, height - 14, COL_TEXT_DIM);

        if (hovered != null) {
            context.drawTooltip(textRenderer, Text.literal(hovered.getDescription()), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        for (Panel panel : panels) {
            if (inside(mouseX, mouseY, panel.x, panel.y, WIDTH, HEADER_H)) {
                if (button == 0) {
                    panel.dragging = true;
                    panel.dragOffsetX = mouseX - panel.x;
                    panel.dragOffsetY = mouseY - panel.y;
                } else if (button == 1) {
                    panel.collapsed = !panel.collapsed;
                }
                return true;
            }
            if (panel.collapsed) {
                continue;
            }
            for (Row row : rows(panel)) {
                if (!inside(mouseX, mouseY, panel.x, row.y, WIDTH, ROW_H)) {
                    continue;
                }
                if (row.setting != null) {
                    if (button == 0) {
                        row.setting.toggle();
                    }
                } else if (button == 0) {
                    row.module.toggle();
                } else if (button == 1 && !row.module.getSettings().isEmpty()) {
                    if (!panel.expanded.remove(row.module)) {
                        panel.expanded.add(row.module);
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        double mouseY = click.y();

        for (Panel panel : panels) {
            if (panel.dragging) {
                panel.x = (int) (mouseX - panel.dragOffsetX);
                panel.y = (int) (mouseY - panel.dragOffsetY);
                return true;
            }
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        panels.forEach(p -> p.dragging = false);
        return super.mouseReleased(click);
    }

    @Override
    public void removed() {
        ConfigManager.save(manager);
    }

    /** Berechnet die sichtbaren Zeilen eines Panels (Module und aufgeklappte Einstellungen). */
    private List<Row> rows(Panel panel) {
        List<Row> out = new ArrayList<>();
        int y = panel.y + HEADER_H;
        for (OverlayModule module : manager.byCategory(panel.category)) {
            out.add(new Row(module, null, y));
            y += ROW_H;
            if (panel.expanded.contains(module)) {
                for (BoolSetting setting : module.getSettings()) {
                    out.add(new Row(module, setting, y));
                    y += ROW_H;
                }
            }
        }
        return out;
    }

    private static boolean inside(double px, double py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    private record Row(OverlayModule module, BoolSetting setting, int y) {
    }

    private static final class Panel {
        final Category category;
        final Set<OverlayModule> expanded = new HashSet<>();
        int x;
        int y;
        boolean collapsed;
        boolean dragging;
        double dragOffsetX;
        double dragOffsetY;

        Panel(Category category, int x, int y) {
            this.category = category;
            this.x = x;
            this.y = y;
        }
    }
}
