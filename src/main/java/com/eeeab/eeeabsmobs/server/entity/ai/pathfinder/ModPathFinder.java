package com.eeeab.eeeabsmobs.server.entity.ai.pathfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;

import javax.annotation.Nullable;
import java.util.Set;

// 26.1.2 原版 Path.getEntityPosAtNode 已原生采用大型实体中心偏移公式且 Path 类为 final，直接委派父类实现
public class ModPathFinder extends net.minecraft.world.level.pathfinder.PathFinder {
    public ModPathFinder(NodeEvaluator processor, int maxVisitedNodes) {
        super(processor, maxVisitedNodes);
    }

    @Nullable
    @Override
    public Path findPath(PathNavigationRegion regionIn, Mob mob, Set<BlockPos> targetPositions, float maxRange, int accuracy, float searchDepthMultiplier) {
        return super.findPath(regionIn, mob, targetPositions, maxRange, accuracy, searchDepthMultiplier);
    }
}
