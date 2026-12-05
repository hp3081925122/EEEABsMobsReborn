package com.eeeab.eeeabsmobs.server.world.datagen.entity;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.init.EffectInit;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.world.effect.MobEffect;

import java.util.concurrent.CompletableFuture;

public class ModMobEffectProvider extends KeyTagProvider<MobEffect> {
    public ModMobEffectProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, Registries.MOB_EFFECT, completableFuture, EEEABMobs.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTagKey.EFFECTIVE_FOR_BOSSES).add(
                EffectInit.FRENZY_EFFECT.getKey(),
                EffectInit.ARMOR_LOWER_EFFECT.getKey());
    }
}
