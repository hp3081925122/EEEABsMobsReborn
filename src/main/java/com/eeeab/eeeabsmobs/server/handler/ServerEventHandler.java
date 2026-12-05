package com.eeeab.eeeabsmobs.server.handler;

import com.eeeab.eeeabsmobs.server.ability.Ability;
import com.eeeab.eeeabsmobs.server.ability.AbilityHandler;
import com.eeeab.eeeabsmobs.server.ability.abilities.ChainswordComboAbility;
import com.eeeab.eeeabsmobs.server.ability.abilities.SkyfallHammerAbility;
import com.eeeab.eeeabsmobs.server.ability.abilities.SoulSummonNecklaceAbility;
import com.eeeab.eeeabsmobs.server.capability.*;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityOverloadExplode;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityBloodBall;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityShamanBomb;
import com.eeeab.eeeabsmobs.server.entity.mob.IMob;
import com.eeeab.eeeabsmobs.server.entity.mob.corpse.EntityAbsCorpse;
import com.eeeab.eeeabsmobs.server.entity.mob.corpse.EntityCorpseWarlock;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityAbsImmortal;
import com.eeeab.eeeabsmobs.server.entity.mob.immortal.EntityImmortalExecutioner;
import com.eeeab.eeeabsmobs.server.init.*;
import com.eeeab.eeeabsmobs.server.item.IUnbreakableItem;
import com.eeeab.eeeabsmobs.server.message.ICapabilityMessage;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

// 服务端事件处理器
public final class ServerEventHandler {

