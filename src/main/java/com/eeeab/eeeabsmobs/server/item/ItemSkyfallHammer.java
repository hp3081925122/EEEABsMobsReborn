package com.eeeab.eeeabsmobs.server.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class ItemSkyfallHammer extends Item {
    public ItemSkyfallHammer(ToolMaterial material, Properties properties) {
        super(properties.pickaxe(material, 8.0F, -2.8F));
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
        return super.canPerformAction(stack, itemAbility) || itemAbility == ItemAbilities.SWORD_SWEEP;
    }
}
