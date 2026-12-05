package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

/**
 * 盔甲材质定义
 */
public class ArmorMaterialInit {
    public static final int GHOST_WARRIOR_DURABILITY_MULTIPLIER = 180;

    public static final TagKey<Item> REPAIRS_GHOST_WARRIOR_ARMOR = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "repairs_ghost_warrior_armor")
    );

    public static final ResourceKey<EquipmentAsset> GHOST_WARRIOR_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "ghost_warrior")
    );

    public static final ArmorMaterial GHOST_WARRIOR = new ArmorMaterial(
            GHOST_WARRIOR_DURABILITY_MULTIPLIER,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 5);
                map.put(ArmorType.LEGGINGS, 8);
                map.put(ArmorType.CHESTPLATE, 11);
                map.put(ArmorType.HELMET, 5);
                map.put(ArmorType.BODY, 11);
            }),
            20,
            SoundEvents.ARMOR_EQUIP_IRON,
            4.5F,
            0.125F,
            REPAIRS_GHOST_WARRIOR_ARMOR,
            GHOST_WARRIOR_ASSET
    );
}
