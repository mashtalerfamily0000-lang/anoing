package com.annoyingworld.client;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.EventRegistry;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.network.S2CHistory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Event history and statistics. Open with the H key or /annoying history. */
public class HistoryScreen extends Screen {
    private static final int ROW = 12;
    private static final int TOP = 40;

    private record Line(String text, int color) {
    }

    private final S2CHistory data;
    private boolean statsTab;
    private int scroll;

    public HistoryScreen(S2CHistory data) {
        super(Component.literal("Annoying World"));
        this.data = data;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        addRenderableWidget(Button.builder(Component.literal("History"), b -> {
            statsTab = false;
            scroll = 0;
        }).bounds(cx - 105, 10, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Statistics"), b -> {
            statsTab = true;
            scroll = 0;
        }).bounds(cx + 5, 10, 100, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(cx - 50, this.height - 28, 100, 20).build());
    }

    private List<Line> buildLines() {
        return statsTab ? statsLines() : historyLines();
    }

    private List<Line> historyLines() {
        List<Line> lines = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level == null ? 0L : mc.level.getGameTime();
        if (data.entries().isEmpty()) {
            lines.add(new Line("Nothing has happened yet. Give it time.", 0xAAAAAA));
        }
        for (S2CHistory.Entry e : data.entries()) {
            AnnoyingEvent ev = EventRegistry.get(e.id());
            String title = ev == null ? e.id() : ev.title;
            int color = ev == null ? 0xFFFFFF : ev.rarity.rgb;
            long secs = Math.max(0L, (now - e.gameTime()) / 20L);
            String ago = secs >= 60 ? (secs / 60) + "m " + String.format("%02d", secs % 60) + "s ago" : secs + "s ago";
            lines.add(new Line(title + "  -  " + e.player() + "  -  " + ago, color));
        }
        return lines;
    }

    private List<Line> statsLines() {
        List<Line> lines = new ArrayList<>();
        int total = 0;
        int[] byRarity = new int[Rarity.values().length];
        for (Map.Entry<String, Integer> en : data.counts().entrySet()) {
            total += en.getValue();
            AnnoyingEvent ev = EventRegistry.get(en.getKey());
            if (ev != null) {
                byRarity[ev.rarity.ordinal()] += en.getValue();
            }
        }
        int known = EventRegistry.all().size();
        lines.add(new Line("Events triggered in this world: " + total, 0xFFFFFF));
        lines.add(new Line("Different events seen: " + data.counts().size() + " / " + known, 0xFFFFFF));
        lines.add(new Line("", 0xFFFFFF));
        for (Rarity r : Rarity.values()) {
            lines.add(new Line(r.label + ": " + byRarity[r.ordinal()], r.rgb));
        }
        lines.add(new Line("", 0xFFFFFF));
        lines.add(new Line("Most frequent:", 0xFFFF55));
        for (Map.Entry<String, Integer> en : data.counts().entrySet()) {
            AnnoyingEvent ev = EventRegistry.get(en.getKey());
            lines.add(new Line(" " + en.getValue() + "x  " + (ev == null ? en.getKey() : ev.title),
                    ev == null ? 0xFFFFFF : ev.rarity.rgb));
        }
        return lines;
    }

    private int visibleRows() {
        return Math.max(1, (this.height - TOP - 36) / ROW);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int max = Math.max(0, buildLines().size() - visibleRows());
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(delta) * 3));
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        List<Line> lines = buildLines();
        int rows = visibleRows();
        scroll = Math.max(0, Math.min(Math.max(0, lines.size() - rows), scroll));
        int left = Math.max(10, this.width / 2 - 160);
        for (int i = 0; i < rows && i + scroll < lines.size(); i++) {
            Line l = lines.get(i + scroll);
            g.drawString(this.font, l.text, left, TOP + i * ROW, 0xFF000000 | l.color, true);
        }
        if (lines.size() > rows) {
            g.drawCenteredString(this.font, "scroll for more  (" + (scroll + 1) + "-" + Math.min(lines.size(), scroll + rows)
                    + " of " + lines.size() + ")", this.width / 2, this.height - 42, 0xFF888888);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
