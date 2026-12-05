package com.eeeab.animate.server.animation;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

public class OverlapAnimationState extends AnimationState {
    private final int duration;
    private long accumulatedTime;

    public OverlapAnimationState(int duration) {
        this.duration = duration;
    }

    public OverlapAnimationState(Animation animation) {
        this.duration = animation.getDuration();
    }

    public void updateTime(float ageInTicks, float speed) {
        if (this.isStarted()) {
            this.accumulatedTime = (long) (this.getTimeInMillis(ageInTicks) * speed);
            int accumulateTick = Mth.floor(this.accumulatedTime / 1000F * 20F);
            if (accumulateTick >= this.duration) {
                this.stop();
            }
        }
    }

    public long getAccumulatedTime() {
        return this.accumulatedTime;
    }

    @Override
    public void stop() {
        super.stop();
        this.accumulatedTime = 0L;
    }
}
