package com.eeeab.eeeabsmobs.server.item.util;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * 工具材质级别
 */
public final class ModToolsTier {
    public static final TagKey<Item> REPAIRS_RELICRON_TOOL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "repairs_relicron_tool"));
    public static final TagKey<Item> REPAIRS_IMMORTAL_TOOL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "repairs_immortal_tool"));
    public static final TagKey<Item> REPAIRS_GHOST_STEEL_TOOL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "repairs_ghost_steel_tool"));

    public static final ToolMaterial RELICRON_TIER = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.0F, 15, REPAIRS_RELICRON_TOOL);
    public static final ToolMaterial IMMORTAL_TIER = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 500, 6.0F, 2.0F, 14, REPAIRS_IMMORTAL_TOOL);
    public static final ToolMaterial GHOST_STEEL_TIER = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3000, 9.0F, 5.0F, 20, REPAIRS_GHOST_STEEL_TOOL);

    private ModToolsTier() {
    }
}
