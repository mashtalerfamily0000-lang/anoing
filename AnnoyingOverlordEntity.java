package com.annoyingworld.entity;

import com.annoyingworld.registry.ModItems;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

/** Rare boss: it does not so much kill you as ruin your afternoon. */
public class AnnoyingOverlordEntity extends Monster {
    private final ServerBossEvent bossEvent = new ServerBossEvent(Component.literal("The Annoying One"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public AnnoyingOverlordEntity(EntityType<? extends AnnoyingOverlordEntity> type, Level level) {
        super(type, level);
        this.xpReward = 100;
        this.setPersistenceRequired();
        this.setCustomName(Component.literal("The Annoying One"));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.tickCount % 100 == 0 && this.getTarget() instanceof ServerPlayer p
                && WorldUtil.isPlayerAlive(p)) {
            cast(p);
        }
    }

    private void cast(ServerPlayer p) {
        this.level().playSound(null, this.blockPosition(), ModSounds.CLOWN.get(), SoundSource.HOSTILE, 1.5F, 0.7F);
        switch (this.random.nextInt(4)) {
            case 0 -> {
                p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200));
                p.displayClientMessage(Component.literal("The Annoying One makes the room spin."), true);
            }
            case 1 -> {
                p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30));
                p.displayClientMessage(Component.literal("Gravity is optional."), true);
            }
            case 2 -> {
                if (this.level() instanceof ServerLevel sl) {
                    for (int i = 0; i < 2; i++) {
                        Zombie z = EntityType.ZOMBIE.create(sl);
                        Vec3 spot = WorldUtil.spotAround(sl, this.position(), 2, 5);
                        if (z != null && spot != null) {
                            z.moveTo(spot.x, spot.y, spot.z, this.random.nextFloat() * 360F, 0F);
                            z.setBaby(true);
                            z.setCustomName(Component.literal("Intern"));
                            z.finalizeSpawn(sl, sl.getCurrentDifficultyAt(z.blockPosition()), MobSpawnType.EVENT, null, null);
                            sl.addFreshEntity(z);
                        }
                    }
                }
                p.displayClientMessage(Component.literal("Interns have arrived."), true);
            }
            default -> {
                Vec3 spot = WorldUtil.spotAround(this.level(), p.position(), 5, 9);
                if (spot != null) {
                    p.teleportTo(spot.x, spot.y, spot.z);
                }
                p.displayClientMessage(Component.literal("Please hold. Relocating you."), true);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.FAKE_DIAMOND.get(), 3 + this.random.nextInt(3)));
        this.spawnAtLocation(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 1));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }
}
