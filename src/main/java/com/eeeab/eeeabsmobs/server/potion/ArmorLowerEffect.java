package com.eeeab.eeeabsmobs.server.potion;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

// 护甲无效化
public class ArmorLowerEffect extends ModEffect {
    public ArmorLowerEffect() {
        super(MobEffectCategory.HARMFUL, 7004023, false);
        this.addAttributeModifier(Attributes.ARMOR, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "effect.armor_lower.armor"), -0.2D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ARMOR_TOUGHNESS, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "effect.armor_lower.toughness"), -0.2D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
