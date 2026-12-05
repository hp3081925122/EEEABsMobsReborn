package com.eeeab.eeeabsmobs.server.item;

import com.eeeab.eeeabsmobs.server.init.EffectInit;
import com.eeeab.eeeabsmobs.server.util.TranslateUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class ItemImmortalSword extends Item {
    public ItemImmortalSword(ToolMaterial material, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(properties.sword(material, attackDamageModifier, attackSpeedModifier));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        tooltip.accept(TranslateUtils.simpleItemText(this.getDescriptionId()));
    }

    @Override
    public void hurtEnemy(ItemStack itemStack, LivingEntity target, LivingEntity entity) {
        target.addEffect(new MobEffectInstance(EffectInit.ERODE_EFFECT, 100, 0));
        super.hurtEnemy(itemStack, target, entity);
    }
}
