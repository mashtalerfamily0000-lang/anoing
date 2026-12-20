package com.annoyingworld.entity;

import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A harmless dark humanoid. It never attacks.
 * Watcher mode: stands still, stares, and vanishes when you look at it for too long or get close.
 * Follower mode: keeps a few blocks behind you for its whole lifetime.
 */
public class ShadowWatcherEntity extends PathfinderMob {
    private int lifetime = 600;
    private boolean follower;
    private int stareTicks;

    public ShadowWatcherEntity(EntityType<? extends ShadowWatcherEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.noCulling = true;
    }

    public ShadowWatcherEntity configure(boolean follower, int lifetimeTicks) {
        this.follower = follower;
        this.lifetime = lifetimeTicks;
        return this;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 96.0F, 1.0F));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return super.hurt(source, amount);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (--this.lifetime <= 0) {
            vanish();
            return;
        }
        Player p = this.level().getNearestPlayer(this, 96.0D);
        if (p == null || p.isSpectator()) {
            return;
        }
        this.lookAt(p, 60.0F, 60.0F);
        double dist = this.distanceTo(p);
        if (this.follower) {
            if (dist > 28.0D) {
                Vec3 spot = WorldUtil.spotBehind(this.level(), p, 12.0D);
                if (spot != null) {
                    this.moveTo(spot.x, spot.y, spot.z, this.getYRot(), 0.0F);
                    this.getNavigation().stop();
                }
            } else if (dist > 11.0D) {
                this.getNavigation().moveTo(p, 1.0D);
            } else {
                this.getNavigation().stop();
            }
        } else {
            if (dist < 7.0D) {
                vanish();
                return;
            }
            if (WorldUtil.isLookingAt(p, this, 0.985D)) {
                if (++this.stareTicks > 50) {
                    vanish();
                }
            } else {
                this.stareTicks = Math.max(0, this.stareTicks - 1);
            }
        }
    }

    private void vanish() {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(), 25, 0.3D, 0.8D, 0.3D, 0.01D);
            server.playSound(null, this.blockPosition(), ModSounds.STATIC.get(), SoundSource.HOSTILE, 0.6F, 0.8F);
        }
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Lifetime", this.lifetime);
        tag.putBoolean("Follower", this.follower);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lifetime = tag.getInt("Lifetime");
        this.follower = tag.getBoolean("Follower");
    }
}