    @SubscribeEvent
    public void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (event.getItemStack().getItem() instanceof IUnbreakableItem unbreakableItem) {
            ItemStack itemStack = event.getItemStack();
            boolean hasUnbreakable = itemStack.has(DataComponents.UNBREAKABLE);
            boolean hasCodeFlag = Boolean.TRUE.equals(itemStack.get(DataComponentInit.CODE_UNBREAKABLE_FLAG.get()));
            if (!unbreakableItem.canBreakItem()) {
                if (!hasUnbreakable) {
                    itemStack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
                    itemStack.set(DataComponentInit.CODE_UNBREAKABLE_FLAG.get(), true);
                }
            } else if (hasUnbreakable && hasCodeFlag) {
                itemStack.remove(DataComponents.UNBREAKABLE);
                itemStack.remove(DataComponentInit.CODE_UNBREAKABLE_FLAG.get());
            }
        }
    }

    // 实体加载到世界时
    @SubscribeEvent
    public void onJoinWorld(final EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Player) {
            AbilityCapability.IAbilityCapability capability = AbilityHandler.INSTANCE.getAbilityCapability((LivingEntity) entity);
            if (capability != null) capability.onInit((LivingEntity) entity);
        }

        if (event.getLevel().isClientSide()) return;

        if (entity instanceof AbstractSkeleton abstractSkeleton) {
            abstractSkeleton.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(abstractSkeleton, EntityAbsImmortal.class, 0, true, false, null));
        }
        if (entity instanceof Zombie zombie && !(zombie instanceof ZombifiedPiglin)) {
            zombie.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(zombie, EntityAbsImmortal.class, 0, true, false, null));
            zombie.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(zombie, EntityAbsCorpse.class, 0, true, false, null));
        }
        if (entity instanceof AbstractVillager villager) {
            villager.goalSelector.addGoal(3, new AvoidEntityGoal<>(villager, EntityAbsImmortal.class, 6.0F, 1.0D, 1.2D));
            villager.goalSelector.addGoal(3, new AvoidEntityGoal<>(villager, EntityAbsCorpse.class, 6.0F, 1.0D, 1.2D));
        }
        if (entity instanceof Raider raider && !(raider instanceof SpellcasterIllager)) {
            raider.goalSelector.addGoal(5, new NearestAttackableTargetGoal<>(raider, EntityAbsImmortal.class, 5, true, false, null));
        }
    }

    // 实体游戏刻
    @SubscribeEvent
    public void onLivingEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            StunCapability.IStunCapability stunCapability = CapabilityHandler.getCapability(entity, CapabilityHandler.STUN_CAPABILITY);
            if (stunCapability != null) {
                stunCapability.tick(entity);
            }

            AbilityCapability.IAbilityCapability abilityCapability = CapabilityHandler.getCapability(entity, CapabilityHandler.ABILITY_CAPABILITY);
            if (abilityCapability != null) {
                abilityCapability.tick(entity);
            }

            FrenzyCapability.IFrenzyCapability frenzyCapability = CapabilityHandler.getCapability(entity, CapabilityHandler.FRENZY_CAPABILITY);
            if (frenzyCapability != null) {
                frenzyCapability.tick(entity);
            }

            ElectricityCapability.IElectricityCapability electricityCapability = CapabilityHandler.getCapability(entity, CapabilityHandler.ELECTRICITY_CAPABILITY);
            if (electricityCapability != null) {
                electricityCapability.tick(entity);
            }
        }
    }

    // 玩家游戏刻
    @SubscribeEvent
    public void onPlayerTickEvent(PlayerTickEvent.Post event) {
        updateGuardianCoreStack(event.getEntity());
    }

    // 当实体跌落时
    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (event.getDistance() <= 3) return;
            Ability<?> ability = AbilityHandler.INSTANCE.getAbility(player, AbilityHandler.SKYFALL_HAMMER_ABILITY);
            if (ability instanceof SkyfallHammerAbility skyfallAbility) {
                if (skyfallAbility.isUsing() && skyfallAbility.isFalling()) {
                    event.setCanceled(true);
                }
            }
        }
    }

    // 新效果或者已存在但是等级更高或时间更长的效果添加到实体触发
    @SubscribeEvent
    public void onAddPointEffect(MobEffectEvent.Added event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (!event.getEntity().level().isClientSide()) {
            doCapabilityEffect(effectInstance, event.getEntity(), true, false);
        }
    }

    // 效果被移除时
    @SubscribeEvent
    public void onRemovePotionEffect(MobEffectEvent.Remove event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (!event.getEntity().level().isClientSide() && effectInstance != null) {
            if (doCapabilityEffect(effectInstance, event.getEntity(), false, true)) {
                event.setCanceled(true);
            }
        }
    }

    // 药水失效时
    @SubscribeEvent
    public void onExpirePotionEffect(MobEffectEvent.Expired event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (!event.getEntity().level().isClientSide() && effectInstance != null) {
            doCapabilityEffect(effectInstance, event.getEntity(), false, false);
        }
    }

    // 实体跳起来时
    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(EffectInit.STUN_EFFECT)) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0, 1));
        }
    }

    // 玩家攻击实体时
    @SubscribeEvent
    public void onPlayerAttack(AttackEntityEvent event) {
        if (event.getEntity().hasEffect(EffectInit.STUN_EFFECT)) {
            event.setCanceled(true);
            return;
        }

        ItemStack itemStack = event.getEntity().getMainHandItem();
        if (itemStack.is(ItemInit.CHAINSWORD.get())) {
            Ability<?> ability = AbilityHandler.INSTANCE.getAbility(event.getEntity(), AbilityHandler.CHAINSWORD_COMBO_ABILITY);
            if (ability instanceof ChainswordComboAbility comboAbility) {
                comboAbility.setPrimary(event.getTarget().getUUID());
                comboAbility.setPrimaryTick(event.getEntity().tickCount);
            }
        }
    }

    // 玩家右键物品时
    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity().hasEffect(EffectInit.STUN_EFFECT)) {
            event.setCanceled(true);
        }
    }

    // 玩家右键方块时
    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().hasEffect(EffectInit.STUN_EFFECT)) {
            event.setCanceled(true);
        }
    }

    // 玩家右键实体时
    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity().hasEffect(EffectInit.STUN_EFFECT)) {
            event.setCanceled(true);
        }
    }

    // 玩家将要打破方块时
    @SubscribeEvent
    public void onBreakBlock(BreakBlockEvent event) {
        if (event.getPlayer().hasEffect(EffectInit.STUN_EFFECT)) {
            event.setCanceled(true);
        }
    }

    // 玩家放置方块前时
    @SubscribeEvent
    public void onPlaceBlock(BlockEvent.EntityPlaceEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity living && living.hasEffect(EffectInit.STUN_EFFECT)) {
            event.setCanceled(true);
        }
    }

    // 实体使用物品时
    @SubscribeEvent
    public void onUseItem(LivingEntityUseItemEvent event) {
        LivingEntity living = event.getEntity();
        if (event instanceof ICancellableEvent cancellable && living.hasEffect(EffectInit.STUN_EFFECT)) {
            cancellable.setCanceled(true);
        }
    }

    // 实体使用物品后
    @SubscribeEvent
    public void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity user = event.getEntity();
        if (!(user instanceof Player player)) return;
        if (player.isCreative() || player.isSpectator()) return;
        ItemStack usedItem = event.getItem();
        boolean isFood = usedItem.has(DataComponents.FOOD);
        boolean isPotion = usedItem.getItem() instanceof PotionItem;
        if (!isFood && !isPotion) return;
        LivingEntity target = player.getLastHurtMob();
        if (target != null && !target.isAlive()) return;
        if (target instanceof IMob iMob && iMob.isBossLevel()) {
            ThreatMemoryCapability.IThreatMemoryCapability hurtMemoryCapability = CapabilityHandler.getCapability(target, CapabilityHandler.THREATMEMORY_CAPABILITY);
            if (hurtMemoryCapability != null) {
                float threatDamage = Math.min(calculateThreatDamage(usedItem, player), 20F);
                if ((player.getHealth() / player.getMaxHealth()) <= 0.5) threatDamage *= 2;
                if (threatDamage > 0) hurtMemoryCapability.recordDamage(target, player, threatDamage);
            }
        }
    }

    // 实体被击退
    @SubscribeEvent
    public void onLivingEntityKnockBack(LivingKnockBackEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof IMob iMob && iMob.isBossLevel()) {
            event.setStrength(0F);
            event.setCanceled(true);
        }
    }

    // 挂载实体时
    @SubscribeEvent
    public void onEntityMountEntity(EntityMountEvent event) {
        Entity entity = event.getEntityMounting();
        if (entity instanceof IMob iMob && iMob.isBossLevel()) {
            event.setCanceled(true);
        }
    }

    // 实体受伤时（对应原版 LivingHurtEvent）
    @SubscribeEvent
    public void onLivingEntityHurt(LivingDamageEvent.Pre event) {
        DamageSource source = event.getSource();
        Entity directEntity = source.getDirectEntity();
        LivingEntity hurtEntity = event.getEntity();

        if (directEntity instanceof EntityShamanBomb shamanBomb) {
            if (shamanBomb.reboundFlag) {
                hurtEntity.addEffect(new MobEffectInstance(EffectInit.STUN_EFFECT, 100, 0, false, false, true));
            }
        }

        if (hurtEntity instanceof IMob iMob && iMob.isBossLevel() && source.getEntity() instanceof LivingEntity attacker) {
            ThreatMemoryCapability.IThreatMemoryCapability hurtMemoryCapability = CapabilityHandler.getCapability(hurtEntity, CapabilityHandler.THREATMEMORY_CAPABILITY);
            if (hurtMemoryCapability != null) hurtMemoryCapability.recordDamage(hurtEntity, attacker, event.getNewDamage());
        }

        AttributeInstance attribute = hurtEntity.getAttribute(AttributeInit.CRIT_CHANCE);
        Entity attacker = source.getEntity();
        if (attribute != null && attacker != null) {
            double chance = attribute.getValue() - 1D;
            if (chance > 0 && hurtEntity.getRandom().nextFloat() <= chance) {
                float damage = event.getNewDamage();
                damage *= 1.5F;
                event.setNewDamage(damage);
                hurtEntity.level().playSound(null, hurtEntity.getX(), hurtEntity.getY(), hurtEntity.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, hurtEntity.getSoundSource(), 1.0F, 1.0F);
                if (hurtEntity.level() instanceof ServerLevel serverLevel) {
                    serverLevel.getChunkSource().sendToTrackingPlayersAndSelf(attacker, new ClientboundAnimatePacket(hurtEntity, 4));
                }
            }
        }

        if (hurtEntity instanceof Player player) {
            Ability<?> ability = AbilityHandler.INSTANCE.getAbility(player, AbilityHandler.SOUL_SUMMON_NECKLACE_ABILITY);
            if (ability instanceof SoulSummonNecklaceAbility summonNecklaceAbility) {
                summonNecklaceAbility.hurt(player, source, event.getNewDamage());
            }
        }

        if (source.is(DamageTypeTags.IS_FIRE)) tryTriggerOverloadExplosion(hurtEntity);

        if (source.getEntity() instanceof Player player) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem.is(ItemInit.CHAINSWORD.get())) {
                Ability<?> ability = AbilityHandler.INSTANCE.getAbility(player, AbilityHandler.CHAINSWORD_COMBO_ABILITY);
                if (ability instanceof ChainswordComboAbility chainswordAbility) {
                    UUID primaryUUID = chainswordAbility.getPrimary();
                    int primaryTick = chainswordAbility.getPrimaryTick();
                    boolean isPrimary = primaryUUID != null && primaryTick == player.tickCount && hurtEntity.getUUID().equals(primaryUUID);
                    if (isPrimary) {
                        chainswordAbility.setPrimaryTick(0);
                        chainswordAbility.setPrimary(null);
                    }
                    boolean shouldUpdate = player.getAttackStrengthScale(0.5F) >= 1 && isPrimary;
                    chainswordAbility.onAttack(event.getEntity(), shouldUpdate);
                    int comboCount = chainswordAbility.getComboCount();
                    if (shouldUpdate && comboCount > 0) {
                        if (player.level() instanceof ServerLevel serverLevel) {
                            Vec3 lookVec = player.getLookAngle();
                            Vec3 eyePos = player.getEyePosition(1.0F);
                            Vec3 endPos = eyePos.add(lookVec.scale(player.entityInteractionRange()));
                            Optional<Vec3> hit = hurtEntity.getBoundingBox().clip(eyePos, endPos);
                            Vec3 hitPos;
                            if (hit.isPresent()) {
                                hitPos = hit.get();
                            } else {
                                double radius = hurtEntity.getBbWidth() / 2;
                                Vec3 toPlayer = player.position().subtract(hurtEntity.position()).normalize();
                                hitPos = hurtEntity.position()
                                        .add(0, hurtEntity.getBbHeight() / 2, 0)
                                        .add(toPlayer.scale(radius + 0.2));
                            }
                            double quadSize = 1 + Mth.clamp(hurtEntity.getBbWidth() * 0.1F, 0.1F, 0.5F) * (comboCount - 1);
                            serverLevel.sendParticles(ParticleInit.HIT_CUT.get(), hitPos.x, hitPos.y, hitPos.z, 0, 1, 1, 1, quadSize);
                            hurtEntity.playSound(SoundInit.CHAINSWORD_HIT_CUT.get(), 0.5F, 0.9F + (comboCount - 1) * 0.04F);
                        }
                    }
                    float multiplier = chainswordAbility.getExtraDamageMultiplier();
                    event.setNewDamage(event.getNewDamage() * multiplier);
                }
            }
        }
    }

    // 实体治疗时
    @SubscribeEvent
    public void onLivingEntityHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance instance = entity.getEffect(EffectInit.ERODE_EFFECT);
        if (instance != null) {
            float newAmount = Mth.clamp(1F - (instance.getAmplifier() + 1) * 0.1F, 0F, 1F);
            event.setAmount(event.getAmount() * newAmount);
        }
    }

    // 实体呼吸事件
    @SubscribeEvent
    public void onLivingEntityBreathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(EffectInit.FRENZY_EFFECT)) {
            event.setCanBreathe(true);
        }
    }

    // 当弹射物触及到物体时
    @SubscribeEvent
    public void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (event.getRayTraceResult() instanceof EntityHitResult hitResult) {
            if (projectile instanceof EntityBloodBall bloodBall && !bloodBall.isHeal() && hitResult.getEntity() instanceof EntityCorpseWarlock) {
                event.setCanceled(true);
            }
            if (projectile instanceof AbstractArrow arrow) {
                if (arrow.getPierceLevel() == 0 && !arrow.fireImmune() && !arrow.isOnFire() && hitResult.getEntity() instanceof EntityImmortalExecutioner) {
                    arrow.igniteForSeconds(100);
                }
                if (arrow.getOwner() instanceof EntityAbsImmortal immortal1 && hitResult.getEntity() instanceof EntityAbsImmortal immortal2 && immortal1.isAlliedTo(immortal2)) {
                    event.setCanceled(true);
                }
            }
        }
    }

    private static float calculateThreatDamage(ItemStack stack, Player player) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            float i = food.nutrition() + food.saturation();
            Consumable consumable = stack.get(DataComponents.CONSUMABLE);
            if (consumable != null && !consumable.onConsumeEffects().isEmpty()) i *= 1.5F;
            return i;
        }
        if (stack.getItem() instanceof PotionItem) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents != null && contents.hasEffects()) {
                return 15F;
            }
        }
        return 0F;
    }

    private static void updateGuardianCoreStack(Player player) {
        Ability<?> ability = AbilityHandler.INSTANCE.getAbility(player, AbilityHandler.GUARDIAN_LASER_ABILITY);
        ItemStack itemStack = player.getUseItem();
        if (ability != null) {
            if (!ability.isUsing()) {
                for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                    if (stack.is(ItemInit.GUARDIAN_CORE.get()))
                        stack.setDamageValue(Math.max(stack.getDamageValue() - 1, 0));
                }
                ItemStack offhandStack = player.getOffhandItem();
                if (offhandStack.is(ItemInit.GUARDIAN_CORE.get())) {
                    offhandStack.setDamageValue(Math.max(offhandStack.getDamageValue() - 1, 0));
                }
            } else if (itemStack.is(ItemInit.GUARDIAN_CORE.get())) {
                if (itemStack.getDamageValue() + 1 < itemStack.getMaxDamage()) {
                    itemStack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
                } else {
                    ability.end();
                }
            } else {
                ability.end();
            }
        }
    }

    private static boolean doCapabilityEffect(MobEffectInstance effectInstance, LivingEntity entity, boolean added, boolean remove) {
        Supplier<? extends AttachmentType<?>> capability = null;
        boolean shouldCancel = false;
        Holder<MobEffect> effect = effectInstance.getEffect();
        if (effect.equals(EffectInit.STUN_EFFECT)) {
            capability = CapabilityHandler.STUN_CAPABILITY;
        } else if (effect.equals(EffectInit.FRENZY_EFFECT)) {
            shouldCancel = remove;
            capability = CapabilityHandler.FRENZY_CAPABILITY;
        } else if (effect.equals(EffectInit.ELECTRIFIED_EFFECT)) {
            capability = CapabilityHandler.ELECTRICITY_CAPABILITY;
        }
        if (shouldCancel) return true;
        if (capability != null) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new ICapabilityMessage(entity, added, capability));
            if (CapabilityHandler.getCapability(entity, capability) instanceof GeneralCapability iCapability) {
                if (added) iCapability.onStart(entity);
                else iCapability.onEnd(entity);
            }
        }
        return false;
    }

    private static void tryTriggerOverloadExplosion(LivingEntity entity) {
        float baseDamage = ModConfigHandler.COMMON.potions.electrifiedConfig1.get().floatValue();
        if (baseDamage > 0F && entity.removeEffect(EffectInit.ELECTRIFIED_EFFECT)) {
            double radians = Math.toRadians(entity.getYRot() + 90);
            EntityOverloadExplode.explode(entity.level(), entity.position().add(Math.cos(radians), entity.getBbHeight() * 0.3, Math.sin(radians)), entity, 2F, baseDamage);
            entity.clearFire();
        }
    }
}
