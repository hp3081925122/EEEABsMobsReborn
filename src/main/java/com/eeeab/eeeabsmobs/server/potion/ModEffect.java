package com.eeeab.eeeabsmobs.server.potion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ModEffect extends MobEffect {
    private final boolean instant;

    public ModEffect(MobEffectCategory type, int color, boolean isInstant) {
        super(type, color);
        this.instant = isInstant;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int remainingTicks, int level) {
        if (isInstantaneous()) {
            return true;
        }
        return canApplyEffect(remainingTicks, level);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (isInstantaneous()) {
            applyInstantaneousEffect(serverLevel, null, null, entity, amplifier, 1.0d);
        }
        return true;
    }

    @Override
    public boolean isInstantaneous() {
        return instant;
    }

    protected boolean canApplyEffect(int remainingTicks, int level) {
        return false;
    }
}
