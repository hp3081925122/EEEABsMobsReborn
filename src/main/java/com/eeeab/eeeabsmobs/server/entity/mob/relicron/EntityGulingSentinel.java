package com.eeeab.eeeabsmobs.server.entity.mob.relicron;

import com.eeeab.animate.server.ai.AnimationAI;
import com.eeeab.animate.server.ai.animation.AnimationActivate;
import com.eeeab.animate.server.ai.animation.AnimationDeactivate;
import com.eeeab.animate.server.ai.animation.AnimationDie;
import com.eeeab.animate.server.ai.animation.AnimationHurt;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.animate.server.handler.AnimationHandler;
import com.eeeab.eeeabsmobs.client.particle.lib.AdvancedParticleBase;
import com.eeeab.eeeabsmobs.client.particle.lib.AnimData;
import com.eeeab.eeeabsmobs.client.particle.lib.component.ParticleComponent;
import com.eeeab.eeeabsmobs.server.entity.EEEABMobLibrary;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityGuardianLaser;
import com.eeeab.eeeabsmobs.server.entity.mob.CrackinessEntity;
import com.eeeab.eeeabsmobs.server.entity.util.ModEntityUtils;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.init.ParticleInit;
import com.eeeab.eeeabsmobs.server.init.SoundInit;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class EntityGulingSentinel extends AbstractRelicron implements CrackinessEntity<EntityGulingSentinel> {
    public static final Animation DIE_ANIMATION = Animation.create(20);
    public static final Animation HURT_ANIMATION = Animation.create(3);
    public static final Animation ACTIVE_ANIMATION = Animation.create(20);
    public static final Animation DEACTIVATE_ANIMATION = Animation.create(20);
    public static final Animation SHOOT_LASER_ANIMATION = Animation.create(50);
    private static final Animation[] ANIMATIONS = new Animation[]{
            DIE_ANIMATION,
            HURT_ANIMATION,
            ACTIVE_ANIMATION,
            DEACTIVATE_ANIMATION,
            SHOOT_LASER_ANIMATION
    };
    private int attackTick;
    private int deactivateTick;
    private static final EntityDimensions DEACTIVATE_SIZE = EntityDimensions.scalable(1.0F, 1.0F);

    public EntityGulingSentinel(EntityType<? extends EEEABMobLibrary> type, Level level) {
        super(type, level);
        this.active = false;
    }

    @Override
    protected int decreaseAirSupply(int air) {
        // 机械造物不会溺水消耗氧气
        return air;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource damageSource) {
        // 悬浮机械体免疫摔落伤害
        return false;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions base = this.isActive() ? super.getDefaultDimensions(pose) : DEACTIVATE_SIZE;
        return base.withEyeHeight(base.height() * 0.75F);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        // 免疫蜘蛛网减速阻塞
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, motionMultiplier);
        }
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new NoneRotationControl(this);
    }

    @Override
    public boolean canBeCollidedWith() {
        return this.isAlive() && !this.isActive();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected AABB makeBoundingBox() {
        return this.isActive() ? super.makeBoundingBox() : DEACTIVATE_SIZE.makeBoundingBox(this.position());
    }

    @Override
    protected ModConfigHandler.AttributeConfig getAttributeConfig() {
        return ModConfigHandler.COMMON.mobs.relicrons.gulingSentinel.combatConfig;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this, AbstractRelicron.class)).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6D) {
            @Override
            public boolean canUse() {
                return super.canUse() && EntityGulingSentinel.this.isActive();
            }
        });
    }

    @Override
    protected void registerCustomGoals() {
        super.registerCustomGoals();
        this.goalSelector.addGoal(1, new AnimationActivate<>(this, ACTIVE_ANIMATION));
        this.goalSelector.addGoal(1, new AnimationDeactivate<>(this, DEACTIVATE_ANIMATION));
        this.goalSelector.addGoal(1, new AnimationDie<>(this));
        this.goalSelector.addGoal(1, new AnimationHurt<>(this, false));
        this.goalSelector.addGoal(1, new AnimationAI<>(this) {
            @Override
            protected boolean test(Animation animation) {
                return animation == SHOOT_LASER_ANIMATION;
            }

            @Override
            public void tick() {
                LivingEntity entityTarget = this.entity.getTarget();
                this.entity.setDeltaMovement(0, this.entity.onGround() ? 0 : this.entity.getDeltaMovement().y, 0);
                int tick = this.entity.getAnimationTick();
                if (entityTarget != null) {
                    if (tick < 40) {
                        this.entity.lookAt(entityTarget, 360F, 180F);
                        this.entity.getLookControl().setLookAt(entityTarget, 360F, 180F);
                        this.entity.setYRot(this.entity.yBodyRot);
                    } else {
                        this.entity.setYRot(this.entity.yRotO);
                    }
                }
                if (tick == 5) {
                    double px = this.entity.getX();
                    double py = this.entity.getY() + 1.4;
                    double pz = this.entity.getZ();
                    EntityGuardianLaser laser = new EntityGuardianLaser(this.entity.level(), this.entity, px, py, pz, 5);
                    this.entity.level().addFreshEntity(laser);
                    this.entity.level().broadcastEntityEvent(this.entity, (byte) 7);
                } else if (tick == 28) {
                    this.entity.playSound(SoundInit.GS_ELECTROMAGNETIC.get(), 0.5F, this.entity.getVoicePitch());
                }
            }
        });
        this.goalSelector.addGoal(7, new GSLookAtTargetGoal(this));
    }

    @Override
    protected void updateActivationState() {
        // 保留古陵哨兵独立的唤醒距离、休眠倒计时、摩擦音效与脱战回血开关
        if (this.getTarget() != null && !this.getTarget().isAlive()) {
            this.setTarget(null);
        }
        if (this.getTarget() == null) {
            this.yHeadRot = this.getYRot();
        }
        if (!this.isActive()) {
            if (ModConfigHandler.COMMON.mobs.relicrons.gulingSentinel.enableNonCombatHeal.get()) {
                this.heal(0.5F);
            }
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            this.yHeadRot = this.yBodyRot = this.getYRot();
        }
        if (this.isAlwaysActive()) {
            this.setActive(true);
            this.active = true;
            this.deactivateTick = 0;
        } else if (this.isNoAnimation()) {
            if (!this.isActive() && this.getTarget() != null && this.targetDistance <= 8) {
                this.playSound(SoundInit.GSH_FRICTION.get());
                this.playAnimation(ACTIVE_ANIMATION);
                this.setActive(true);
            }
            if (this.isActive() && this.getTarget() == null && this.deactivateTick >= 200) {
                this.playSound(SoundInit.GSH_FRICTION.get());
                this.playAnimation(DEACTIVATE_ANIMATION);
                this.setActive(false);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        AnimationHandler.INSTANCE.updateAnimations(this);
        if (!this.level().isClientSide) {
            if (!this.isNoAi() && this.isActive() && this.isNoAnimation() && this.getTarget() != null) {
                if (this.targetDistance <= 8) {
                    this.getNavigation().stop();
                } else {
                    this.getNavigation().moveTo(this.getTarget(), 1D);
                }
                if (this.attackTick <= 0) {
                    this.playAnimation(SHOOT_LASER_ANIMATION);
                    this.attackTick = 100 + this.random.nextInt(this.level().getDifficulty() == Difficulty.HARD ? 20 : 100);
                    this.getNavigation().stop();
                }
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 vec3 = this.getDeltaMovement();
        if (!this.onGround() && vec3.y < 0.0D) {
            this.setDeltaMovement(vec3.multiply(1.0D, 0.75D, 1.0D));
        }
        if (!this.level().isClientSide) {
            if (this.attackTick > 0) {
                this.attackTick--;
            }
            if (this.isActive() && !this.isAlwaysActive()) {
                if (this.getTarget() == null) {
                    this.deactivateTick++;
                } else if (this.deactivateTick > 0) {
                    this.deactivateTick = 0;
                }
            }
        }
    }

    @Override
    protected boolean isInvulnerableWhenInactive() {
        // 未激活状态下仅在 hurt 中免疫弹射物，允许近战打醒或破坏
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (this.level().isClientSide) {
            return false;
        }
        if (source.getEntity() != null && this.isAlliedTo(source.getEntity())) {
            return false;
        }
        boolean projectileFlag = ModEntityUtils.isProjectileSource(source);
        if (!this.isActive() && projectileFlag) {
            return false;
        }
        if ((!this.active || this.getTarget() == null) && source.getEntity() instanceof LivingEntity attacker
                && !(attacker instanceof Player player && player.isCreative() || this.level().getDifficulty() == Difficulty.PEACEFUL)
                && !this.isAlliedTo(attacker)) {
            this.setLastHurtByMob(attacker);
        }
        Entity entity = source.getDirectEntity();
        if (entity instanceof LivingEntity livingEntity) {
            if (this.getAnimation() != this.getHurtAnimation() && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS) && !source.is(DamageTypes.THORNS)) {
                livingEntity.hurt(this.damageSources().thorns(this), damage * 0.2F);
            }
            Item item = livingEntity.getMainHandItem().getItem();
            if (item instanceof PickaxeItem) {
                damage *= 1.5F;
            }
        }
        if (projectileFlag) {
            damage *= 0.5F;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            damage *= 0.5F;
        }
        return super.hurt(source, damage);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 7) {
            AdvancedParticleBase.spawnParticle(level(), ParticleInit.GLOW.get(), this.getX(), this.getY(), this.getZ(), 0, 0, 0, true, 0, 0, 0, 0, 14, 0.56, 0.78, 0.86, 1, 1, 28, true, true, false, new ParticleComponent[]{
                    new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.ALPHA, new AnimData.KeyTrack(
                            new float[]{0.0f, 0.6f, 0.6f, 0.0f},
                            new float[]{0f, 0.3f, 0.8f, 1f}
                    ), false),
                    new ParticleComponent.PinLocationWithEntity(this, new Vec3(0, this.getBbHeight() * 0.75, 0))
            });
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
        this.yBodyRotO = 0.0F;
        this.yBodyRot = 0.0F;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance instance, MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        this.setYRot(0.0F);
        this.yHeadRot = this.getYRot();
        this.setOldPosAndRot();
        return super.finalizeSpawn(level, instance, spawnType, groupData);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.yBodyRot = 0.0F;
        this.yBodyRotO = 0.0F;
    }

    @Override
    public void setActive(boolean isActive) {
        super.setActive(isActive);
        this.deactivateTick = 0;
        this.refreshDimensions();
    }

    @Override
    public Animation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public Animation getDeathAnimation() {
        return DIE_ANIMATION;
    }

    @Override
    public Animation getHurtAnimation() {
        return HURT_ANIMATION;
    }

    @Override
    protected Animation getActiveAnimation() {
        return ACTIVE_ANIMATION;
    }

    @Override
    protected Animation getDeactivateAnimation() {
        return DEACTIVATE_ANIMATION;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundInit.GS_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundInit.GS_DEATH.get();
    }

    @Override
    public boolean isGlow() {
        return this.isActive() && this.isAlive();
    }

    public static AttributeSupplier.Builder setAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 18.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.STEP_HEIGHT, 1.5D);
    }

    private static class NoneRotationControl extends BodyRotationControl {
        public NoneRotationControl(Mob mob) {
            super(mob);
        }

        @Override
        public void clientTick() {
        }
    }

    private static class GSLookAtTargetGoal extends Goal {
        private final EntityGulingSentinel entity;

        public GSLookAtTargetGoal(EntityGulingSentinel entity) {
            this.entity = entity;
            this.setFlags(EnumSet.of(Flag.LOOK, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.entity.getTarget();
            return this.entity.isActive() && target != null && target.isAlive() && this.entity.getSensing().hasLineOfSight(target);
        }

        @Override
        public void tick() {
            LivingEntity target = this.entity.getTarget();
            if (target != null && target.isAlive() && this.entity.getSensing().hasLineOfSight(target)) {
                this.entity.getLookControl().setLookAt(target, 30F, 30F);
            }
        }
    }
}
