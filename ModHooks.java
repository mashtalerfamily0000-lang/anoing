package com.annoyingworld.event;

import com.annoyingworld.AnnoyingWorld;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge event hooks that individual events depend on (fall damage, decoy safety). */
@Mod.EventBusSubscriber(modid = AnnoyingWorld.MODID)
public final class ModHooks {

    /** No fall damage while bouncing, otherwise the "Boing Boing" event would be lethal. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && EventManager.isActive(p, "bouncy")) {
            e.setDamageMultiplier(0.0F);
        }
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent e) {
        ItemStack s = e.getEntity().getItem();
        if (DecoyHelper.isDecoy(s)) {
            e.getEntity().setItem(DecoyHelper.original(s));
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (e.getEntity() instanceof ServerPlayer) {
            for (ItemEntity drop : e.getDrops()) {
                ItemStack s = drop.getItem();
                if (DecoyHelper.isDecoy(s)) {
                    drop.setItem(DecoyHelper.original(s));
                }
            }
        }
    }

    /** Safety net: once a second, any decoy left in an inventory without a running decoy event turns back. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p && p.tickCount % 20 == 0
                && !EventManager.isActive(p, "decoy_items")) {
            DecoyHelper.restore(p);
        }
    }

    private ModHooks() {
    }
}
