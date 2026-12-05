package com.eeeab.eeeabsmobs.server.item;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class ItemNetherworldKatana extends SwordItem implements ConfigurableItem, IUnbreakableItem {

    public ItemNetherworldKatana(Tier tier, Properties properties) {
        super(tier, properties.attributes(SwordItem.createAttributes(tier, 8, -2.6F)));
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
