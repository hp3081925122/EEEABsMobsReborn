package com.eeeab.eeeabsmobs.client.render.util;

import com.eeeab.eeeabsmobs.client.model.armor.ModelGhostWarriorArmor;
import com.eeeab.eeeabsmobs.client.model.util.ModModelLayer;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

/**
 * 幽魂战士自定义 3D 护甲渲染扩展（按装备槽位使用独立模型实例并在 copyModelProperties 后严格锁定可见部件）
 */
public class ModArmorStackRenderProperties implements IClientItemExtensions {
    public static boolean status;
    public static ModelGhostWarriorArmor GHOST_WARRIOR_HELMET;
    public static ModelGhostWarriorArmor GHOST_WARRIOR_CHESTPLATE;
    public static ModelGhostWarriorArmor GHOST_WARRIOR_LEGGINGS;
    public static ModelGhostWarriorArmor GHOST_WARRIOR_BOOTS;

    public static void init() {
        status = true;
        EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
        GHOST_WARRIOR_HELMET = new ModelGhostWarriorArmor(modelSet.bakeLayer(ModModelLayer.GHOST_WARRIOR_ARMOR), EquipmentSlot.HEAD);
        GHOST_WARRIOR_CHESTPLATE = new ModelGhostWarriorArmor(modelSet.bakeLayer(ModModelLayer.GHOST_WARRIOR_ARMOR), EquipmentSlot.CHEST);
        GHOST_WARRIOR_LEGGINGS = new ModelGhostWarriorArmor(modelSet.bakeLayer(ModModelLayer.GHOST_WARRIOR_ARMOR_LEGS), EquipmentSlot.LEGS);
        GHOST_WARRIOR_BOOTS = new ModelGhostWarriorArmor(modelSet.bakeLayer(ModModelLayer.GHOST_WARRIOR_ARMOR), EquipmentSlot.FEET);
    }

    public ModArmorStackRenderProperties() {
    }

    @SuppressWarnings("rawtypes")
    @Override
    public @NotNull Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
        Model replacement = IClientItemExtensions.super.getGenericArmorModel(itemStack, layerType, original);
        if (replacement instanceof ModelGhostWarriorArmor armorModel) {
            armorModel.applySlotVisibility();
        }
        return replacement;
    }

    @SuppressWarnings("rawtypes")
    @Override
    public @NotNull Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
        if (!status) {
            init();
        }
        if (itemStack.is(ItemInit.GHOST_WARRIOR_HELMET.get())) {
            return GHOST_WARRIOR_HELMET;
        } else if (itemStack.is(ItemInit.GHOST_WARRIOR_CHESTPLATE.get())) {
            return GHOST_WARRIOR_CHESTPLATE;
        } else if (itemStack.is(ItemInit.GHOST_WARRIOR_LEGGINGS.get())) {
            return GHOST_WARRIOR_LEGGINGS;
        } else if (itemStack.is(ItemInit.GHOST_WARRIOR_BOOTS.get())) {
            return GHOST_WARRIOR_BOOTS;
        }
        return original;
    }
}
