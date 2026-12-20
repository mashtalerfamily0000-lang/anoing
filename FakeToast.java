package com.annoyingworld.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** A toast that looks like an advancement toast. Used for fake achievements and fake rare item pickups. */
public class FakeToast implements Toast {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/toasts.png");

    private final Component header;
    private final Component title;
    private final ItemStack icon;
    private final int headerColor;

    public FakeToast(Component header, Component title, ItemStack icon, int headerColor) {
        this.header = header;
        this.title = title;
        this.icon = icon;
        this.headerColor = headerColor;
    }

    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent toasts, long timeSinceLastVisible) {
        graphics.blit(TEXTURE, 0, 0, 0, 0, this.width(), this.height());
        graphics.drawString(toasts.getMinecraft().font, header, 30, 7, headerColor, false);
        graphics.drawString(toasts.getMinecraft().font, title, 30, 18, 0xFFFFFFFF, false);
        graphics.renderFakeItem(icon, 8, 8);
        return timeSinceLastVisible >= 5000L ? Visibility.HIDE : Visibility.SHOW;
    }
}
