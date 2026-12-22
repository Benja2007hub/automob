package com.ben.automob;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** See-through settings panel. The game stays visible and keeps running behind it. */
public class AutoMobScreen extends Screen {
    private static final int WIDTH = 304;
    private static final int COLUMNS = 3;
    private static final int GAP = 4;
    private static final int ROW = 16;
    private static final int PAD = 8;

    private static final int PANEL = 0x70101418;
    private static final int LINE = 0x30FFFFFF;
    private static final int CELL = 0x18FFFFFF;
    private static final int CELL_ON = 0x4034D399;
    private static final int HOVER = 0x20FFFFFF;
    private static final int ACCENT = 0xFF34D399;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_OFF = 0xFFB4BCC4;

    private record Cell(int x, int y, int w, int h, String label, BooleanSupplier on, Runnable click) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final AutoMobClient mod;
    private final List<Cell> cells = new ArrayList<>();
    private int left;
    private int top;
    private int panelHeight;

    public AutoMobScreen(AutoMobClient mod) {
        super(Component.literal("Auto Mob"));
        this.mod = mod;
    }

    @Override
    protected void init() {
        AutoMobConfig config = mod.config();
        MobTarget[] mobs = MobTarget.values();
        int rows = (mobs.length + COLUMNS - 1) / COLUMNS;
        int gridHeight = rows * (ROW + GAP) - GAP;
        panelHeight = PAD + ROW + PAD + gridHeight + PAD + ROW + PAD;
        left = (width - WIDTH) / 2;
        top = Math.max(0, (height - panelHeight) / 2);
        cells.clear();

        int right = left + WIDTH - PAD;
        cells.add(new Cell(right - 60, top + PAD, 60, ROW, "Enabled", mod::isEnabled,
                () -> mod.setEnabled(!mod.isEnabled())));
        cells.add(new Cell(right - 60 - GAP - 60, top + PAD, 60, ROW, "Auto Eat", () -> config.autoEat,
                () -> config.autoEat = !config.autoEat));

        int cellWidth = (WIDTH - 2 * PAD - (COLUMNS - 1) * GAP) / COLUMNS;
        int gridTop = top + PAD + ROW + PAD;
        for (int i = 0; i < mobs.length; i++) {
            MobTarget mob = mobs[i];
            cells.add(new Cell(left + PAD + (i % COLUMNS) * (cellWidth + GAP),
                    gridTop + (i / COLUMNS) * (ROW + GAP), cellWidth, ROW, mob.label,
                    () -> config.targets(mob), () -> config.setTarget(mob, !config.targets(mob))));
        }

        int footer = gridTop + gridHeight + PAD;
        String[] labels = {"All", "None", "Defaults"};
        for (int i = 0; i < labels.length; i++) {
            int choice = i;
            cells.add(new Cell(left + PAD + i * (cellWidth + GAP), footer, cellWidth, ROW, labels[i], () -> false,
                    () -> {
                        for (MobTarget mob : mobs) {
                            config.setTarget(mob, choice == 0 || choice == 2 && mob.onByDefault);
                        }
                    }));
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        // No blur or dimming: only the panel itself is drawn.
        g.fill(left, top, left + WIDTH, top + panelHeight, PANEL);
        g.outline(left, top, WIDTH, panelHeight, LINE);
        minecraft.gui.hud.extractDeferredSubtitles();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        g.text(font, title, left + PAD, top + PAD + 4, TEXT, true);
        for (Cell c : cells) {
            boolean on = c.on.getAsBoolean();
            g.fill(c.x, c.y, c.x + c.w, c.y + c.h, on ? CELL_ON : CELL);
            if (on) g.fill(c.x, c.y, c.x + 2, c.y + c.h, ACCENT);
            if (c.contains(g.mouseX(), g.mouseY())) g.fill(c.x, c.y, c.x + c.w, c.y + c.h, HOVER);
            g.text(font, c.label, c.x + 6, c.y + 4, on ? TEXT : TEXT_OFF, true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Cell c : cells) {
                if (c.contains(event.x(), event.y())) {
                    c.click.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void removed() {
        mod.config().save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
