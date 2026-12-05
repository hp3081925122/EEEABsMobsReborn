package com.eeeab.eeeabsmobs.server.item.util;

import com.eeeab.eeeabsmobs.server.item.ItemGhostWarriorArmor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModArmorUtil {
    private ModArmorUtil() {
    }

    // 检查玩家是否穿戴全套盔甲
    public static boolean checkFullSuitOfArmor(ArmorMaterial material, Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chestPlate = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (boots.isEmpty() || leggings.isEmpty() || chestPlate.isEmpty() || helmet.isEmpty()) {
            return false;
        }
        return matchesMaterial(boots, material)
                && matchesMaterial(leggings, material)
                && matchesMaterial(chestPlate, material)
                && matchesMaterial(helmet, material);
    }

    private static boolean matchesMaterial(ItemStack stack, ArmorMaterial material) {
        return stack.getItem() instanceof ItemGhostWarriorArmor armor && armor.getArmorMaterial().equals(material);
    }
}
