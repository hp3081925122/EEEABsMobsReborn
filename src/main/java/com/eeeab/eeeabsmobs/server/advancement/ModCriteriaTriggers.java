package com.eeeab.eeeabsmobs.server.advancement;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.KilledTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义成就触发条件
 */
public class ModCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, EEEABMobs.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, KilledTrigger> KILL_BOSS_IN_CHALLENGE_MODE =
            TRIGGERS.register("kill_boss_in_challenge_mode", KilledTrigger::new);

    public static void register(IEventBus bus) {
        TRIGGERS.register(bus);
    }
}
