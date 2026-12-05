package com.eeeab.eeeabsmobs.server.block.grower;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.util.ModResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;

public final class BlightedOakGrower {
    public static final TreeGrower BLIGHTED_OAK = new TreeGrower(
            EEEABMobs.MOD_ID + ":blighted_oak",
            WeightedList.of(ModResourceKey.BLIGHTED_OAK),
            WeightedList.of(),
            WeightedList.of(),
            ModResourceKey.BLIGHTED_OAK
    );

    private BlightedOakGrower() {
    }
}
