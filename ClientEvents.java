package com.annoyingworld.client;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.config.AWClientConfig;
import com.annoyingworld.network.C2SRequestHistory;
import com.annoyingworld.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Random;

/** Client-side reactions: input tweaks, camera, fog, sound filtering, HUD hiding. All driven by {@link ClientFx}. */
@Mod.EventBusSubscriber(modid = AnnoyingWorld.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private static final float SPRINT_BOOST = 1.3F;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        while (ClientModEvents.HISTORY_KEY.consumeClick()) {
            if (mc.player != null) {
                NetworkHandler.CHANNEL.sendToServer(new C2SRequestHistory());
            }
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (!mc.isPaused()) {
            ClientFx.tick();
            ClientHud.tick();
        }
        LocalPlayer p = mc.player;
        if (ClientFx.has("slippery") && p.onGround() && !p.isInWater() && !p.getAbilities().flying) {
            Vec3 v = p.getDeltaMovement();
            double nx = v.x * 1.55D;
            double nz = v.z * 1.55D;
            double len = Math.sqrt(nx * nx + nz * nz);
            if (len > 0.45D) {
                nx *= 0.45D / len;
                nz *= 0.45D / len;
            }
            p.setDeltaMovement(nx, v.y, nz);
        }
        if (ClientFx.has("no_sprint")) {
            p.setSprinting(false);
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent e) {
        Input in = e.getInput();
        ClientFx.Entry swap = ClientFx.get("swap_controls");
        if (swap != null) {
            // The mapping changes every 8 seconds so it is never quite learnable.
            switch (Math.floorMod(swap.param + swap.elapsed() / 160, 3)) {
                case 0 -> in.forwardImpulse = -in.forwardImpulse;
                case 1 -> in.leftImpulse = -in.leftImpulse;
                default -> {
                    float f = in.forwardImpulse;
                    in.forwardImpulse = in.leftImpulse;
                    in.leftImpulse = f;
                }
            }
        }
        if (ClientFx.has("reverse_controls")) {
            in.forwardImpulse = -in.forwardImpulse;
            in.leftImpulse = -in.leftImpulse;
        }
        if (ClientFx.has("no_sprint")) {
            boolean wasSprinting = e.getEntity().isSprinting();
            Minecraft.getInstance().options.keySprint.setDown(false);
            e.getEntity().setSprinting(false);
            if (wasSprinting) {
                in.forwardImpulse /= SPRINT_BOOST;
                in.leftImpulse /= SPRINT_BOOST;
            }
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles e) {
        boolean reduced = AWClientConfig.REDUCED_EFFECTS.get();
        double strength = AWClientConfig.SHAKE_STRENGTH.get();
        if (ClientFx.has("screen_shake") || ClientFx.has("glitch")) {
            double amp = (ClientFx.has("screen_shake") ? 2.2D : 0.8D) * strength;
            Random r = new Random();
            e.setYaw((float) (e.getYaw() + (r.nextDouble() - 0.5D) * amp));
            e.setPitch((float) (e.getPitch() + (r.nextDouble() - 0.5D) * amp));
            e.setRoll((float) (e.getRoll() + (r.nextDouble() - 0.5D) * amp * 0.6D));
        }
        ClientFx.Entry up = ClientFx.get("upside_down");
        if (up != null && !reduced) {
            e.setRoll(e.getRoll() + 180.0F * up.fade());
        }
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog e) {
        ClientFx.Entry fog = ClientFx.get("fog");
        if (fog != null) {
            float far = "dark".equals(fog.text) ? 9.0F : 14.0F;
            e.setNearPlaneDistance(0.0F);
            e.setFarPlaneDistance(far + (1.0F - fog.fade()) * 80.0F);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor e) {
        ClientFx.Entry fog = ClientFx.get("fog");
        if (fog != null) {
            float c = "dark".equals(fog.text) ? 0.04F : 0.62F;
            e.setRed(c);
            e.setGreen(c);
            e.setBlue(c);
        }
        ClientFx.Entry dark = ClientFx.get("dark_sky");
        if (dark != null) {
            float k = 1.0F - 0.9F * dark.fade();
            e.setRed(e.getRed() * k);
            e.setGreen(e.getGreen() * k);
            e.setBlue(e.getBlue() * k);
        }
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent e) {
        if (e.getSound() == null) {
            return;
        }
        if (ClientFx.has("silence")) {
            e.setSound(null);
        } else if (ClientFx.has("mute_ambient")) {
            SoundSource s = e.getSound().getSource();
            if (s == SoundSource.AMBIENT || s == SoundSource.WEATHER || s == SoundSource.NEUTRAL || s == SoundSource.HOSTILE) {
                e.setSound(null);
            }
        }
    }

    // Compared by id: VanillaGuiOverlay#type() is only filled in once overlays are registered.
    private static final List<ResourceLocation> HIDEABLE = List.of(VanillaGuiOverlay.HOTBAR.id(),
            VanillaGuiOverlay.PLAYER_HEALTH.id(), VanillaGuiOverlay.FOOD_LEVEL.id(),
            VanillaGuiOverlay.ARMOR_LEVEL.id(), VanillaGuiOverlay.EXPERIENCE_BAR.id(), VanillaGuiOverlay.CROSSHAIR.id());

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre e) {
        ResourceLocation id = e.getOverlay().id();
        ClientFx.Entry names = ClientFx.get("hide_item_names");
        if (names != null && VanillaGuiOverlay.ITEM_NAME.id().equals(id)) {
            e.setCanceled(true);
            return;
        }
        ClientFx.Entry hide = ClientFx.get("hide_ui");
        if (hide != null) {
            int guaranteed = Math.floorMod(hide.param, HIDEABLE.size());
            for (int i = 0; i < HIDEABLE.size(); i++) {
                if (HIDEABLE.get(i).equals(id) && (i == guaranteed || new Random(hide.param * 31L + i).nextBoolean())) {
                    e.setCanceled(true);
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent e) {
        if (ClientFx.has("hide_item_names")) {
            e.getToolTip().clear();
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent e) {
        float scale = ClientFx.has("held_big") ? 2.3F : ClientFx.has("held_tiny") ? 0.35F : 1.0F;
        if (scale != 1.0F) {
            e.getPoseStack().scale(scale, scale, scale);
        }
    }

    @SubscribeEvent
    public static void onNameTag(RenderNameTagEvent e) {
        if (ClientFx.has("show_own_name") && e.getEntity() == Minecraft.getInstance().player) {
            e.setResult(Event.Result.ALLOW);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientFx.clear();
        ClientHud.clear();
    }

    @SubscribeEvent
    public static void onRespawn(ClientPlayerNetworkEvent.Clone e) {
        ClientFx.clear();
    }

    private ClientEvents() {
    }
}
