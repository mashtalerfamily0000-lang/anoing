package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.DecoyHelper;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModItems;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.PlayerUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Events 61-70: your stuff, but wrong. */
public final class InventoryEvents {
    private static final List<String> ROCK_NAMES = List.of("Rock of Mild Regret", "Pebble of Destiny", "Bob",
            "Participation Trophy", "The Thing", "Emotional Support Rock", "Definitely Not a Rock", "Dwayne");

    private static final List<String> RARE_ITEMS = List.of("Netherite Ingot", "Enchanted Golden Apple", "Elytra",
            "Totem of Undying", "Nether Star", "Dragon Egg", "Heart of the Sea", "Trident");

    private static final List<MobEffect> HARMLESS = List.of(MobEffects.NIGHT_VISION, MobEffects.SLOW_FALLING,
            MobEffects.WATER_BREATHING, MobEffects.GLOWING, MobEffects.JUMP, MobEffects.FIRE_RESISTANCE,
            MobEffects.DOLPHINS_GRACE, MobEffects.SATURATION);

    private static AnnoyingEvent.Builder ev(String id, String title, Rarity r) {
        return AnnoyingEvent.of(id, title, r, Category.INVENTORY);
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        // 61
        out.accept(ev("hotbar_shuffle", "Hotbar Shuffle", Rarity.COMMON).sound(ModSounds.WHOOSH::get)
                .start(c -> {
                    Inventory inv = c.player.getInventory();
                    List<ItemStack> hotbar = new ArrayList<>();
                    for (int i = 0; i < 9; i++) {
                        hotbar.add(inv.items.get(i));
                    }
                    Collections.shuffle(hotbar, new java.util.Random(c.random.nextLong()));
                    for (int i = 0; i < 9; i++) {
                        inv.items.set(i, hotbar.get(i));
                    }
                    c.player.inventoryMenu.broadcastChanges();
                }).build());
        // 62
        out.accept(ev("hide_item_names", "Nameless Items", Rarity.COMMON).seconds(40).sound(ModSounds.STATIC::get)
                .fx("hide_item_names").build());
        // 63
        out.accept(ev("useless_item", "Free Gift", Rarity.COMMON).sound(ModSounds.CHIME::get)
                .start(c -> {
                    ItemStack rock = new ItemStack(ModItems.USELESS_ROCK.get());
                    rock.setHoverName(Component.literal(ROCK_NAMES.get(c.random.nextInt(ROCK_NAMES.size()))));
                    PlayerUtil.giveOrDrop(c.player, rock);
                }).build());
        // 64
        out.accept(ev("decoy_items", "Identity Crisis", Rarity.RARE).seconds(40).sound(ModSounds.STATIC::get)
                .start(c -> {
                    DecoyHelper.apply(c.player, 3 + c.random.nextInt(2), c.random);
                    c.onCleanup(() -> DecoyHelper.restore(c.player));
                }).build());
        // 65
        out.accept(ev("fake_diamond", "Shiny!", Rarity.COMMON).sound(ModSounds.CHIME::get)
                .start(c -> PlayerUtil.giveOrDrop(c.player, new ItemStack(ModItems.FAKE_DIAMOND.get()))).build());
        // 66
        out.accept(ev("huge_item", "Big Hands", Rarity.COMMON).seconds(30).sound(ModSounds.BOING::get)
                .fx("held_big").build());
        // 67
        out.accept(ev("tiny_item", "Tiny Hands", Rarity.COMMON).seconds(30).sound(ModSounds.BOING::get)
                .fx("held_tiny").build());
        // 68
        out.accept(ev("pickup_sounds", "Phantom Pickups", Rarity.COMMON).seconds(30)
                .tick((c, t) -> {
                    if (t % 12 == 0 && c.random.nextInt(3) != 0) {
                        FxUtil.soundSelf(c.player, SoundEvents.ITEM_PICKUP, 0.6F, 0.8F + c.random.nextFloat() * 0.8F);
                    }
                }).build());
        // 69
        out.accept(ev("fake_rare_item", "Rare Item Found!", Rarity.UNCOMMON).sound(ModSounds.CHIME::get)
                .start(c -> c.fx("toast_rare", 120, 0, RARE_ITEMS.get(c.random.nextInt(RARE_ITEMS.size())))).build());
        // 70
        out.accept(ev("random_potion", "Mystery Potion", Rarity.COMMON).seconds(30).sound(ModSounds.CHIME::get)
                .start(c -> c.effect(HARMLESS.get(c.random.nextInt(HARMLESS.size())), 30, 0)).build());
    }

    private InventoryEvents() {
    }
}
