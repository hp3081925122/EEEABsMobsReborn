package com.eeeab.eeeabsmobs.server.world.level;

import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public class ModSurfaceRuleData {
    private static MaterialRule makeStateRule(Block pBlock) {
        return MaterialRules.state(pBlock.defaultBlockState());
    }

    public static MaterialRule voidCrack() {
        MaterialRule surface = makeStateRule(BlockInit.ERODED_SOIL.get());
        MaterialRule middle = makeStateRule(BlockInit.BLIGHTED_STONE.get());
        MaterialRule bottom = makeStateRule(BlockInit.DARK_EROSION_ROCK.get());
        MaterialCondition onFloor = MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR);
        MaterialCondition conditionSource0 = MaterialRules.yStartCheck(VerticalAnchor.absolute(34), 0);
        MaterialCondition conditionSource1 = MaterialRules.waterBlockCheck(0, 0);
        MaterialCondition conditionSource2 = MaterialRules.yBlockCheck(VerticalAnchor.absolute(54), 0);
        MaterialCondition dirtNoiseCondition = MaterialRules.noiseCondition2d(Noises.SURFACE, -0.4, 0.4);
        MaterialRule ruleSource = MaterialRules.sequence(
                MaterialRules.ifTrue(onFloor, MaterialRules.sequence(MaterialRules.ifTrue(conditionSource0, MaterialRules.ifTrue(conditionSource1, surface)))),
                MaterialRules.sequence(
                        MaterialRules.ifTrue(conditionSource2, MaterialRules.ifTrue(dirtNoiseCondition, surface)), middle,
                        MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, true, 4, CaveSurface.FLOOR), middle)
                )
        );
        ImmutableList.Builder<MaterialRule> builder = ImmutableList.builder();
        builder.add(MaterialRules.ifTrue(MaterialRules.verticalGradient("dark_erosion_rock", VerticalAnchor.absolute(24), VerticalAnchor.absolute(32)), bottom));
        builder.add(ruleSource);
        return MaterialRules.sequence(builder.build().toArray(MaterialRule[]::new));
    }
}
