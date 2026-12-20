package com.annoyingworld.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/**
 * Temporary block changes. Remembers the original state of every changed position and puts it back later,
 * but only where the block is still the one we placed (so player edits in the meantime are never overwritten).
 */
public final class BlockSwap {
    private final ServerLevel level;
    private final Map<BlockPos, BlockState> original = new HashMap<>();
    private final Map<BlockPos, BlockState> placed = new HashMap<>();

    public BlockSwap(ServerLevel level) {
        this.level = level;
    }

    /** Flag 2 = send to clients, but no neighbour updates and no drops. */
    public void set(BlockPos pos, BlockState state) {
        BlockPos key = pos.immutable();
        original.putIfAbsent(key, level.getBlockState(key));
        placed.put(key, state);
        level.setBlock(key, state, 2);
    }

    public boolean isEmpty() {
        return original.isEmpty();
    }

    public int size() {
        return original.size();
    }

    /** Puts one position back to what it was, if it still holds what we placed. */
    public void restore(BlockPos pos) {
        BlockState orig = original.remove(pos);
        BlockState mine = placed.remove(pos);
        if (orig != null && mine != null && level.getBlockState(pos) == mine) {
            level.setBlock(pos, orig, 2);
        }
    }

    public void restoreAll() {
        for (BlockPos pos : original.keySet().toArray(new BlockPos[0])) {
            restore(pos);
        }
    }
}
