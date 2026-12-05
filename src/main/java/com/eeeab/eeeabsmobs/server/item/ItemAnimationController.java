package com.eeeab.eeeabsmobs.server.item;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.animate.server.inventory.AnimationControllerMenu;
import com.eeeab.eeeabsmobs.server.item.util.ModItemStackUtils;
import com.eeeab.eeeabsmobs.server.util.TranslateUtils;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Consumer;

public class ItemAnimationController extends Item {
    private static final String NBT_ENTITY_UUID = "animationEntityUUID";

    public ItemAnimationController(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof AnimatedEntity) {
            CompoundTag tag = new CompoundTag();
            tag.store(NBT_ENTITY_UUID, UUIDUtil.CODEC, entity.getUUID());
            ModItemStackUtils.putNBT(stack, NBT_ENTITY_UUID, tag);
            if (player.level().isClientSide()) {
                player.sendOverlayMessage(TranslateUtils.simpleOtherText(this.getDescriptionId(), null, entity.getName().getString()));
            }
        }
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return ModItemStackUtils.hasNBT(stack, NBT_ENTITY_UUID) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        tooltip.accept(TranslateUtils.simpleItemText(this.getDescriptionId()));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);
        if (level instanceof ServerLevel serverLevel && ModItemStackUtils.hasNBT(itemStack, NBT_ENTITY_UUID)) {
            CompoundTag data = ModItemStackUtils.getNBT(itemStack, NBT_ENTITY_UUID);
            UUID uuid = data.read(NBT_ENTITY_UUID, UUIDUtil.CODEC).orElse(null);
            Entity entity = uuid != null ? serverLevel.getEntity(uuid) : null;
            if (player instanceof ServerPlayer serverPlayer && entity instanceof LivingEntity livingEntity && entity instanceof AnimatedEntity && entity.isAlive()) {
                serverPlayer.openMenu(new MenuProvider() {
                    @Override
                    public @NotNull Component getDisplayName() {
                        return livingEntity.getName();
                    }

                    @Override
                    public @NotNull AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
                        return new AnimationControllerMenu(containerId, playerInventory, livingEntity);
                    }
                }, buf -> buf.writeInt(livingEntity.getId()));
            }
            if (entity == null || !entity.isAlive()) {
                ModItemStackUtils.removeNbt(itemStack, NBT_ENTITY_UUID);
                return InteractionResult.FAIL;
            } else {
                player.getCooldowns().addCooldown(itemStack, 20);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
