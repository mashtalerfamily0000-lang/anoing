package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.EventContext;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModEntities;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.MobUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/** Events 41-60: things that spawn or change how mobs behave. All spawned mobs are removed when the event ends. */
public final class MobEvents {
    private static final List<String> SKELETON_NAMES = List.of("Bone Appetit", "Skelly Parton", "Rattles McGee",
            "Mr. Bones", "Calcium Carl", "Spooky Steve", "Sir Clatter");

    private static AnnoyingEvent.Builder ev(String id, String title, Rarity r) {
        return AnnoyingEvent.of(id, title, r, Category.MOB);
    }

    private static void named(Mob m, String name) {
        m.setCustomName(Component.literal(name));
        m.setCustomNameVisible(true);
    }

    private static void helmet(Mob m) {
        if (m.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        }
    }

    /** Every 10 ticks, walk all tracked mobs towards the player. */
    private static void follow(EventContext c, double speed, double stop) {
        if (!c.every(10)) {
            return;
        }
        for (Entity e : c.trackedEntities()) {
            if (e instanceof PathfinderMob m && m.isAlive() && m.distanceToSqr(c.player) > stop * stop) {
                m.getNavigation().moveTo(c.player, speed);
            }
        }
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        // 41
        out.accept(ev("chicken_army", "Chicken Army", Rarity.UNCOMMON).seconds(60).sound(ModSounds.HONK::get)
                .start(c -> c.spawn(EntityType.CHICKEN, 14, 5, 10, ch -> named(ch, "Soldier Cluck")))
                .tick((c, t) -> follow(c, 1.3D, 2.5D)).build());
        // 42
        out.accept(ev("angry_bees", "Angry Bees", Rarity.UNCOMMON).seconds(40).hostile().sound(ModSounds.DRONE::get)
                .start(c -> c.spawn(EntityType.BEE, 5, 4, 8, b -> {
                    b.setRemainingPersistentAngerTime(900);
                    b.setPersistentAngerTarget(c.player.getUUID());
                    b.setTarget(c.player);
                })).build());
        // 43
        out.accept(ev("rabbit_party", "Rabbit Party", Rarity.COMMON).seconds(45).sound(ModSounds.CHIME::get)
                .start(c -> c.spawn(EntityType.RABBIT, 8, 3, 8, r -> named(r, "Bunny Bunny")))
                .tick((c, t) -> follow(c, 1.2D, 2.0D)).build());
        // 44
        out.accept(ev("shadow_creature", "Something Lurks", Rarity.UNCOMMON).seconds(45).sound(ModSounds.DRONE::get)
                .start(c -> c.spawn(ModEntities.SHADOW_WATCHER.get(), 1, 18, 26, s -> s.configure(false, 900))).build());
        // 45
        out.accept(ev("diamond_zombie", "Diamond Dave", Rarity.RARE).seconds(90).hostile().sound(ModSounds.HONK::get)
                .start(c -> c.spawn(EntityType.ZOMBIE, 1, 8, 12, z -> {
                    named(z, "Diamond Dave");
                    z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
                    z.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                    z.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
                    z.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
                    for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                            EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                        z.setDropChance(s, 0.25F);
                    }
                })).build());
        // 46
        out.accept(ev("harmless_creeper", "Totally Not Boom", Rarity.UNCOMMON).seconds(60).sound(ModSounds.CLOWN::get)
                .start(c -> c.spawn(ModEntities.NO_BOOM_CREEPER.get(), 1, 5, 8, cr -> named(cr, "Totally Not Boom")))
                .tick((c, t) -> {
                    if (t % 80 == 40) {
                        for (Entity e : c.trackedEntities()) {
                            c.level.playSound(null, e.blockPosition(), SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.0F, 1.0F);
                        }
                    }
                }).build());
        // 47
        out.accept(ev("fast_chicken", "Speedy Clucksales", Rarity.COMMON).seconds(40).sound(ModSounds.WHOOSH::get)
                .start(c -> c.spawn(EntityType.CHICKEN, 1, 6, 9, ch -> {
                    named(ch, "Speedy Clucksales");
                    ch.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.75D);
                }))
                .tick((c, t) -> follow(c, 2.0D, 1.5D)).build());
        // 48
        out.accept(ev("giant_slime", "Giant Slime", Rarity.RARE).seconds(60).hostile().sound(ModSounds.BOING::get)
                .start(c -> c.spawn(EntityType.SLIME, 1, 8, 12, s -> {
                    s.setSize(5, true);
                    named(s, "Gerald");
                })).build());
        // 49
        out.accept(ev("baby_zombies", "Baby Zombie Rush", Rarity.UNCOMMON).seconds(60).hostile().sound(ModSounds.CLOWN::get)
                .start(c -> c.spawn(EntityType.ZOMBIE, 6, 7, 12, z -> {
                    z.setBaby(true);
                    helmet(z);
                })).build());
        // 50
        out.accept(ev("funny_skeleton", "Funny Bones", Rarity.COMMON).seconds(60).hostile().sound(ModSounds.CLOWN::get)
                .start(c -> c.spawn(EntityType.SKELETON, 1, 9, 13, s -> {
                    named(s, SKELETON_NAMES.get(c.random.nextInt(SKELETON_NAMES.size())));
                    helmet(s);
                })).build());
        // 51
        out.accept(ev("mystery_villager", "Mysterious Stranger", Rarity.UNCOMMON).seconds(60).sound(ModSounds.CHIME::get)
                .start(c -> c.spawn(EntityType.WANDERING_TRADER, 1, 6, 10, w -> {
                    named(w, "Mysterious Stranger");
                    w.setDespawnDelay(1300);
                })).build());
        // 52
        out.accept(ev("pigs_follow", "Pig Parade", Rarity.COMMON).seconds(40).sound(ModSounds.HONK::get)
                .start(c -> {
                    if (c.nearby(Pig.class, 32).isEmpty()) {
                        c.spawn(EntityType.PIG, 4, 5, 9, p -> named(p, "Pig Posse"));
                    }
                })
                .tick((c, t) -> {
                    if (c.every(10)) {
                        for (Pig p : c.nearby(Pig.class, 32)) {
                            if (p.distanceToSqr(c.player) > 6.25D) {
                                p.getNavigation().moveTo(c.player, 1.25D);
                            }
                        }
                    }
                }).build());
        // 53
        out.accept(ev("fake_herobrine", "Not Herobrine", Rarity.RARE).seconds(10).sound(ModSounds.WHISPER::get)
                .start(c -> {
                    Vec3 spot = WorldUtil.spotAhead(c.level, c.player, 20);
                    if (spot == null) {
                        spot = WorldUtil.spotAround(c.level, c.pos(), 16, 24);
                    }
                    if (spot != null) {
                        c.spawnAt(ModEntities.SHADOW_WATCHER.get(), spot, s -> s.configure(false, 200));
                    }
                }).build());
        // 54
        out.accept(ev("invisible_mobs", "Invisible Friends", Rarity.COMMON).seconds(45).sound(ModSounds.CHIME::get)
                .start(c -> {
                    List<EntityType<? extends Mob>> types = List.of(EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.CHICKEN);
                    for (int i = 0; i < 6; i++) {
                        c.spawn(types.get(c.random.nextInt(types.size())), 1, 3, 8,
                                m -> m.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 50, 0, false, false)));
                    }
                }).build());
        // 55
        out.accept(ev("hostile_wave", "Mob Wave", Rarity.RARE).seconds(75).hostile().sound(ModSounds.BOOM_DEEP::get)
                .cooldown(900)
                .start(c -> {
                    c.spawn(EntityType.ZOMBIE, 4, 9, 14, MobEvents::helmet);
                    c.spawn(EntityType.SKELETON, 3, 9, 14, MobEvents::helmet);
                    c.spawn(EntityType.SPIDER, 1, 9, 14, null);
                }).build());
        // 56
        out.accept(ev("target_switch", "Friendly Fire", Rarity.UNCOMMON).seconds(25).hostile().sound(ModSounds.CLOWN::get)
                .start(c -> {
                    if (c.nearby(Monster.class, 24).size() < 2) {
                        c.spawn(EntityType.ZOMBIE, 2, 8, 12, MobEvents::helmet);
                        c.spawn(EntityType.SKELETON, 2, 8, 12, MobEvents::helmet);
                    }
                })
                .tick((c, t) -> {
                    if (t % 40 != 5) {
                        return;
                    }
                    for (Monster m : c.nearby(Monster.class, 24)) {
                        List<LivingEntity> others = c.level.getEntitiesOfClass(LivingEntity.class,
                                m.getBoundingBox().inflate(12.0D), e -> e != m && e.isAlive() && !(e instanceof ArmorStand));
                        if (!others.isEmpty()) {
                            m.setTarget(others.get(c.random.nextInt(others.size())));
                        }
                    }
                }).build());
        // 57
        out.accept(ev("tiny_boss_chicken", "Colonel Cluck", Rarity.RARE).seconds(90).hostile().sound(ModSounds.HONK::get)
                .start(c -> c.spawn(ModEntities.TINY_BOSS_CHICKEN.get(), 1, 6, 9, null)).build());
        // 58
        out.accept(ev("staring_villager", "The Watcher on the Hill", Rarity.UNCOMMON).seconds(45).sound(ModSounds.DRONE::get)
                .start(c -> c.spawn(EntityType.VILLAGER, 1, 30, 38, v -> {
                    v.setNoAi(true);
                    v.setSilent(true);
                }))
                .tick((c, t) -> {
                    for (Entity e : c.trackedEntities()) {
                        if (e instanceof Villager v && v.isAlive()) {
                            MobUtil.face(v, c.player);
                            if (v.distanceToSqr(c.player) < 100.0D) {
                                v.discard();
                            }
                        }
                    }
                }).build());
        // 59
        out.accept(ev("noisy_parrots", "Parrot Panic", Rarity.COMMON).seconds(45).sound(ModSounds.HONK::get)
                .start(c -> c.spawn(EntityType.PARROT, 6, 4, 9, p -> p.setVariant(Parrot.Variant.byId(c.random.nextInt(5)))))
                .tick((c, t) -> {
                    follow(c, 1.2D, 3.0D);
                    if (t % 25 == 0) {
                        for (Entity e : c.trackedEntities()) {
                            if (e.isAlive() && c.random.nextInt(3) == 0) {
                                c.level.playSound(null, e.blockPosition(), SoundEvents.PARROT_AMBIENT, SoundSource.NEUTRAL,
                                        1.6F, 0.8F + c.random.nextFloat() * 0.6F);
                            }
                        }
                    }
                }).build());
        // 60
        out.accept(ev("runaway_zombie", "Coward Carl", Rarity.COMMON).seconds(45).sound(ModSounds.CLOWN::get)
                .start(c -> c.spawn(EntityType.ZOMBIE, 1, 8, 12, z -> {
                    named(z, "Coward Carl");
                    helmet(z);
                }))
                .tick((c, t) -> {
                    if (t % 5 != 0) {
                        return;
                    }
                    for (Entity e : c.trackedEntities()) {
                        if (e instanceof PathfinderMob z && z.isAlive()) {
                            z.setTarget(null);
                            z.setAggressive(false);
                            if (z.distanceToSqr(c.player) < 256.0D) {
                                Vec3 away = DefaultRandomPos.getPosAway(z, 16, 7, c.pos());
                                if (away != null) {
                                    z.getNavigation().moveTo(away.x, away.y, away.z, 1.3D);
                                }
                            }
                        }
                    }
                }).build());
    }

    private MobEvents() {
    }
}
