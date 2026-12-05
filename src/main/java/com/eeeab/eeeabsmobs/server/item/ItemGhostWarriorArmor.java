package com.eeeab.eeeabsmobs.server.item;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.item.util.ModArmorMaterial;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public class ItemGhostWarriorArmor extends Item implements IUnbreakableItem {
    public static final Identifier LOCATION = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/armor/ghost_warrior_armor.png");
    public static final Identifier LEGS_LOCATION = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/armor/ghost_warrior_armor_legs.png");

    private final ArmorType armorType;

    public ItemGhostWarriorArmor(ArmorType type, Item.Properties properties) {
        super(properties
                .humanoidArmor(ModArmorMaterial.GHOST_WARRIOR_MATERIAL, type)
                .rarity(Rarity.EPIC)
                .fireResistant());
        this.armorType = type;
    }

    public ArmorType getArmorType() {
        return this.armorType;
    }

    public ArmorMaterial getArmorMaterial() {
        return ModArmorMaterial.GHOST_WARRIOR_MATERIAL;
    }

    @Override
    public boolean canBreakItem() {
        return false;
    }
}
