package com.annoyingworld.event.groups;

import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.EventContext;
import com.annoyingworld.event.LightFlicker;
import com.annoyingworld.event.Rarity;
import com.annoyingworld.registry.ModSounds;
import com.annoyingworld.util.FxUtil;
import com.annoyingworld.util.MobUtil;
import com.annoyingworld.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Events 21-40: the world misbehaves. */
public final class WorldEvents {
    private static final List<Block> FLOWERS = List.of(Blocks.DANDELION, Blocks.POPPY, Blocks.AZURE_BLUET,
            Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.ALLIUM, Blocks.RED_TULIP, Blocks.PINK_TULIP,
            Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.LILY_OF_THE_VALLEY, Blocks.BLUE_ORCHID);

    private static final List<SoundEvent> STRANGE = List.of(SoundEvents.SCULK_CLICKING, SoundEvents.BELL_BLOCK,
            SoundEvents.CHAIN_PLACE, SoundEvents.GLASS_BREAK, SoundEvents.ENDER_CHEST_OPEN, SoundEvents.PISTON_EXTEND,
            SoundEvents.TRIPWIRE_CLICK_ON, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundEvents.ANVIL_PLACE);

    private static AnnoyingEvent.Builder ev(String id, String title, Rarity r) {
        return AnnoyingEvent.of(id, title, r, Category.WORLD);
    }

