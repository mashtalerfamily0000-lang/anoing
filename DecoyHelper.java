package com.annoyingworld.event;

import com.annoyingworld.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * "Visual decoys": a stack is swapped for a useless rock wearing the original's name. The real stack is stored
 * inside the decoy's NBT, so it can never be lost: it is restored when the event ends, on login, when the decoy is
 * dropped, when the player dies, and by a once-per-second sweep of the inventory.
 */
public final class DecoyHelper {
    private static final String TAG = "AnnoyingWorldDecoy";

    public static boolean isDecoy(ItemStack s) {
        return !s.isEmpty() && s.hasTag() && s.getTag().contains(TAG, Tag.TAG_COMPOUND);
    }

    public static ItemStack original(ItemStack decoy) {
        return ItemStack.of(decoy.getTag().getCompound(TAG));
    }

    /** Replaces up to count random non-empty main-inventory stacks with decoys. Returns how many were swapped. */
    public static int apply(Player p, int count, RandomSource random) {
        Inventory inv = p.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack s = inv.items.get(i);
            if (!s.isEmpty() && !isDecoy(s)) {
                slots.add(i);
            }
        }
        Collections.shuffle(slots, new java.util.Random(random.nextLong()));
        int done = 0;
        for (int slot : slots) {
            if (done >= count) {
                break;
            }
            ItemStack orig = inv.items.get(slot);
            ItemStack decoy = new ItemStack(ModItems.USELESS_ROCK.get());
            decoy.getOrCreateTag().put(TAG, orig.save(new CompoundTag()));
            decoy.setHoverName(orig.getHoverName());
            decoy.setCount(Math.min(orig.getCount(), decoy.getMaxStackSize()));
            inv.items.set(slot, decoy);
            done++;
        }
        return done;
    }

    /** Puts every decoy in the player's inventory back to the real stack. Returns how many were restored. */
    public static int restore(Player p) {
        Inventory inv = p.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (isDecoy(s)) {
                inv.setItem(i, original(s));
                n++;
            }
        }
        return n;
    }

    private DecoyHelper() {
    }
}
