package com.eeeab.eeeabsmobs.server.init;

import com.eeeab.eeeabsmobs.EEEABMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PotionInit {
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, EEEABMobs.MOD_ID);

    public static final DeferredHolder<Potion, Potion> FRENZY_POTION = POTIONS.register("frenzy_potion",
            () -> new Potion("frenzy_potion", new MobEffectInstance(EffectInit.FRENZY_EFFECT, 1800, 4)));

    public static void register(IEventBus bus) {
        POTIONS.register(bus);
    }
}
