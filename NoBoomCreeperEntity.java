package com.annoyingworld.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

/** A creeper that hisses, swells... and never actually explodes. */
public class NoBoomCreeperEntity extends Creeper {
    public NoBoomCreeperEntity(EntityType<? extends NoBoomCreeperEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    /** Vanilla only explodes when swell direction is positive; we let it swell for show but never grow. */
    @Override
    public void setSwellDir(int dir) {
        super.setSwellDir(dir > 0 ? 0 : dir);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
