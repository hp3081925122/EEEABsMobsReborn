package com.eeeab.eeeabsmobs.server.entity.mob.relicron;

import com.eeeab.animate.server.ai.AnimationAI;
import com.eeeab.animate.server.ai.AnimationMeleePlusAI;
import com.eeeab.animate.server.ai.AnimationSimpleAI;
import com.eeeab.animate.server.ai.animation.AnimationActivate;
import com.eeeab.animate.server.ai.animation.AnimationDeactivate;
import com.eeeab.animate.server.ai.animation.AnimationDie;
import com.eeeab.animate.server.ai.animation.AnimationRepel;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.animate.server.handler.AnimationHandler;
import com.eeeab.eeeabsmobs.client.ControlledAnimation;
import com.eeeab.eeeabsmobs.client.particle.ParticleDust;
import com.eeeab.eeeabsmobs.client.particle.util.ModParticleUtils;
import com.eeeab.eeeabsmobs.server.entity.EEEABMobLibrary;
import com.eeeab.eeeabsmobs.server.entity.ai.control.ModBodyRotationControl;
import com.eeeab.eeeabsmobs.server.entity.ai.goal.ModLookAtGoal;
import com.eeeab.eeeabsmobs.server.entity.ai.navigate.ModPathNavigateGround;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityCameraShake;
import com.eeeab.eeeabsmobs.server.entity.effect.EntityElectromagnetic;
import com.eeeab.eeeabsmobs.server.entity.effect.projectile.EntityPulsedGrenade;
import com.eeeab.eeeabsmobs.server.entity.util.ModEntityUtils;
import com.eeeab.eeeabsmobs.server.handler.ModConfigHandler;
import com.eeeab.eeeabsmobs.server.init.ItemInit;
import com.eeeab.eeeabsmobs.server.init.ParticleInit;
import com.eeeab.eeeabsmobs.server.init.SoundInit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntityGulingSentinelHeavy extends AbstractRelicron implements RangedAttackMob {
    public static final Animation DIE_ANIMATION = Animation.create(60);
    public static final Animation ACTIVE_ANIMATION = Animation.create(30);
    public static final Animation DEACTIVATE_ANIMATION = Animation.create(30);
    public static final Animation ATTACK_ANIMATION_LEFT = Animation.create(25);
    public static final Animation ATTACK_ANIMATION_RIGHT = Animation.create(25);
    public static final Animation SMASH_ATTACK_ANIMATION = Animation.create(30);
    public static final Animation RANGE_ATTACK_ANIMATION = Animation.create(100);
    public static final Animation RANGE_ATTACK_STOP_ANIMATION = Animation.create(10);
    public static final Animation ELECTROMAGNETIC_ANIMATION = Animation.create(100);
    private static final Animation[] ANIMATIONS = new Animation[]{
            DIE_ANIMATION,
            ACTIVE_ANIMATION,
            DEACTIVATE_ANIMATION,
            ATTACK_ANIMATION_LEFT,
            ATTACK_ANIMATION_RIGHT,
            SMASH_ATTACK_ANIMATION,
            RANGE_ATTACK_ANIMATION,
            RANGE_ATTACK_STOP_ANIMATION,
            ELECTROMAGNETIC_ANIMATION
    };
    private int deactivateTick;
    private int smashAttackTick;
    private int rangeAttackTick;
    private int electromagneticTick;
    public final ControlledAnimation glowControlled = new ControlledAnimation(10);
    public final ControlledAnimation hotControlled = new ControlledAnimation(20);
    public final ControlledAnimation electromagneticConControlled = new ControlledAnimation(20);
    private static final int SMASH_ATTACK_TICK = 370;
    private static final int ELECTROMAGNETIC_TICK = 350;
    private static final int RANGE_ATTACK_TICK = 400;
    public Vec3[] hand;

    public EntityGulingSentinelHeavy(EntityType<? extends EEEABMobLibrary> type, Level level) {
        super(type, level);
        this.active = false;
        this.dropAfterDeathAnim = false;
        this.setPathfindingMalus(PathType.UNPASSABLE_RAIL, 0.0F);
        if (this.level().isClientSide()) {
            // 索引 0 为左手，索引 1 为右手
            this.hand = new Vec3[]{new Vec3(0, 0, 0), new Vec3(0, 0, 0)};
        }
    }

    @Override
    public MobLevel getMobLevel() {
        return MobLevel.HARD;
    }

    @Override
    protected int decreaseAirSupply(int air) {
        // 机械造物不会溺水消耗氧气
        return air;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource damageSource) {
        // 重型机械体免疫摔落伤害
        return false;
    }

    @Override
    public boolean displayFireAnimation() {
        // 自身免疫火焰，不渲染着火特效
        return false;
    }

    @Override
    protected boolean canBePushedByEntity(Entity entity) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        // 免疫蜘蛛网减速阻塞
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, motionMultiplier);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return this.isAlive() && !this.isActive();
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions base = super.getDefaultDimensions(pose);
        return base.withEyeHeight(base.height() * 0.85F);
    }

    @Override
    @NotNull
    protected BodyRotationControl createBodyControl() {
        return new ModBodyRotationControl(this);
    }

    @Override
    @NotNull
    protected PathNavigation createNavigation(Level level) {
        return new ModPathNavigateGround(this, level);
    }

    @Override
    protected ModConfigHandler.AttributeConfig getAttributeConfig() {
        return ModConfigHandler.COMMON.mobs.relicrons.gulingSentinelHeavy.combatConfig;
    }

    /**
     * 按剩余生命百分比动态缩减技能冷却时间
     */
    private int getCoolingTimerUtil(int maxCooling, int minCooling, float healthPercentage) {
        float maximumCoolingPercentage = 1.0F - healthPercentage;
        float ratio = 1.0F - (this.getHealthPercentage() / 100.0F);
        if (ratio > maximumCoolingPercentage) {
            ratio = maximumCoolingPercentage;
        }
        return (int) (maxCooling - (ratio / maximumCoolingPercentage) * (maxCooling - minCooling));
    }

    @Override
    protected void onAnimationFinish(Animation animation) {
        if (!this.level().isClientSide()) {
            if (animation == SMASH_ATTACK_ANIMATION) {
                this.smashAttackTick = getCoolingTimerUtil(SMASH_ATTACK_TICK, SMASH_ATTACK_TICK - 50, 0.5F);
            } else if (animation == RANGE_ATTACK_ANIMATION) {
                this.rangeAttackTick = getCoolingTimerUtil(RANGE_ATTACK_TICK, RANGE_ATTACK_TICK - 50, 0.5F);
            } else if (animation == ELECTROMAGNETIC_ANIMATION) {
                this.electromagneticTick = getCoolingTimerUtil(ELECTROMAGNETIC_TICK, ELECTROMAGNETIC_TICK - 50, 0.5F);
            }
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, AbstractRelicron.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, false, null));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractGolem.class, 0, false, false, (golem, level) -> !(golem instanceof Shulker)));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return super.canUse() && EntityGulingSentinelHeavy.this.isActive();
            }
        });
        this.goalSelector.addGoal(6, new ModLookAtGoal(this, Mob.class, 6.0F));
        this.goalSelector.addGoal(7, new ModLookAtGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return super.canUse() && EntityGulingSentinelHeavy.this.isActive();
            }
        });
    }

    @Override
    protected void registerCustomGoals() {
        this.goalSelector.addGoal(1, new AnimationDie<>(this));
        this.goalSelector.addGoal(1, new AnimationActivate<>(this, ACTIVE_ANIMATION));
        this.goalSelector.addGoal(1, new AnimationDeactivate<>(this, DEACTIVATE_ANIMATION));
        this.goalSelector.addGoal(1, new GSHMeleeAttackGoal(this));
        this.goalSelector.addGoal(1, new GSHRangeAttackGoal(this));
        this.goalSelector.addGoal(1, new GSHElectromagneticAttackGoal(this));
        this.goalSelector.addGoal(1, new AnimationRepel<>(this, SMASH_ATTACK_ANIMATION, 7F, 18, 1.2F, 1.5F, true) {
            @Override
            public void tick() {
                this.entity.setDeltaMovement(0F, this.entity.onGround() && !this.entity.isNoGravity() ? -0.01F : this.entity.getDeltaMovement().y, 0F);
                LivingEntity target = this.entity.getTarget();
                if (target != null) {
                    if (this.entity.getAnimationTick() < 15) {
                        this.entity.getLookControl().setLookAt(target, 30F, 30F);
                    } else {
                        this.entity.setYRot(this.entity.yRotO);
                    }
                }
                super.tick();
            }

            @Override
            protected void onHit(LivingEntity entity) {
                if (!this.entity.hotControlled.isStop() && !this.entity.isAlliedTo(entity)) {
                    entity.igniteForSeconds(5);
                }
            }
        });
        this.goalSelector.addGoal(1, new AnimationSimpleAI<>(this, RANGE_ATTACK_STOP_ANIMATION));
        this.goalSelector.addGoal(2, new AnimationMeleePlusAI<>(this, 1.0, 20, ATTACK_ANIMATION_LEFT, ATTACK_ANIMATION_RIGHT));
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource damageSource) {
        Animation animation = this.getAnimation();
        return (!this.isActive() || animation == ACTIVE_ANIMATION || animation == DEACTIVATE_ANIMATION) || super.isInvulnerableTo(level, damageSource);
    }

    @Override
    protected void updateActivationState() {
        // 保留重型古陵哨兵独立的唤醒范围、休眠倒计时、摩擦音效与脱战回血开关
        if (this.getTarget() != null && !this.getTarget().isAlive()) {
            this.setTarget(null);
        }
        if (!this.isActive()) {
            if (ModConfigHandler.COMMON.mobs.relicrons.gulingSentinelHeavy.enableNonCombatHeal.get()) {
                this.heal(0.5F);
            }
            this.setDeltaMovement(0F, this.getDeltaMovement().y, 0F);
            this.yHeadRot = this.yBodyRot = this.getYRot();
        }
        if (this.isAlwaysActive()) {
            this.setActive(true);
            this.active = true;
            this.deactivateTick = 0;
        } else if (this.isNoAnimation()) {
            if (!this.isActive() && this.getTarget() != null && this.targetDistance <= 12) {
                this.playSound(SoundInit.GSH_FRICTION.get());
                this.playAnimation(ACTIVE_ANIMATION);
                this.setActive(true);
            }
            if (this.isActive() && this.isAlive() && this.getTarget() == null && this.deactivateTick >= 300) {
                this.playSound(SoundInit.GSH_FRICTION.get());
                this.playAnimation(DEACTIVATE_ANIMATION);
                this.setActive(false);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.glowControlled.updatePrevTimer();
        this.hotControlled.updatePrevTimer();
        AnimationHandler.INSTANCE.updateAnimations(this);
        if (!this.level().isClientSide()) {
            if (this.checkCanAttack() && this.smashAttackTick <= 0 && ((targetDistance <= 6.5F && ModEntityUtils.checkTargetComingCloser(this, this.getTarget())) || this.targetDistance < 6.0F)) {
                this.playAnimation(SMASH_ATTACK_ANIMATION);
            }
            if (this.checkCanAttack() && this.rangeAttackTick <= 0 && Math.pow(this.targetDistance, 2.0) > this.getMeleeAttackRangeSqr(this.getTarget()) + 5) {
                this.playAnimation(RANGE_ATTACK_ANIMATION);
            }
            if (this.checkCanAttack() && this.electromagneticTick <= 0 && (this.getHealthPercentage() <= 80 || this.tickCount > 1200) && this.targetDistance < 6.5F) {
                this.playAnimation(ELECTROMAGNETIC_ANIMATION);
            }
        }

        this.pushEntitiesAway(1.8F, getBbHeight(), 1.8F, 1.8F);

        int tick = this.getAnimationTick();
        if (this.getAnimation() == SMASH_ATTACK_ANIMATION) {
            if (tick == 1) {
                this.playSound(SoundInit.GSH_PRE_ATTACK.get(), 0.5F, this.getVoicePitch());
            } else if (tick == 18) {
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.25F, 1F + this.random.nextFloat() * 0.1F);
                BlockState block = this.level().getBlockState(new BlockPos(Mth.floor(this.getX()), Mth.floor(this.getY() - 0.2), Mth.floor(this.getZ())));
                ModParticleUtils.annularParticleOutburstOnGround(level(), new BlockParticleOption(ParticleTypes.BLOCK, block), this, 16, 8, 3, 0.5, 0, 0.1);
                if (!this.hotControlled.isStop()) {
                    ModParticleUtils.annularParticleOutburstOnGround(level(), ParticleTypes.SOUL_FIRE_FLAME, this, 6, 6, 2.5, 0.5, 0, 0.15);
                }
            }
        } else if (this.getAnimation() == RANGE_ATTACK_ANIMATION) {
            if (tick >= 20 && tick % 20 == 0) {
                this.hotControlled.increaseTimer(5);
            }
        } else if (this.getAnimation() == ATTACK_ANIMATION_LEFT || this.getAnimation() == ATTACK_ANIMATION_RIGHT) {
            if (tick == 9 || tick == 17) {
                this.playSound(SoundInit.GSH_ATTACK.get(), this.getSoundVolume(), this.getVoicePitch());
            }
        } else if (this.getAnimation() == DIE_ANIMATION) {
            if (tick <= 15) {
                LivingEntity target = this.getTarget();
                if (target != null) {
                    this.lookAt(target, 30F, 30F);
                    this.getLookControl().setLookAt(target, 30F, 30F);
                }
            } else {
                this.setYRot(this.yRotO);
            }
            if (tick == 37) {
                boolean hot = !this.hotControlled.isStop();
                EntityCameraShake.cameraShake(level(), position(), 15, 0.125F, 0, 10);
                if (this.level().isClientSide()) {
                    double radians = Math.toRadians(this.yBodyRot + 90);
                    float width = this.getBbWidth() / 2;
                    double x = getX() + width * Math.cos(radians);
                    double y = getY() + 0.1;
                    double z = getZ() + width * Math.sin(radians);
                    ParticleDust.DustData dustData = new ParticleDust.DustData(ParticleInit.DUST.get(), 0.24f, 0.24f, 0.24f, 40f, 25, ParticleDust.EnumDustBehavior.GROW, 0.96f);
                    ModParticleUtils.annularParticleOutburst(level(), 15, dustData, x, y, z, 0.5F, 0.1);
                    if (hot) {
                        ModParticleUtils.annularParticleOutburst(level(), 10, ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.2F, 0.2);
                    }
                }
            } else if (tick == 38) {
                this.rangeAttack(4.5, this.getBbHeight() * 0.6, 4.5, 4.5, 120F, 120F, hitEntity -> {
                    this.sentinelHurtTarget(hitEntity, 3F, true);
                    double ratioX = Math.sin(this.getYRot() * ((float) Math.PI / 180F));
                    double ratioZ = (-Math.cos(this.getYRot() * ((float) Math.PI / 180F)));
                    ModEntityUtils.forceKnockBack(this, hitEntity, 0.5F, ratioX, ratioZ, true);
                });
            }
        } else if (this.getAnimation() == ELECTROMAGNETIC_ANIMATION) {
            this.setDeltaMovement(0F, this.onGround() && !this.isNoGravity() ? -0.01F : this.getDeltaMovement().y, 0F);
            if (tick == 1) {
                this.playSound(SoundInit.GSH_PRE_ATTACK.get(), 0.75F, 0.5F);
            } else if (tick > 20 && tick < 90) {
                this.electromagneticConControlled.increaseTimer();
                if (tick == 42 || tick == 64 || tick == 86) {
                    this.playSound(SoundInit.GSH_ELECTROMAGNETIC.get(), 1F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                    this.electromagneticConControlled.decreaseTimer(10);
                }
            } else {
                this.electromagneticConControlled.decreaseTimer(2);
            }
        }

        if (this.isActive() && this.getDeltaMovement().horizontalDistanceSqr() > (double) 2.5000003E-7F && this.random.nextInt(5) == 0) {
            this.doWalkEffect(1);
        }
        if (this.isActive() && this.isAlive()) {
            if (this.level().isClientSide() && this.tickCount % 2 == 0 && this.random.nextInt(100) == 0) {
                this.level().addParticle(ParticleInit.GUARDIAN_SPARK.get(), this.getRandomX(1.5D), this.getY(0.5F), this.getRandomZ(1.5D), 0.0D, 0.07D, 0.0D);
            }
            if (this.level().isClientSide() && !this.hotControlled.isStop()) {
                if (this.hand != null && this.hand.length > 0) {
                    Vec3 left = this.hand[0];
                    Vec3 right = this.hand[1];
                    if (left != null && right != null) {
                        double d0 = this.random.nextGaussian() * 0.02D;
                        double d1 = this.random.nextGaussian() * 0.02D;
                        double d2 = this.random.nextGaussian() * 0.02D;
                        if (this.random.nextInt(100) == 0) {
                            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, left.x, left.y, left.z, d0, d1, d2);
                            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, right.x, right.y, right.z, d0, d1, d2);
                        } else {
                            this.level().addParticle(ParticleTypes.SMOKE, left.x, left.y, left.z, d0, d1, d2);
                            this.level().addParticle(ParticleTypes.SMOKE, right.x, right.y, right.z, d0, d1, d2);
                        }
                    }
                }
            }
        }

        float moveX = (float) (this.getX() - this.xo);
        float moveZ = (float) (this.getZ() - this.zo);
        float speed = Mth.sqrt(moveX * moveX + moveZ * moveZ);
        if (this.level().isClientSide() && speed > 0.05 && this.isActive() && !this.isSilent()) {
            if (this.frame % 10 == 1 && (this.isNoAnimation() || this.getAnimation() == RANGE_ATTACK_ANIMATION)) {
                this.level().playLocalSound(getX(), getY(), getZ(), SoundInit.GSH_STEP.get(), this.getSoundSource(), 1F, 1F, false);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.rangeAttackTick > 0) {
                this.rangeAttackTick--;
            }
            if (this.smashAttackTick > 0) {
                this.smashAttackTick--;
            }
            if (this.electromagneticTick > 0) {
                this.electromagneticTick--;
            }
            if (this.isActive() && !this.isAlwaysActive()) {
                if (this.getTarget() == null || (this.tickCount % 2 == 0 && !this.getSensing().hasLineOfSight(this.getTarget()))) {
                    this.deactivateTick++;
                } else if (this.deactivateTick > 0) {
                    this.deactivateTick--;
                }
            }
        }
        this.glowControlled.incrementOrDecreaseTimer(this.isGlow());

        if (this.getAnimation() != RANGE_ATTACK_ANIMATION) {
            if (tickCount % 10 == 0) {
                this.hotControlled.decreaseTimer();
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.getEntity() != null && this.isAlliedTo(source.getEntity())) {
            return false;
        }
        if ((!this.active || this.getTarget() == null) && source.getEntity() instanceof LivingEntity attacker
                && !(attacker instanceof Player player && player.isCreative() || this.level().getDifficulty() == Difficulty.PEACEFUL)
                && !this.isAlliedTo(attacker)) {
            this.setLastHurtByMob(attacker);
        }
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (this.getAnimation() == ELECTROMAGNETIC_ANIMATION) {
                damage *= 0.2F;
            } else {
                damage *= 0.8F;
            }
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            damage *= 0.5F;
        }
        return super.hurtServer(level, source, damage);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemEntity itementity = this.spawnAtLocation(level, ItemInit.ANCIENT_DRIVE_CRYSTAL.get());
        if (itementity != null) {
            itementity.setExtendedLifetime();
            itementity.setGlowingTag(true);
        }
    }

    private boolean checkCanAttack() {
        return !this.isNoAi() && this.isActive() && this.isNoAnimation() && this.getTarget() != null && this.canAttack(this.getTarget());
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
    protected Animation getActiveAnimation() {
        return ACTIVE_ANIMATION;
    }

    @Override
    protected Animation getDeactivateAnimation() {
        return DEACTIVATE_ANIMATION;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundInit.GSH_DEATH.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundInit.GSH_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundInit.GSH_IDLE.get();
    }

    @Override
    public void playAmbientSound() {
        if (this.isActive() && this.getAnimation() != ACTIVE_ANIMATION) {
            super.playAmbientSound();
        }
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    public static AttributeSupplier.Builder setAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.ARMOR, 15.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.GRAVITY, 0.125D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.5D);
    }

    @Override
    public boolean isGlow() {
        return this.isActive() && this.getHealth() > 0;
    }

    /**
     * 对目标发射双联脉冲榴弹
     */
    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        double d1 = target.getX() - this.getX();
        double d2 = target.getY(-0.5F) - this.getY();
        double d3 = target.getZ() - this.getZ();
        double d4 = Math.sqrt(d1 * d1 + d3 * d3) * (double) 0.12F;
        this.playSound(SoundInit.PULSED_GRENADE_LAUNCH.get());
        for (int i = 1; i <= 2; i++) {
            double yBodyRadians = Math.toRadians(this.yBodyRot + (180 * (i - 1)));
            EntityPulsedGrenade grenade = new EntityPulsedGrenade(this.level(), this, true);
            grenade.setRadius(2.5F);
            grenade.shoot(d1, d2 + d4, d3, velocity, 3F);
            Vec3 vec3 = this.position().add(this.getLookAngle());
            grenade.setPos(vec3.x + this.getBbWidth() * 0.82F * Math.cos(yBodyRadians), this.getY(0.48D), vec3.z + this.getBbWidth() * 0.82F * Math.sin(yBodyRadians));
            this.level().addFreshEntity(grenade);
        }
    }

    public void sentinelHurtTarget(LivingEntity hitEntity, float damageMultiplier, boolean disableShield) {
        double baseDamage = this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean flag = hitEntity.hurtOrSimulate(this.damageSources().mobAttack(this), (float) (baseDamage * damageMultiplier) + getDamageAmountByTargetHealthPct(hitEntity));
        boolean hot = !this.hotControlled.isStop();
        if (flag) {
            hitEntity.setInvulnerableTime(0);
            if (hot) {
                hitEntity.igniteForSeconds(5);
            }
        } else if (disableShield && hitEntity instanceof Player player && player.isBlocking() && this.level() instanceof ServerLevel serverLevel) {
            ModEntityUtils.disableShield(serverLevel, player, 5.0F);
        }
    }

    @Override
    public void setActive(boolean isActive) {
        super.setActive(isActive);
        this.deactivateTick = 0;
    }

    static class GSHMeleeAttackGoal extends AnimationAI<EntityGulingSentinelHeavy> {
        protected GSHMeleeAttackGoal(EntityGulingSentinelHeavy entity) {
            super(entity);
        }

        @Override
        protected boolean test(Animation animation) {
            return animation == ATTACK_ANIMATION_LEFT || animation == ATTACK_ANIMATION_RIGHT;
        }

        @Override
        public void tick() {
            int tick = this.entity.getAnimationTick();
            LivingEntity target = this.entity.getTarget();
            this.entity.setDeltaMovement(0F, this.entity.onGround() && !this.entity.isNoGravity() ? -0.01F : this.entity.getDeltaMovement().y, 0F);
            if (!(tick < 15 && tick > 10) && target != null) {
                this.entity.getLookControl().setLookAt(target, 30F, 30F);
            } else {
                this.entity.setYRot(this.entity.yRotO);
            }
            if (tick == 10) {
                entity.rangeAttack(6, entity.getBbHeight() * 1.2, 6, 6, 30F, 30F, hitEntity -> {
                    entity.sentinelHurtTarget(hitEntity, 1F, true);
                    double ratioX = -Math.sin(entity.yBodyRot * ((float) Math.PI / 180F));
                    double ratioZ = Math.cos(entity.yBodyRot * ((float) Math.PI / 180F));
                    ModEntityUtils.forceKnockBack(entity, hitEntity, 0.8F, ratioX, ratioZ, true);
                });
            } else if (tick == 18) {
                float leftArc = 45F;
                float rightArc = 45F;
                if (this.entity.getAnimation() == ATTACK_ANIMATION_RIGHT) {
                    rightArc = 90F;
                } else {
                    leftArc = 90F;
                }
                entity.rangeAttack(4.5, 4.5, 4.5, 4.5, leftArc, rightArc, hitEntity -> {
                    entity.sentinelHurtTarget(hitEntity, 1.25F, false);
                    ModEntityUtils.forceKnockBack(entity, hitEntity, 0.25F, this.entity.getX() - hitEntity.getX(), this.entity.getZ() - hitEntity.getZ(), true);
                });
            }
        }
    }

    static class GSHRangeAttackGoal extends AnimationAI<EntityGulingSentinelHeavy> {
        private int lostTargetDelay;

        public GSHRangeAttackGoal(EntityGulingSentinelHeavy entity) {
            super(entity);
        }

        @Override
        public void start() {
            super.start();
            this.lostTargetDelay = 0;
        }

        @Override
        protected boolean test(Animation animation) {
            return animation == RANGE_ATTACK_ANIMATION;
        }

        @Override
        public void tick() {
            LivingEntity target = this.entity.getTarget();
            this.entity.setYRot(this.entity.yBodyRot);
            if (this.lostTargetDelay > 0) {
                this.lostTargetDelay--;
            }
            if (target != null && target.isAlive() && this.entity.canAttack(target) && this.lostTargetDelay < 10) {
                if (!this.entity.getSensing().hasLineOfSight(target)) {
                    this.lostTargetDelay += 2;
                }
                this.moveGoal(target);
                this.entity.getLookControl().setLookAt(target, 15F, 15F);
                this.entity.lookAt(target, 15F, 15F);
            } else {
                this.entity.playAnimation(RANGE_ATTACK_STOP_ANIMATION);
                return;
            }
            int tick = this.entity.getAnimationTick();
            if (tick % 20 == 0 && tick > 10) {
                this.entity.performRangedAttack(target, 1F);
            }
        }

        private void moveGoal(LivingEntity target) {
            double moveSpeed = this.entity.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.75;
            double distance = this.entity.distanceToSqr(target);
            if (distance < Math.pow(6, 2)) {
                Vec3 vec3 = findTargetPoint(target, this.entity);
                this.entity.setDeltaMovement(vec3.x * moveSpeed, this.entity.getDeltaMovement().y, vec3.z * moveSpeed);
            } else if (distance > Math.pow(12, 2)) {
                Vec3 vec3 = findTargetPoint(this.entity, target);
                this.entity.setDeltaMovement(vec3.x * moveSpeed, this.entity.getDeltaMovement().y, vec3.z * moveSpeed);
            } else {
                this.entity.setDeltaMovement(0F, this.entity.onGround() && !this.entity.isNoGravity() ? -0.01F : this.entity.getDeltaMovement().y, 0F);
            }
        }

        public static Vec3 findTargetPoint(Entity entity, Entity target) {
            Vec3 vec3 = target.position();
            return (new Vec3(vec3.x - entity.getX(), 0.0, vec3.z - entity.getZ())).normalize();
        }
    }

    static class GSHElectromagneticAttackGoal extends AnimationAI<EntityGulingSentinelHeavy> {
        public GSHElectromagneticAttackGoal(EntityGulingSentinelHeavy entity) {
            super(entity);
        }

        @Override
        protected boolean test(Animation animation) {
            return animation == ELECTROMAGNETIC_ANIMATION;
        }

        @Override
        public void tick() {
            int tick = entity.getAnimationTick();
            this.entity.setDeltaMovement(0F, this.entity.onGround() && !this.entity.isNoGravity() ? -0.01F : this.entity.getDeltaMovement().y, 0F);
            if (!this.entity.level().isClientSide()) {
                if (tick == 43 || tick == 65 || tick == 87) {
                    final int count = 10;
                    float offset = (float) Math.toRadians(this.entity.getRandom().nextGaussian() * 360 - 180);
                    for (int i = 0; i < count; ++i) {
                        float f1 = (float) (this.entity.getYRot() + (i + offset) * (float) Math.PI * (2.0 / count));
                        EntityElectromagnetic.shoot(this.entity.level(), this.entity, this.entity.position(), 2.0F, count + 2, 3, (f1 * (180F / (float) Math.PI)) - 90F, tick == 65);
                    }
                }
            }
        }
    }
}
