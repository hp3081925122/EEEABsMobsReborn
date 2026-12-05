package com.eeeab.eeeabsmobs.server.item;

import net.minecraft.world.item.component.SwingAnimation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.particle.util.ModParticleUtils;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityCameraShake;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityGuardianBlade;
import com.eeeab.eeeabsmobs.server.entity.util.ModEntityUtils;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.init.SoundInit;
import com.eeeab.eeeabsmobs.server.util.TranslateUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.Objects;
import java.util.function.Consumer;

public class ItemGuardianAxe extends Item implements ConfigurableItem, IUnbreakableItem {
    private static final Identifier KNOCKBACK_RESISTANCE_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guardian_axe_knockback_resistance");
    private static final Identifier SWEEPING_DAMAGE_RATIO_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "guardian_axe_sweeping_damage_ratio");
    private ItemAttributeModifiers defaultModifiers;

    public ItemGuardianAxe(ToolMaterial material, Properties properties) {
        super(properties.axe(material, 6.0F, -3.1F));
        this.defaultModifiers = this.creatAttributesFromConfig();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        BlockHitResult result = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (Objects.equals(hand, InteractionHand.MAIN_HAND) && HitResult.Type.BLOCK == result.getType() && Direction.UP == result.getDirection()) {
            player.swing(hand, SwingAnimation.DEFAULT, true);
            player.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 1F + player.getRandom().nextFloat() * 0.1F);
            EntityCameraShake.cameraShake(level, player.position(), 8, 0.125F, 0, 20);
            double x, y, z;
            BlockPos blockPos = result.getBlockPos();
            if (player.position().distanceTo(Vec3.atCenterOf(blockPos)) > 5) {
                float f0 = (float) Math.toRadians(player.getYRot() + 90);
                x = player.getX() + Mth.cos(f0) * 3.0D;
                y = player.getY() + 0.1D;
                z = player.getZ() + Mth.sin(f0) * 3.0D;
            } else {
                x = blockPos.getX();
                y = blockPos.getY();
                z = blockPos.getZ();
            }
            ModParticleUtils.roundParticleOutburst(player.level(), 40, new ParticleOptions[]{ParticleTypes.SOUL_FIRE_FLAME}, x, y, z, 0.3F);
            if (!level.isClientSide()) {
                Vec3 lookAngle = player.getLookAngle();
                Vec3[] vec3s = new Vec3[]{lookAngle.yRot(0.5F), lookAngle, lookAngle.yRot(-0.5F)};
                Vec3 point = ModEntityUtils.checkSummonEntityPoint(player, player.getX(), player.getZ(), y - 5, y);
                for (Vec3 vec3 : vec3s) {
                    float f0 = (float) Mth.atan2(vec3.z, vec3.x);
                    float f1 = 1F + player.getBbWidth();
                    x = point.x + Mth.cos(f0) * f1;
                    y = point.y;
                    z = point.z + Mth.sin(f0) * f1;
                    EntityGuardianBlade blade = new EntityGuardianBlade(player.level(), player, x, y, z, f0, false);
                    player.level().addFreshEntity(blade);
                }
            }
            player.getCooldowns().addCooldown(itemStack, (int) (ModConfigHandler.COMMON.items.doomboltAxeConfig.get() * 20));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    @Override
    public void hurtEnemy(ItemStack itemStack, LivingEntity hitEntity, LivingEntity livingEntity) {
        if (!hitEntity.level().isClientSide()) {
            hitEntity.playSound(SoundInit.GIANT_AXE_HIT.get(), 1F, 0.2F);
        }
        super.hurtEnemy(itemStack, hitEntity, livingEntity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (TranslateUtils.SHOW_ITEM_CD) tooltip.accept(TranslateUtils.itemCoolTime(ModConfigHandler.COMMON.items.doomboltAxeConfig.get()));
        // 对应原版横扫之刃 1 级公式：1 - 1 / (level + 1) = 50%
        int i = (int) ((1.0F - 1.0F / (1 + 1)) * 100);
        TranslateUtils.complexText(TranslateUtils.ITEM_PREFIX, 2, ChatFormatting.GRAY, this.getDescriptionId(), Component.literal(i > 0 ? i + "%" : "1.0").withStyle(ChatFormatting.YELLOW)).forEach(tooltip);
    }

    @Override
    public int getEnchantmentLevel(ItemInstance stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.SWEEPING_EDGE)) {
            return Math.max(1, super.getEnchantmentLevel(stack, enchantment));
        }
        return super.getEnchantmentLevel(stack, enchantment);
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
        return ItemAbilities.SWORD_SWEEP == itemAbility || super.canPerformAction(stack, itemAbility);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return this.defaultModifiers != null ? this.defaultModifiers : super.getDefaultAttributeModifiers(stack);
    }

    @Override
    public ItemAttributeModifiers creatAttributesFromConfig() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ModConfigHandler.COMMON.items.doomboltAxe.attackDamageValue - 1D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ModConfigHandler.COMMON.items.doomboltAxe.attackSpeedValue - 4D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(KNOCKBACK_RESISTANCE_ID, 0.1D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.SWEEPING_DAMAGE_RATIO, new AttributeModifier(SWEEPING_DAMAGE_RATIO_ID, 0.5D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public void refreshAttributesFromConfig() {
        this.defaultModifiers = this.creatAttributesFromConfig();
    }

    @Override
    public boolean canBreakItem() {
        return false;
    }
}
