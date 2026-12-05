package com.eeeab.eeeabsmobs.server.entity.mob;

import com.eeeab.eeeabsmobs.server.entity.mob.corpse.EntityCorpseToPlayer;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityAbsImmortal;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.world.entity.Entity;

/**
 * 模组自定义生物类别判定（1.21.1 移除原版 MobType 后的等价判定工具）
 */
public final class ModMobType {
    private ModMobType() {
    }

    public static boolean isImmortal(Entity entity) {
        return entity instanceof EntityAbsImmortal || (entity != null && entity.getType().builtInRegistryHolder().is(ModTagKey.IMMORTAL_ARMY));
    }

    public static boolean isPlayerSummons(Entity entity) {
        return entity instanceof EntityCorpseToPlayer;
    }
}
