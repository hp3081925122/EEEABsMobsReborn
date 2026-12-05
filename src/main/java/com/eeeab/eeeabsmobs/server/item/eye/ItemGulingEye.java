package com.eeeab.eeeabsmobs.server.item.eye;

import com.eeeab.eeeabsmobs.server.init.ParticleInit;
import com.eeeab.eeeabsmobs.server.util.ModTagKey;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.item.Rarity;

public class ItemGulingEye extends ItemFindStructureEye {
    public ItemGulingEye(Properties properties) {
        super(properties.rarity(Rarity.RARE).stacksTo(16).fireResistant(), ModTagKey.EYE_OF_GULING);
    }

    @Override
    public ParticleOptions getTrailParticle() {
        return ParticleInit.GUARDIAN_SPARK.get();
    }
}
