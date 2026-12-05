package com.eeeab.eeeabsmobs.server.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class ItemNetherworldKatana extends Item implements ConfigurableItem, IUnbreakableItem {

    public ItemNetherworldKatana(ToolMaterial material, Properties properties) {
        super(properties.sword(material, 8.0F, -2.6F));
    }

    @Override
    public ItemAttributeModifiers creatAttributesFromConfig() {
        return ItemAttributeModifiers.EMPTY;
    }

    @Override
    public void refreshAttributesFromConfig() {
    }

    @Override
    public boolean canBreakItem() {
        return false;
    }
}
