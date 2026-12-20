package com.annoyingworld.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Small shared helpers for positions and nearby lookups. */
public final class WorldUtil {

    /** Finds standable ground (solid below, two free blocks above) near x,z, scanning around startY. */
    @Nullable
    public static Vec3 groundAt(Level level, double x, double startY, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Math.floor(x), Math.floor(startY) + 5, Math.floor(z));
        int minY = level.getMinBuildHeight() + 1;
        for (int i = 0; i < 14 && pos.getY() > minY; i++) {
            BlockState below = level.getBlockState(pos.below());
            if (below.blocksMotion() && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                    && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                    && level.getFluidState(pos).isEmpty()) {
                return new Vec3(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            }
            pos.move(0, -1, 0);
        }
        return null;
    }

    /** A random standable spot in a ring around origin. Returns null if none was found in a few tries. */
    @Nullable
    public static Vec3 spotAround(Level level, Vec3 origin, double minDist, double maxDist) {
        RandomSource r = level.random;
        for (int i = 0; i < 12; i++) {
            double ang = r.nextDouble() * Math.PI * 2.0D;
            double d = minDist + r.nextDouble() * (maxDist - minDist);
            Vec3 v = groundAt(level, origin.x + Math.cos(ang) * d, origin.y, origin.z + Math.sin(ang) * d);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    /** A standable spot dist blocks behind where the entity is looking (horizontal). */
    @Nullable
    public static Vec3 spotBehind(Level level, Entity e, double dist) {
        double yawRad = Math.toRadians(e.getYRot());
        double bx = e.getX() + Math.sin(yawRad) * dist;
        double bz = e.getZ() - Math.cos(yawRad) * dist;
        for (int i = 0; i < 5; i++) {
            Vec3 v = groundAt(level, bx + (level.random.nextDouble() - 0.5D) * i * 2, e.getY(), bz + (level.random.nextDouble() - 0.5D) * i * 2);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    /** A standable spot dist blocks in front of the entity (horizontal). */
    @Nullable
    public static Vec3 spotAhead(Level level, Entity e, double dist) {
        double yawRad = Math.toRadians(e.getYRot());
        return groundAt(level, e.getX() - Math.sin(yawRad) * dist, e.getY(), e.getZ() + Math.cos(yawRad) * dist);
    }

    /** True if the player's crosshair is pointed at the target (cone check, no line-of-sight test). */
    public static boolean isLookingAt(Player player, Entity target, double minDot) {
        Vec3 view = player.getViewVector(1.0F).normalize();
        Vec3 to = target.getEyePosition().subtract(player.getEyePosition()).normalize();
        return view.dot(to) > minDot;
    }

    public static <T extends Entity> List<T> nearby(Level level, Class<T> type, Entity around, double radius) {
        return level.getEntitiesOfClass(type, around.getBoundingBox().inflate(radius), e -> e.isAlive() && e != around);
    }

    /** Positions inside a box around center (radius r horizontally, ry vertically) whose state matches. */
    public static List<BlockPos> scan(Level level, BlockPos center, int r, int ry, Predicate<BlockState> test, int max) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -ry, -r), center.offset(r, ry, r))) {
            if (out.size() >= max) {
                break;
            }
            if (test.test(level.getBlockState(pos))) {
                out.add(pos.immutable());
            }
        }
        return out;
    }

    public static boolean isPlayerAlive(ServerPlayer p) {
        return p != null && p.isAlive() && !p.isSpectator();
    }

    private WorldUtil() {
    }
}
