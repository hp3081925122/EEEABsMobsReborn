package com.eeeab.eeeabsmobs.server.item;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.item.util.ModArmorMaterial;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.jetbrains.annotations.Nullable;

public class ItemGhostWarriorArmor extends ArmorItem implements IUnbreakableItem {
    public static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/armor/ghost_warrior_armor.png");
    public static final ResourceLocation LEGS_LOCATION = ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/armor/ghost_warrior_armor_legs.png");

    public ItemGhostWarriorArmor(Type type) {
        super(ModArmorMaterial.GHOST_WARRIOR_MATERIAL, type, new Item.Properties()
                .durability(type.getDurability(ModArmorMaterial.GHOST_WARRIOR_DURABILITY_MULTIPLIER))
                .rarity(Rarity.EPIC)
                .fireResistant());
    }

    @Override
    public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        if (slot == EquipmentSlot.LEGS) {
            return LEGS_LOCATION;
        }
        return LOCATION;
    }

    @Override
    public boolean canBreakItem() {
        return false;
    }
}
