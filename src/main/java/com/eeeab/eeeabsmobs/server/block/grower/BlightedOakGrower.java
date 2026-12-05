package com.eeeab.eeeabsmobs.server.block.grower;

import com.eeeab.eeeabsmobs.EEEABMobs;
import com.eeeab.eeeabsmobs.server.util.ModResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;

public final class BlightedOakGrower {
    public static final TreeGrower BLIGHTED_OAK = new TreeGrower(
            EEEABMobs.MOD_ID + ":blighted_oak",
            Optional.empty(),
            Optional.of(ModResourceKey.BLIGHTED_OAK),
            Optional.empty()
    );

    private BlightedOakGrower() {
    }
}