    public static void register(Consumer<AnnoyingEvent> out) {
        // 21
        out.accept(ev("animals_stare", "Staring Contest", Rarity.COMMON).seconds(30).sound(ModSounds.DRONE::get)
                .tick((c, t) -> {
                    if (t % 2 == 0) {
                        for (Animal a : c.nearby(Animal.class, 24)) {
                            if (t % 10 == 0) {
                                MobUtil.stare(a, c.player);
                            } else {
                                MobUtil.face(a, c.player);
                            }
                        }
                    }
                }).build());
        // 22
        out.accept(ev("chicken_chorus", "Cluck Cluck Cluck", Rarity.COMMON).seconds(30).sound(ModSounds.HONK::get)
                .tick((c, t) -> {
                    if (t % 6 != 0) {
                        return;
                    }
                    List<Chicken> chickens = c.nearby(Chicken.class, 24);
                    SoundEvent s = c.random.nextBoolean() ? SoundEvents.CHICKEN_AMBIENT : SoundEvents.CHICKEN_HURT;
                    float pitch = 0.8F + c.random.nextFloat() * 0.7F;
                    if (chickens.isEmpty()) {
                        FxUtil.soundAround(c.player, s, 3, 12, 1.2F, pitch);
                    } else {
                        Chicken ch = chickens.get(c.random.nextInt(chickens.size()));
                        c.level.playSound(null, ch.blockPosition(), s, SoundSource.NEUTRAL, 1.5F, pitch);
                    }
                }).build());
        // 23
        out.accept(ev("rain", "Surprise Rain", Rarity.COMMON).sound(ModSounds.WHOOSH::get)
                .start(c -> {
                    if (c.primary) {
                        c.level.setWeatherParameters(0, 6000, true, false);
                    }
                }).build());
        // 24
        out.accept(ev("thunderstorm", "Thunderstorm Warning", Rarity.UNCOMMON).sound(ModSounds.BOOM_DEEP::get)
                .start(c -> {
                    if (c.primary) {
                        c.level.setWeatherParameters(0, 6000, true, true);
                    }
                }).build());
        // 25
        out.accept(ev("dark_sky", "Sudden Eclipse", Rarity.UNCOMMON).seconds(40).sound(ModSounds.DRONE::get)
                .fx("dark_sky").build());
        // 26
        out.accept(ev("lightning_show", "Lightning Show", Rarity.UNCOMMON).seconds(30).sound(ModSounds.BOOM_DEEP::get)
                .tick((c, t) -> {
                    if (t % 45 != 20) {
                        return;
                    }
                    Vec3 spot = WorldUtil.spotAround(c.level, c.pos(), 12, 30);
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(c.level);
                    if (spot != null && bolt != null) {
                        bolt.moveTo(spot.x, spot.y, spot.z);
                        bolt.setVisualOnly(true); // no fires, no damage: annoying, not destructive
                        c.level.addFreshEntity(bolt);
                    }
                }).build());
        // 27
        out.accept(ev("open_doors", "Open Door Policy", Rarity.COMMON).sound(ModSounds.CHIME::get)
                .start(c -> setDoors(c, true, 1.0D)).build());
        // 28
        out.accept(ev("slam_doors", "Door Slam Spree", Rarity.COMMON).seconds(20).sound(ModSounds.TICK::get)
                .tick((c, t) -> {
                    if (t % 10 == 0) {
                        setDoors(c, false, 0.35D);
                    }
                }).build());
        // 29
        out.accept(ev("torch_flicker", "Flickering Torches", Rarity.UNCOMMON).seconds(25).sound(ModSounds.STATIC::get)
                .tick((c, t) -> {
                    if (t % 5 == 0) {
                        LightFlicker.step(c, 16, 0.4D);
                    }
                }).build());
        // 30
        out.accept(ev("flower_shuffle", "Flower Shuffle", Rarity.UNCOMMON).sound(ModSounds.CHIME::get)
                .start(WorldEvents::shuffleFlowers).build());
        // 31
        out.accept(ev("extra_leaves", "Leaf Overload", Rarity.COMMON).sound(ModSounds.WHOOSH::get)
                .start(WorldEvents::growLeaves).build());
        // 32
        out.accept(ev("phantom_explosion", "Phantom Explosion", Rarity.COMMON)
                .start(c -> FxUtil.soundAround(c.player, SoundEvents.GENERIC_EXPLODE, 18, 32, 3.0F, 0.9F)).build());
        // 33
        out.accept(ev("water_tint", "Technicolor Water", Rarity.UNCOMMON).seconds(40).sound(ModSounds.CHIME::get)
                .fx("water_tint").build());
        // 34
        out.accept(ev("fog", "Pea Soup", Rarity.COMMON).seconds(40).sound(ModSounds.DRONE::get).fx("fog").build());
        // 35
        out.accept(ev("cave_sounds", "Cave Ambience", Rarity.COMMON).seconds(40)
                .tick((c, t) -> {
                    if (t % 100 == 10) {
                        FxUtil.soundSelf(c.player, SoundEvents.AMBIENT_CAVE.value(), 1.2F, 0.9F + c.random.nextFloat() * 0.2F);
                    } else if (t % 100 == 60 && c.random.nextBoolean()) {
                        FxUtil.soundAround(c.player, ModSounds.DRONE.get(), 8, 20, 0.8F, 1.0F);
                    }
                }).build());
        // 36
        out.accept(ev("noisy_blocks", "Noisy Blocks", Rarity.COMMON).seconds(30)
                .tick((c, t) -> {
                    if (t % 15 == 0) {
                        FxUtil.soundAround(c.player, STRANGE.get(c.random.nextInt(STRANGE.size())), 2, 10, 1.0F,
                                0.7F + c.random.nextFloat() * 0.6F);
                    }
                }).build());
        // 37
        out.accept(ev("flower_power", "Flower Power", Rarity.COMMON).sound(ModSounds.CHIME::get)
                .start(WorldEvents::flowerPower).build());
        // 38
        out.accept(ev("meteor", "Shooting Star", Rarity.COMMON).seconds(5).sound(ModSounds.WHOOSH::get)
                .start(c -> {
                    double ang = c.random.nextDouble() * Math.PI * 2.0D;
                    Vec3 start = c.pos().add(Math.cos(ang) * 70.0D, 80.0D, Math.sin(ang) * 70.0D);
                    c.put("meteor", start);
                    c.put("meteorVel", new Vec3(-Math.cos(ang) * 0.9D, -0.7D, -Math.sin(ang) * 0.9D));
                })
                .tick((c, t) -> {
                    Vec3 p = c.get("meteor");
                    Vec3 v = c.get("meteorVel");
                    Vec3 now = p.add(v.scale(t));
                    FxUtil.particles(c.player, ParticleTypes.FLAME, now.x, now.y, now.z, 6, 0.3D, 0.02D);
                    FxUtil.particles(c.player, ParticleTypes.LARGE_SMOKE, now.x, now.y, now.z, 3, 0.4D, 0.01D);
                })
                .end(c -> {
                    Vec3 p = c.get("meteor");
                    Vec3 v = c.get("meteorVel");
                    Vec3 hit = p.add(v.scale(c.total));
                    FxUtil.soundAt(c.player, SoundEvents.GENERIC_EXPLODE, c.pos().add(hit.subtract(c.pos()).scale(0.3D)), 1.5F, 0.6F);
                }).build());
        // 39
        out.accept(ev("sun_fast", "Time Flies", Rarity.UNCOMMON).seconds(30).sound(ModSounds.WHOOSH::get)
                .tick((c, t) -> {
                    if (c.primary) {
                        c.level.setDayTime(c.level.getDayTime() + 40L);
                    }
                }).build());
        // 40
        out.accept(ev("mobs_turn", "All Eyes On You", Rarity.COMMON).seconds(10).sound(ModSounds.DRONE::get)
                .tick((c, t) -> {
                    if (t % 2 == 0) {
                        for (Mob m : c.nearby(Mob.class, 32)) {
                            MobUtil.face(m, c.player);
                        }
                    }
                }).build());
    }

