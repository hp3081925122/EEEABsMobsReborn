package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

/**
 * 盔甲材质注册
 */
public class ArmorMaterialInit {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, EEEABMobs.MOD_ID);

    public static final int GHOST_WARRIOR_DURABILITY_MULTIPLIER = 180;

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GHOST_WARRIOR = ARMOR_MATERIALS.register("ghost_warrior", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 5);
                map.put(ArmorItem.Type.LEGGINGS, 8);
                map.put(ArmorItem.Type.CHESTPLATE, 11);
                map.put(ArmorItem.Type.HELMET, 5);
            }),
            20,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(ItemInit.GHOST_STEEL_INGOT.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "ghost_warrior"))),
            4.5F,
            0.125F
    ));

    public static void register(IEventBus bus) {
        ARMOR_MATERIALS.register(bus);
    }
}
