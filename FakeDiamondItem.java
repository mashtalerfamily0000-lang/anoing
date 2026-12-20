package com.annoyingworld.item;

import com.annoyingworld.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

import java.util.List;

/** Looks like a diamond, is not a diamond. Using it makes it vanish in a puff of embarrassment. */
public class FakeDiamondItem extends Item {
    public FakeDiamondItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.blockPosition(), ModSounds.HONK.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.POOF, player.getX(), player.getEyeY() - 0.2, player.getZ(),
                        12, 0.3, 0.3, 0.3, 0.02);
            }
            player.displayClientMessage(Component.literal("It was fake all along.").withStyle(ChatFormatting.GRAY), true);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("100% real. Trust me.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
