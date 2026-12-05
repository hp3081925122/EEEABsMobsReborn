package com.eeeab.eeeabsmobs.server.item.util;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/**
 * 自定义方块实体物品渲染标记（1.21.1 客户端扩展在 ClientProxy 的 RegisterClientExtensionsEvent 中注册）
 */
public class ModBlockEntityItemRender extends BlockItem {
    public ModBlockEntityItemRender(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
    }
}
