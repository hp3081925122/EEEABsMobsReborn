package com.eeeab.eeeabsmobs.server.item.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class ModItemStackUtils {
    private ModItemStackUtils() {
    }

    /**
     * 判断是否存在指定的 NBT 标签数据
     *
     * @param itemStack 物品栈
     * @param keyName   键名
     * @return 是否存在
     */
    public static boolean hasNBT(ItemStack itemStack, String keyName) {
        if (itemStack.isEmpty()) return false;
        CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
        return customData != null && customData.contains(keyName);
    }

    /**
     * 获取 NBT 标签数据
     *
     * @param itemStack 物品栈
     * @param keyName   键名
     * @return NBT 标签数据
     */
    public static CompoundTag getNBT(ItemStack itemStack, String keyName) {
        CustomData customData = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag root = customData.copyTag();
        if (!root.contains(keyName)) {
            putNBT(itemStack, keyName, new CompoundTag());
            return new CompoundTag();
        }
        return root.getCompoundOrEmpty(keyName);
    }

    /**
     * 设置物品栈的 NBT 标签数据
     *
     * @param itemStack 物品栈
     * @param keyName   键名
     * @param compound  NBT 标签
     */
    public static void putNBT(ItemStack itemStack, String keyName, CompoundTag compound) {
        CustomData.update(DataComponents.CUSTOM_DATA, itemStack, tag -> tag.put(keyName, compound.copy()));
    }

    /**
     * 移除物品栈中指定 NBT 标签数据
     *
     * @param stack   物品栈
     * @param keyName 键名
     */
    public static void removeNbt(ItemStack stack, String keyName) {
        if (hasNBT(stack, keyName)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(keyName));
        }
    }
}
