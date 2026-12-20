package com.annoyingworld.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** Helpers for mob behaviour that does not need custom goals. */
public final class MobUtil {

    /** Turns the mob's body and head towards the target right now. */
    public static void face(Mob m, Entity target) {
        m.getLookControl().setLookAt(target, 360.0F, 360.0F);
        m.lookAt(target, 360.0F, 360.0F);
        m.setYHeadRot(m.getYRot());
    }

    /** Face the target and stand still. */
    public static void stare(Mob m, Entity target) {
        face(m, target);
        m.getNavigation().stop();
    }

    private MobUtil() {
    }
}
