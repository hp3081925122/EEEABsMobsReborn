package com.eeeab.eeeabsmobs.server.item;

import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * 可配置物品接口
 */
public interface ConfigurableItem {

    /**
     * 用于初始化、覆盖原有物品属性
     *
     * @return 属性集合
     */
    ItemAttributeModifiers creatAttributesFromConfig();

    /**
     * 用于提供外部重置
     */
    void refreshAttributesFromConfig();
}
