package com.annoyingworld.registry;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.entity.AnnoyingOverlordEntity;
import com.annoyingworld.entity.NoBoomCreeperEntity;
import com.annoyingworld.entity.ShadowWatcherEntity;
import com.annoyingworld.entity.TinyBossChickenEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, AnnoyingWorld.MODID);

    public static final RegistryObject<EntityType<ShadowWatcherEntity>> SHADOW_WATCHER = ENTITIES.register("shadow_watcher",
            () -> EntityType.Builder.<ShadowWatcherEntity>of(ShadowWatcherEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(16).build("shadow_watcher"));

    public static final RegistryObject<EntityType<NoBoomCreeperEntity>> NO_BOOM_CREEPER = ENTITIES.register("no_boom_creeper",
            () -> EntityType.Builder.<NoBoomCreeperEntity>of(NoBoomCreeperEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.7F).clientTrackingRange(8).build("no_boom_creeper"));

    public static final RegistryObject<EntityType<TinyBossChickenEntity>> TINY_BOSS_CHICKEN = ENTITIES.register("tiny_boss_chicken",
            () -> EntityType.Builder.<TinyBossChickenEntity>of(TinyBossChickenEntity::new, MobCategory.MISC)
                    .sized(0.3F, 0.5F).clientTrackingRange(8).build("tiny_boss_chicken"));

    public static final RegistryObject<EntityType<AnnoyingOverlordEntity>> ANNOYING_OVERLORD = ENTITIES.register("annoying_overlord",
            () -> EntityType.Builder.<AnnoyingOverlordEntity>of(AnnoyingOverlordEntity::new, MobCategory.MISC)
                    .sized(0.7F, 2.1F).clientTrackingRange(10).build("annoying_overlord"));

    public static void registerAttributes(EntityAttributeCreationEvent e) {
        e.put(SHADOW_WATCHER.get(), Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 96.0D).build());
        e.put(NO_BOOM_CREEPER.get(), Creeper.createAttributes().build());
        e.put(TINY_BOSS_CHICKEN.get(), Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D).add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D).build());
        e.put(ANNOYING_OVERLORD.get(), Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D).add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D).build());
    }

    private ModEntities() {
    }
}