    private static void setDoors(EventContext c, boolean open, double chance) {
        BlockPos center = c.player.blockPosition();
        for (BlockPos pos : WorldUtil.scan(c.level, center, 12, 5,
                s -> s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                        && s.getValue(DoorBlock.OPEN) != open, 40)) {
            if (c.random.nextDouble() < chance) {
                BlockState s = c.level.getBlockState(pos);
                ((DoorBlock) s.getBlock()).setOpen(null, c.level, s, pos, open);
            }
        }
    }

    private static void shuffleFlowers(EventContext c) {
        List<BlockPos> flowers = WorldUtil.scan(c.level, c.player.blockPosition(), 10, 4,
                s -> s.is(BlockTags.SMALL_FLOWERS), 30);
        if (flowers.isEmpty()) {
            c.actionbar("No flowers nearby. They are relieved.");
            return;
        }
        for (BlockPos old : flowers) {
            BlockState flower = c.level.getBlockState(old);
            Vec3 spot = WorldUtil.spotAround(c.level, Vec3.atCenterOf(old), 1, 9);
            if (spot == null) {
                continue;
            }
            BlockPos target = BlockPos.containing(spot);
            if (c.level.getBlockState(target).isAir() && flower.canSurvive(c.level, target)) {
                c.level.setBlock(target, flower, 3);
                c.level.setBlock(old, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void growLeaves(EventContext c) {
        List<BlockPos> leaves = WorldUtil.scan(c.level, c.player.blockPosition(), 14, 8,
                s -> s.getBlock() instanceof LeavesBlock, 400);
        Collections.shuffle(leaves, new java.util.Random(c.random.nextLong()));
        int placed = 0;
        for (BlockPos pos : leaves) {
            if (placed >= 40) {
                break;
            }
            BlockPos next = pos.relative(Direction.getRandom(c.random));
            if (c.level.getBlockState(next).isAir()) {
                BlockState leaf = c.level.getBlockState(pos).setValue(LeavesBlock.PERSISTENT, true);
                c.level.setBlock(next, leaf, 3);
                placed++;
            }
        }
        if (placed == 0) {
            c.actionbar("The trees are feeling shy today.");
        }
    }

    private static void flowerPower(EventContext c) {
        BlockPos center = c.player.blockPosition();
        List<BlockPos> grass = WorldUtil.scan(c.level, center, 9, 4,
                s -> s.is(Blocks.GRASS_BLOCK), 300);
        List<BlockPos> spots = new ArrayList<>();
        for (BlockPos g : grass) {
            if (c.level.getBlockState(g.above()).isAir()) {
                spots.add(g.above());
            }
        }
        Collections.shuffle(spots, new java.util.Random(c.random.nextLong()));
        int n = 0;
        for (BlockPos pos : spots) {
            if (n++ >= 35) {
                break;
            }
            c.level.setBlock(pos, FLOWERS.get(c.random.nextInt(FLOWERS.size())).defaultBlockState(), 3);
        }
        for (BlockPos pos : WorldUtil.scan(c.level, center, 9, 4, s -> s.is(Blocks.GRASS) || s.is(Blocks.TALL_GRASS), 80)) {
            if (c.random.nextInt(3) == 0 && c.level.getBlockState(pos).is(Blocks.GRASS)) {
                c.level.setBlock(pos, FLOWERS.get(c.random.nextInt(FLOWERS.size())).defaultBlockState(), 3);
            }
        }
    }

    private WorldEvents() {
    }
}
