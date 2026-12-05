package com.eeeab.eeeabsmobs.server.entity;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.client.sound.BossMusic;
import com.eeeab.eeeabsmobs.server.capability.StunCapability;
import com.eeeab.eeeabsmobs.server.capability.ThreatMemoryCapability;
import com.eeeab.eeeabsmobs.server.entity.mob.IMob;
import com.eeeab.eeeabsmobs.server.entity.util.ModEntityUtils;
import com.eeeab.eeeabsmobs.server.handler.CapabilityHandler;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.init.EffectInit;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * <b>EEEABMobEntity</b><br/>
 */
public abstract class EEEABMobEntity extends PathfinderMob implements IMob {
    private static final Identifier HEALTH_MODIFIER_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "config_health_multiplier");
    private static final Identifier ATTACK_MODIFIER_ID = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "config_attack_multiplier");
    private static final String TAG_CONFIG_APPLIED = "eeeabsmobs_config_applied";
    private static final byte MAKE_POOF_ID = 60;
    private static final byte PLAY_BOSS_MUSIC_ID = 77;
    private static final byte STOP_BOSS_MUSIC_ID = 78;
    private boolean configAttributesApplied;
    private long lastHurtTime = -1;
    public float targetDistance = -1;// 与实体距离
    public float targetAngle = -1;// 目标与实体之间的角度
    public int frame;
    public int killDataRecentlyHit;
    public boolean active;
    public boolean dropAfterDeathAnim = true;// 死亡掉落动画
    public @Nullable EntityReference<Player> killDataAttackingPlayer;
    public LivingEntity blockEntity = null;
    private int destroyBlocksTick;
    public DamageSource lastDamageSource;// 受到的伤害源
    private DamageSource killDataCause;// 死亡的伤害源
    private final ModBossInfoServer bossInfo = new ModBossInfoServer(this);

    public EEEABMobEntity(EntityType<? extends EEEABMobEntity> type, Level level) {
        super(type, level);
        this.xpReward = this.getMobLevel().getXp();
    }

    /**
     * 仅在实体首次生效时按配置倍率应用一次生命与攻击力修改，写入 NBT 标记后再次加载不再覆盖
     */
    protected void applyConfigAttributesOnce() {
        if (this.configAttributesApplied || this.level().isClientSide()) {
            return;
        }
        this.configAttributesApplied = true;
        ModConfigHandler.AttributeConfig config = this.getAttributeConfig();
        if (config != null) {
            AttributeInstance healthAttribute = this.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttribute != null && !healthAttribute.hasModifier(HEALTH_MODIFIER_ID)) {
                double finalValue = healthAttribute.getBaseValue() * config.healthMultiplier.get() - healthAttribute.getBaseValue();
                if (finalValue != 0.0D) {
                    healthAttribute.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, finalValue, AttributeModifier.Operation.ADD_VALUE));
                    this.setHealth(this.getMaxHealth());
                }
            }
            AttributeInstance attackAttribute = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attackAttribute != null && !attackAttribute.hasModifier(ATTACK_MODIFIER_ID)) {
                double finalValue = attackAttribute.getBaseValue() * config.attackMultiplier.get() - attackAttribute.getBaseValue();
                if (finalValue != 0.0D) {
                    attackAttribute.addPermanentModifier(new AttributeModifier(ATTACK_MODIFIER_ID, finalValue, AttributeModifier.Operation.ADD_VALUE));
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean(TAG_CONFIG_APPLIED, this.configAttributesApplied);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.configAttributesApplied = input.getBooleanOr(TAG_CONFIG_APPLIED, false);
    }

    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
            this.discard();
            return;
        }
        super.checkDespawn();
    }

    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        return (!isBossLevel() || ModEntityUtils.isBeneficial(effectInstance.getEffect())) && super.canBeAffected(effectInstance);
    }

    @Override
    public void tick() {
        super.tick();
        frame++;
        LivingEntity target = getTarget();
        if (target != null) {
            targetDistance = distanceTo(target) - target.getBbWidth() / 2F;
            targetAngle = (float) getAngleBetweenEntities(this, target);
            if (!target.isAlive()) setTarget(null);
        }
        if (!this.level().isClientSide()) {
            if (!this.configAttributesApplied) {
                this.applyConfigAttributesOnce();
            }
            if (this.hasBossMusic()) {
                if (this.canPlayMusic()) {
                    this.level().broadcastEntityEvent(this, PLAY_BOSS_MUSIC_ID);
                } else {
                    this.level().broadcastEntityEvent(this, STOP_BOSS_MUSIC_ID);
                }
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossInfo.setVisible(canLoadBossBar());
        if (tickCount % 4 == 0) bossInfo.update();
        if (this.destroyBlocksTick > 0) {
            --this.destroyBlocksTick;
            if (this.destroyBlocksTick == 0 && this.canDestroyBlocksWhenHurt()) {
                int width = Math.round(this.getBbWidth());
                int height = (int) Math.ceil(this.getBbHeight());
                ModEntityUtils.breakBlocksInRect(this.level(), this, -1F, width, height, width, 0, 0, true);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int currentTick = this.tickCount;
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            ModConfigHandler.BossConfig config = this.getBossConfig();
            if (config != null) {
                Entity entity = source.getEntity();
                if (entity != null && checkAttackDistance(source, config.canDamageDist.get() * config.canDamageDist.get(), entity)) {
                    return false;
                }
                if (!source.is(ModTagKey.BYPASSES_DAMAGE_CAP)) {
                    float maxDamageCap = config.damageCap.get().floatValue();
                    if (maxDamageCap != 0) amount = Math.min(amount, maxDamageCap * this.getVulnMultiplier());
                }
                if (!source.is(ModTagKey.BYPASSES_HURT_REDUCTION)) {
                    long interval = currentTick - this.lastHurtTime;
                    float damageReductDur = config.damageReductDur.get().floatValue() * 20F;
                    if (damageReductDur > 0) {
                        float reduction = (float) Math.sqrt(1F - Mth.clamp(interval / damageReductDur, 0F, 1F));
                        amount *= (1 - reduction);
                    }
                }
            }
        }
        if (this.destroyBlocksTick <= 0) {
            this.destroyBlocksTick = 20;
        }
        boolean flag = super.hurtServer(level, source, amount);
        if (flag) this.lastHurtTime = currentTick;
        return flag;
    }

    /**
     * 1.21.1 兼容：保留原 1.20.1 近战攻击距离平方计算，供动画近战 AI 与子类自定义近战范围复用
     */
    public double getMeleeAttackRangeSqr(LivingEntity target) {
        return this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + target.getBbWidth();
    }

    protected boolean checkAttackDistance(DamageSource source, double distSqr, Entity entity) {
        return (ModEntityUtils.isProjectileSource(source) || !source.isDirect()) && this.distanceToSqr(entity) >= distSqr;
    }

    @Override
    protected final void tickDeath() {
        this.dying();
        ++this.deathTime;
        int deathDuration = getDeathDuration();
        if (this.deathTime >= deathDuration && this.level() instanceof ServerLevel serverLevel) {
            lastHurtByPlayer = killDataAttackingPlayer;
            lastHurtByPlayerMemoryTime = killDataRecentlyHit;
            if (dropAfterDeathAnim && killDataCause != null) {
                this.dropAllDeathLoot(serverLevel, killDataCause);
            }
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        if (!dropAfterDeathAnim || deathTime > 0) {
            super.dropAllDeathLoot(level, source);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.dead) {
            killDataCause = source;
            killDataRecentlyHit = this.lastHurtByPlayerMemoryTime;
            killDataAttackingPlayer = lastHurtByPlayer;
        }
        super.die(source);
        if (!this.isRemoved()) {
            bossInfo.update();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy()) {
            ThreatMemoryCapability.IThreatMemoryCapability capability = CapabilityHandler.getCapability(this, CapabilityHandler.THREATMEMORY_CAPABILITY);
            if (capability != null) {
                capability.clear();
            }
        }
        super.remove(reason);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        return doHurtTarget(entity, 1.0F, 1.0F);
    }

    public boolean doHurtTarget(Entity entity) {
        return doHurtTarget(entity, 1.0F, 1.0F);
    }

    public boolean doHurtTarget(Entity entity, float damageMultiplier, float knockBackMultiplier) {
        return doHurtTarget(entity, damageMultiplier, knockBackMultiplier, false);
    }

    public boolean doHurtTarget(Entity entity, float damageMultiplier, float knockBackMultiplier, boolean canDisableShield) {
        return doHurtTarget(this.damageSources().mobAttack(this), entity, damageMultiplier, knockBackMultiplier, canDisableShield ? 100 : 0);
    }

    // 基于原版 Mob.doHurtTarget 适配 26.1.2 附魔与击退体系
    public boolean doHurtTarget(DamageSource damageSource, Entity entity, float damageMultiplier, float knockBackMultiplier, int disableShieldTime) {
        float f = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * damageMultiplier;
        if (this.level() instanceof ServerLevel serverLevel) {
            f = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, damageSource, f);
        }
        if (entity instanceof LivingEntity livingEntity) {
            f += getDamageAmountByTargetHealthPct(livingEntity);
        }

        boolean flag = entity.hurtOrSimulate(damageSource, f);
        if (flag) {
            float f1 = this.getKnockback(entity, damageSource) * knockBackMultiplier;
            if (f1 > 0.0F && entity instanceof LivingEntity livingEntity) {
                livingEntity.knockback(f1 * 0.5F, Mth.sin(this.getYRot() * ((float) Math.PI / 180F)), -Mth.cos(this.getYRot() * ((float) Math.PI / 180F)), damageSource, f);
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
            }

            if (entity instanceof Player player) {
                this.maybeDisableShield(player, this.getMainHandItem(), player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY);
            }

            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
            }
            this.setLastHurtMob(entity);
        } else if (disableShieldTime > 0 && entity instanceof Player player && player.isBlocking()) {
            player.getCooldowns().addCooldown(player.getUseItem(), disableShieldTime);
            player.stopUsingItem();
            player.level().broadcastEntityEvent(player, (byte) 30);
        }
        return flag;
    }

    private void maybeDisableShield(Player player, ItemStack mobItemStack, ItemStack playerItemStack) {
        if (!mobItemStack.isEmpty() && !playerItemStack.isEmpty() && mobItemStack.getItem() instanceof AxeItem && playerItemStack.is(Items.SHIELD)) {
            int efficiency = this.level().registryAccess().lookup(Registries.ENCHANTMENT)
                    .flatMap(reg -> reg.get(Enchantments.EFFICIENCY))
                    .map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, this))
                    .orElse(0);
            float f = 0.25F + (float) efficiency * 0.05F;
            if (this.random.nextFloat() < f) {
                player.getCooldowns().addCooldown(playerItemStack, 100);
                this.level().broadcastEntityEvent(player, (byte) 30);
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PLAY_BOSS_MUSIC_ID) {
            EEEABMobs.PROXY.playBossMusic(this);
        } else if (id == STOP_BOSS_MUSIC_ID) {
            EEEABMobs.PROXY.stopBossMusic(this);
        } else if (id == MAKE_POOF_ID) {
            makePoofParticles();
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void makePoofParticles() {
        for (int i = 0; i < 20; ++i) {
            double d0 = this.random.nextGaussian() * 0.02D;
            double d1 = this.random.nextGaussian() * 0.02D;
            double d2 = this.random.nextGaussian() * 0.02D;
            this.level().addParticle(ParticleTypes.POOF, this.getRandomX(1.0D), this.getRandomY(), this.getRandomZ(1.0D), d0, d1, d2);
        }
    }

    @Override
    protected void registerGoals() {
        this.registerCustomGoals();
    }

    protected void registerCustomGoals() {
    }

    protected boolean canBePushedByEntity(Entity entity) {
        return true;
    }

    @Override
    public void push(Entity entityIn) {
        if (!this.isSleeping()) {
            if (!this.isPassengerOfSameVehicle(entityIn)) {
                if (!entityIn.noPhysics && !this.noPhysics) {
                    double d0 = entityIn.getX() - this.getX();
                    double d1 = entityIn.getZ() - this.getZ();
                    double d2 = Mth.absMax(d0, d1);
                    if (d2 >= (double) 0.01F) {
                        d2 = Math.sqrt(d2);
                        d0 = d0 / d2;
                        d1 = d1 / d2;
                        double d3 = 1.0D / d2;
                        if (d3 > 1.0D) {
                            d3 = 1.0D;
                        }

                        d0 = d0 * d3;
                        d1 = d1 * d3;
                        d0 = d0 * (double) 0.05F;
                        d1 = d1 * (double) 0.05F;
                        if (!this.isVehicle()) {
                            if (canBePushedByEntity(entityIn)) {
                                this.push(-d0, 0.0D, -d1);
                            }
                        }

                        if (!entityIn.isVehicle()) {
                            entityIn.push(d0, 0.0D, d1);
                        }
                    }

                }
            }
        }
    }

    @Override
    public SoundSource getSoundSource() {
        //如果实现了Enemy接口，则声音源为怪物类型
        return this instanceof Enemy ? SoundSource.HOSTILE : super.getSoundSource();
    }

    public List<LivingEntity> getNearByLivingEntities(double range) {
        return this.getNearByEntities(LivingEntity.class, range, range, range, range);
    }

    public List<LivingEntity> getNearByLivingEntities(double rangeX, double height, double rangeZ, double radius) {
        return this.getNearByEntities(LivingEntity.class, rangeX, height, rangeZ, radius);
    }

    /**
     * @return 获取特定范围所有实体
     */
    public <T extends Entity> List<T> getNearByEntities(Class<T> entityClass, double x, double y, double z, double radius) {
        return level().getEntitiesOfClass(entityClass, getBoundingBox().inflate(x, y, z), target -> target != this &&
                distanceTo(target) <= radius + target.getBbWidth() / 2f && !isAlliedTo(target));
    }

    public void rangeAttack(double rangeX, double height, double rangeZ, double radius, @Nullable Consumer<LivingEntity> hitMethodProvider) {
        rangeAttack(rangeX, height, rangeZ, radius, 180F, 180F, hitMethodProvider);
    }

    public void rangeAttack(double rangeX, double height, double rangeZ, double radius, float leftArc, float rightArc, @Nullable Consumer<LivingEntity> hitMethodProvider) {
        if (this.level().isClientSide()) return;
        float attackArc = leftArc + rightArc;
        for (LivingEntity hitEntity : getNearByEntities(LivingEntity.class, rangeX, height, rangeZ, radius)) {
            float entityRelativeAngle = ModEntityUtils.getTargetRelativeAngle(this, hitEntity.position());
            float entityHitDistance = (float) Math.sqrt((hitEntity.getZ() - this.getZ()) * (hitEntity.getZ() - this.getZ()) + (hitEntity.getX() - this.getX()) * (hitEntity.getX() - this.getX())) - hitEntity.getBbWidth() / 2F;
            boolean inAngle = (entityRelativeAngle >= -leftArc / 2F && entityRelativeAngle <= rightArc / 2F) || (entityRelativeAngle >= 360F - leftArc / 2F || entityRelativeAngle <= -360F + rightArc / 2F);
            if (entityHitDistance <= radius && (attackArc >= 360F || inAngle)) {
                if (hitMethodProvider != null) {
                    hitMethodProvider.accept(hitEntity);
                } else {
                    this.doHurtTarget(hitEntity);
                }
            }
        }
    }

    /**
     * @return 获取实体之间的角度
     */
    public double getAngleBetweenEntities(Entity attacker, Entity target) {
        return Math.atan2(target.getZ() - attacker.getZ(), target.getX() - attacker.getX()) * (180 / Math.PI) + 90;
    }

    /**
     * 推开其他实体
     */
    protected void pushEntitiesAway(float X, float Y, float Z, float radius) {
        List<LivingEntity> entityList = getNearByLivingEntities(X, Y, Z, radius);
        for (Entity entity : entityList) {
            if (!entity.noPhysics && entity.isPickable()) {
                double angle = (getAngleBetweenEntities(this, entity) + 90) * Math.PI / 180;
                entity.setDeltaMovement(-0.10 * Math.cos(angle), entity.getDeltaMovement().y, -0.10 * Math.sin(angle));
            }
        }
    }

    /**
     * @return 指定坐标添加弧度
     */
    public Vec3 circlePosition(Vec3 targetVec3, float radius, float speed, boolean direction, int circleFrame, float offset) {
        double theta = (direction ? 1 : -1) * circleFrame * 0.5 * speed / radius + offset;
        return targetVec3.add(radius * Math.cos(theta), 0, radius * Math.sin(theta));
    }

    /**
     * 使目标短暂失去行动力
     *
     * @param source   效果源自实体
     * @param target   目标实体
     * @param duration 持续时间(tick)
     * @param force    是否强制添加
     */
    public void stun(@Nullable LivingEntity source, LivingEntity target, int duration, boolean force) {
        if (target.isBlocking() || this.isAlliedTo(target) || target instanceof Player player && (player.isSpectator() || player.isCreative())) return;
        ModEntityUtils.addEffectStackingAmplifier(source, target, EffectInit.STUN_EFFECT, duration, 1, false, true, true, force);
    }

    /**
     * 以自身坐标为基础进行调整
     *
     * @param right     左右方向
     * @param frontBack 前后偏移
     * @param leftRight 侧面偏移
     * @param height    高度偏移
     */
    public Vec3 getPosOffset(boolean right, float frontBack, float leftRight, float height) {
        double yawRadians = Math.toRadians(this.yBodyRot + 90.0F);
        double pitchRadians = Math.toRadians(this.yBodyRot + (right ? 180 : 0));
        double x = this.getX() + frontBack * Math.cos(yawRadians) + (leftRight * Math.cos(pitchRadians));
        double y = this.getY() + height;
        double z = this.getZ() + frontBack * Math.sin(yawRadians) + (leftRight * Math.sin(pitchRadians));
        return new Vec3(x, y, z);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public boolean isStunned() {
        StunCapability.IStunCapability capability = CapabilityHandler.getCapability(this, CapabilityHandler.STUN_CAPABILITY);
        return capability != null && capability.flag();
    }

    protected void dying() {
    }

    protected float getVulnMultiplier() {
        return 1F;
    }

    protected int getDeathDuration() {
        return 20;
    }

    protected ModConfigHandler.AttributeConfig getAttributeConfig() {
        return null;
    }

    protected ModConfigHandler.BossConfig getBossConfig() {
        return null;
    }

    @Override
    public MobLevel getMobLevel() {
        return MobLevel.EASY;
    }

    protected boolean setDarkenScreen() {
        return false;
    }

    protected boolean canShowBossBar() {
        return true;
    }

    protected boolean canLoadBossBar() {
        return isBossLevel() && ModConfigHandler.COMMON.others.enableShowBossBars.get();
    }

    protected BossEvent.BossBarColor bossBarColor() {
        return BossEvent.BossBarColor.RED;
    }

    public float getHealthPercentage() {
        return this.getHealth() / this.getMaxHealth();
    }

    public boolean hasBossMusic() {
        return false;
    }

    public BossMusic getBossMusic() {
        return null;
    }

    protected boolean canPlayMusic() {
        if (isNoAi() || isSilent()) return false;
        if (getTarget() instanceof Player) return true;
        ThreatMemoryCapability.IThreatMemoryCapability capability = CapabilityHandler.getCapability(this, CapabilityHandler.THREATMEMORY_CAPABILITY);
        return capability != null && capability.isAnyPlayerInvolved();
    }

    public boolean canPlayerHearMusic(Player player) {
        return player != null
                && canAttack(player)
                && distanceTo(player) < 50 * 50;
    }
}
