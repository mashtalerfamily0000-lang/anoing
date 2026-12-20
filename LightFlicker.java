package com.annoyingworld.event;

import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Makes torches and lanterns around the player blink off and on. Uses {@link BlockSwap}, so every light is put
 * back when the event ends and a block a player placed in the gap is never overwritten.
 */
public final class LightFlicker {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private static boolean isLight(BlockState s) {
        return (s.getBlock() instanceof TorchBlock && !(s.getBlock() instanceof RedstoneTorchBlock))
                || s.getBlock() instanceof LanternBlock;
    }

    /** Call every few ticks. Switches a random share (chance 0..1) of nearby lights off and the rest on. */
    public static void step(EventContext c, int radius, double chance) {
        List<BlockPos> lights = c.data("lights", () -> WorldUtil.scan(c.level, c.player.blockPosition(), radius, radius / 2,
                LightFlicker::isLight, 64));
        BlockSwap swap = c.blocks();
        swap.restoreAll();
        for (BlockPos pos : lights) {
            if (c.random.nextDouble() < chance && isLight(c.level.getBlockState(pos))) {
                swap.set(pos, AIR);
            }
        }
    }

    private LightFlicker() {
    }
}
