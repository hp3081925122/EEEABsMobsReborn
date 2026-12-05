package com.eeeab.eeeabsmobs.server.potion;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.AttributeInit;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

// 侵蚀
public class ErodeEffect extends ModEffect {
    public ErodeEffect() {
        super(MobEffectCategory.HARMFUL, 1648179, false);
        this.addAttributeModifier(AttributeInit.CRIT_CHANCE, ResourceLocation.fromNamespaceAndPath(EEEABMobs.MOD_ID, "effect.erode.crit_chance"), 0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
