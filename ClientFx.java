package com.annoyingworld.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Client-side effects started by the server (S2CFx). Each effect is a name with a countdown.
 * Names: swap_controls, reverse_controls, screen_shake, no_sprint, slippery, random_camera, upside_down, fog,
 * dark_sky, water_tint, silence, mute_ambient, big_message, shadow_cross, glitch, fake_loading, fake_coords,
 * hide_ui, hide_item_names, held_big, held_tiny, show_own_name, toast_achievement, toast_rare.
 */
public final class ClientFx {

    public static final class Entry {
        public final String name;
        public final int total;
        public int left;
        public final int param;
        public final String text;

        Entry(String name, int total, int param, String text) {
            this.name = name;
            this.total = total;
            this.left = total;
            this.param = param;
            this.text = text;
        }

        public int elapsed() {
            return total - left;
        }

        /** 0..1, ramps up and down over half a second at both ends. */
        public float fade() {
            return Math.min(1.0F, Math.min(left, elapsed() + 1) / 10.0F);
        }
    }

    private static final Map<String, Entry> ACTIVE = new HashMap<>();
    private static CameraType savedCamera;
    private static final Map<String, Item> TOAST_ICONS = Map.of(
            "Netherite Ingot", Items.NETHERITE_INGOT, "Enchanted Golden Apple", Items.ENCHANTED_GOLDEN_APPLE,
            "Elytra", Items.ELYTRA, "Totem of Undying", Items.TOTEM_OF_UNDYING, "Nether Star", Items.NETHER_STAR,
            "Dragon Egg", Items.DRAGON_EGG, "Heart of the Sea", Items.HEART_OF_THE_SEA, "Trident", Items.TRIDENT);

    public static void start(String name, int ticks, int param, String text) {
        if (ticks <= 0) {
            stop(name);
            return;
        }
        if (name.equals("toast_achievement")) {
            Minecraft.getInstance().getToasts().addToast(new FakeToast(Component.literal("Advancement Made!"),
                    Component.literal(text), new ItemStack(Items.GRASS_BLOCK), 0xFFFFFF00));
            return;
        }
        if (name.equals("toast_rare")) {
            Item icon = TOAST_ICONS.getOrDefault(text, Items.DIAMOND);
            Minecraft.getInstance().getToasts().addToast(new FakeToast(Component.literal("Rare item found!"),
                    Component.literal(text), new ItemStack(icon), 0xFFFF55FF));
            return;
        }
        boolean fresh = !ACTIVE.containsKey(name);
        ACTIVE.put(name, new Entry(name, ticks, param, text));
        if (fresh) {
            onStart(name);
        }
    }

    public static void stop(String name) {
        if (ACTIVE.remove(name) != null) {
            onStop(name);
        }
    }

    public static void clear() {
        for (String name : new java.util.ArrayList<>(ACTIVE.keySet())) {
            stop(name);
        }
    }

    public static void tick() {
        Iterator<Entry> it = ACTIVE.values().iterator();
        java.util.List<String> expired = new java.util.ArrayList<>();
        while (it.hasNext()) {
            Entry e = it.next();
            if (e.name.equals("random_camera") && e.elapsed() % 60 == 1) {
                CameraType[] all = CameraType.values();
                Minecraft.getInstance().options.setCameraType(all[(int) (Math.random() * all.length)]);
            }
            if (--e.left <= 0) {
                expired.add(e.name);
            }
        }
        expired.forEach(ClientFx::stop);
    }

    public static boolean has(String name) {
        return ACTIVE.containsKey(name);
    }

    public static Entry get(String name) {
        return ACTIVE.get(name);
    }

    /** Colour used for the water tint event, fixed per activation so chunk meshes stay consistent. */
    public static int waterColor() {
        Entry e = ACTIVE.get("water_tint");
        float hue = e == null ? 0.0F : (e.param & 0xFFFF) / 65535.0F;
        return Color.HSBtoRGB(hue, 0.85F, 1.0F) & 0xFFFFFF;
    }

    private static void onStart(String name) {
        Minecraft mc = Minecraft.getInstance();
        switch (name) {
            case "water_tint" -> refreshChunks(mc);
            case "random_camera" -> saveCamera(mc);
            case "show_own_name" -> {
                saveCamera(mc);
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            default -> {
            }
        }
    }

    private static void onStop(String name) {
        Minecraft mc = Minecraft.getInstance();
        switch (name) {
            case "water_tint" -> refreshChunks(mc);
            case "random_camera", "show_own_name" -> {
                if (!ACTIVE.containsKey("random_camera") && !ACTIVE.containsKey("show_own_name") && savedCamera != null) {
                    mc.options.setCameraType(savedCamera);
                    savedCamera = null;
                }
            }
            default -> {
            }
        }
    }

    private static void saveCamera(Minecraft mc) {
        if (savedCamera == null) {
            savedCamera = mc.options.getCameraType();
        }
    }

    private static void refreshChunks(Minecraft mc) {
        if (mc.levelRenderer != null && mc.level != null) {
            mc.levelRenderer.allChanged();
        }
    }

    private ClientFx() {
    }
}
