package com.eeeab.eeeabsmobs.client.render.dimension;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.resources.Identifier;

/**
 * 虚空裂隙维度视觉标识（因光影兼容性未启用硬编码天空渲染，26.1.2 维度视觉由数据包 dimension_type 驱动）
 */
public final class VoidCrackEffects {
    public static final Identifier VOID_CRACK_EFFECTS = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "crack_dimension");

    private VoidCrackEffects() {
    }
}
