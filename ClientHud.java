package com.annoyingworld.client;

import com.annoyingworld.config.AWClientConfig;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.network.S2CAnnounce;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Everything the mod draws on the HUD: announcement banner, active event list and the fullscreen fake effects. */
public final class ClientHud {
    private static final int BANNER_TICKS = 90;

    private static final class Active {
        final String id;
        final String title;
        final Rarity rarity;
        int left;

        Active(String id, String title, Rarity rarity, int left) {
            this.id = id;
            this.title = title;
            this.rarity = rarity;
            this.left = left;
        }
    }

    private static final List<Active> ACTIVE = new ArrayList<>();
    private static String bannerTitle;
    private static Rarity bannerRarity = Rarity.COMMON;
    private static int bannerLeft;
    private static int bannerSeconds;
    private static int frame;

    public static void announce(S2CAnnounce m) {
        bannerTitle = m.title();
        bannerRarity = Rarity.byOrdinal(m.rarity());
        bannerLeft = BANNER_TICKS;
        bannerSeconds = m.ticks() / 20;
        ACTIVE.removeIf(a -> a.id.equals(m.id()));
        if (m.ticks() > 0) {
            ACTIVE.add(new Active(m.id(), m.title(), bannerRarity, m.ticks()));
        }
    }

    public static void tick() {
        frame++;
        if (bannerLeft > 0) {
            bannerLeft--;
        }
        for (Iterator<Active> it = ACTIVE.iterator(); it.hasNext(); ) {
            if (--it.next().left <= 0) {
                it.remove();
            }
        }
    }

    public static void clear() {
        ACTIVE.clear();
        bannerLeft = 0;
    }

    private static int argb(int alpha, int rgb) {
        return (Math.max(5, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    /** Drawn below the vanilla HUD (so it dims the world but not the hotbar). */
    public static void renderBelow(GuiGraphics g, int w, int h) {
        ClientFx.Entry dark = ClientFx.get("dark_sky");
        if (dark != null) {
            g.fill(0, 0, w, h, argb((int) (150 * dark.fade()), 0x000000));
        }
    }

    /** Drawn above everything. */
    public static void renderAbove(GuiGraphics g, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        boolean reduced = AWClientConfig.REDUCED_EFFECTS.get();

        renderEffects(g, font, w, h, reduced);
        renderBanner(g, font, w);
        if (AWClientConfig.SHOW_HUD.get() && !mc.options.hideGui) {
            int y = 6;
            for (Active a : ACTIVE) {
                String line = a.title + "  " + (a.left / 20 + 1) + "s";
                g.drawString(font, line, w - 6 - font.width(line), y, 0xFF000000 | a.rarity.rgb, true);
                y += 11;
            }
        }
    }

    private static void renderBanner(GuiGraphics g, Font font, int w) {
        if (bannerLeft <= 0 || bannerTitle == null) {
            return;
        }
        int age = BANNER_TICKS - bannerLeft;
        float a = Math.min(1.0F, Math.min(age / 8.0F, bannerLeft / 20.0F));
        int alpha = (int) (255 * a);
        int bar = (int) (Math.min(1.0F, age / 12.0F) * 120);
        g.pose().pushPose();
        g.pose().translate(w / 2.0F, 28.0F, 0.0F);
        g.pose().scale(2.4F, 2.4F, 1.0F);
        g.drawCenteredString(font, bannerTitle, 0, 0, argb(alpha, bannerRarity.rgb));
        g.pose().popPose();
        g.fill(w / 2 - bar, 52, w / 2 + bar, 53, argb(alpha, bannerRarity.rgb));
        String sub = bannerRarity.label.toUpperCase() + (bannerSeconds > 0 ? "  -  " + bannerSeconds + "s" : "  -  instant");
        g.drawCenteredString(font, sub, w / 2, 57, argb(alpha, 0xCCCCCC));
    }

    private static void renderEffects(GuiGraphics g, Font font, int w, int h, boolean reduced) {
        ClientFx.Entry e = ClientFx.get("big_message");
        if (e != null) {
            Random r = new Random(frame * 31L);
            float jitter = reduced ? 0.0F : 2.0F;
            g.pose().pushPose();
            g.pose().translate(w / 2.0F + (r.nextFloat() - 0.5F) * jitter, h / 2.0F + (r.nextFloat() - 0.5F) * jitter, 0.0F);
            float scale = Math.min(5.0F, (w * 0.9F) / Math.max(1, font.width(e.text)));
            g.pose().scale(scale, scale, 1.0F);
            g.drawCenteredString(font, e.text, 0, -4, argb((int) (255 * e.fade()), 0xCC0000));
            g.pose().popPose();
        }

        e = ClientFx.get("shadow_cross");
        if (e != null && !reduced) {
            float p = e.elapsed() / (float) e.total;
            int x = (int) (-120 + p * (w + 240));
            int base = h - 10;
            int c = 0xE0000000;
            g.fill(x + 20, base - 190, x + 60, base - 150, c);
            g.fill(x + 10, base - 150, x + 70, base - 70, c);
            g.fill(x + 10, base - 70, x + 34, base, c);
            g.fill(x + 46, base - 70, x + 70, base, c);
            g.fill(x + 26, base - 175, x + 32, base - 170, 0xFFFFFFFF);
            g.fill(x + 48, base - 175, x + 54, base - 170, 0xFFFFFFFF);
        }

        e = ClientFx.get("glitch");
        if (e != null && !reduced) {
            Random r = new Random(frame * 7919L);
            for (int i = 0; i < 9; i++) {
                int y = r.nextInt(h);
                int bh = 2 + r.nextInt(18);
                int shift = r.nextInt(40) - 20;
                int[] colors = {0xFF0000, 0x00FFFF, 0x00FF00, 0xFF00FF, 0xFFFFFF};
                g.fill(Math.max(0, shift), y, Math.min(w, w + shift), y + bh, argb(60 + r.nextInt(60), colors[r.nextInt(colors.length)]));
            }
            if (r.nextInt(6) == 0) {
                g.fill(0, 0, w, h, argb(40, 0x000000));
            }
        } else if (e != null) {
            g.fill(0, 0, w, h, argb(25, 0x8800FF));
        }

        e = ClientFx.get("fake_loading");
        if (e != null) {
            float p = Math.min(0.99F, e.elapsed() / (float) e.total * 1.2F);
            g.fill(0, 0, w, h, 0xFF1A1A1A);
            g.drawCenteredString(font, "Loading terrain...", w / 2, h / 2 - 24, 0xFFFFFFFF);
            g.fill(w / 2 - 100, h / 2 - 6, w / 2 + 100, h / 2 + 6, 0xFF555555);
            g.fill(w / 2 - 99, h / 2 - 5, w / 2 - 99 + (int) (198 * p), h / 2 + 5, 0xFF55FF55);
            g.drawCenteredString(font, (int) (p * 100) + "%", w / 2, h / 2 + 12, 0xFFAAAAAA);
        }

        e = ClientFx.get("fake_coords");
        if (e != null) {
            Random r = new Random(e.param + (frame / 8) * 977L);
            String xyz = String.format("XYZ: %d / %d / %d", r.nextInt(200000) - 100000, r.nextInt(400) - 100, r.nextInt(200000) - 100000);
            String chunk = String.format("Chunk: %d %d %d  Biome: minecraft:the_void", r.nextInt(9999), r.nextInt(30), r.nextInt(9999));
            g.drawString(font, xyz, 6, 6, 0xFFFFFFFF, true);
            g.drawString(font, chunk, 6, 17, 0xFFFFFFFF, true);
        }
    }

    private ClientHud() {
    }
}
