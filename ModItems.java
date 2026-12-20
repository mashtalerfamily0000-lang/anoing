package com.annoyingworld.registry;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.item.FakeDiamondItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AnnoyingWorld.MODID);

    public static final RegistryObject<Item> FAKE_DIAMOND =
            ITEMS.register("fake_diamond", () -> new FakeDiamondItem(new Item.Properties()));
    public static final RegistryObject<Item> USELESS_ROCK =
            ITEMS.register("useless_rock", () -> new Item(new Item.Properties()));

    private ModItems() {
    }
}
