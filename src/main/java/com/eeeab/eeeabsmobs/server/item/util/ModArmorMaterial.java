package com.eeeab.eeeabsmobs.server.item.util;

import com.eeeab.eeeabsmobs.server.init.ArmorMaterialInit;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;

/**
 * 盔甲材质常量引用（1.21.1 已迁移至 ArmorMaterialInit 注册表）
 */
public final class ModArmorMaterial {
    public static final Holder<ArmorMaterial> GHOST_WARRIOR_MATERIAL = ArmorMaterialInit.GHOST_WARRIOR;
    public static final int GHOST_WARRIOR_DURABILITY_MULTIPLIER = ArmorMaterialInit.GHOST_WARRIOR_DURABILITY_MULTIPLIER;

    private ModArmorMaterial() {
    }
}
