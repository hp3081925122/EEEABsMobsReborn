package com.eeeab.eeeabsmobs.server.block;

import com.eeeab.eeeabsmobs.server.init.BlockInit;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Map;

public class BlockRotatedPillar extends RotatedPillarBlock {
    private static Map<Block, Block> STRIPPABLES;
    private final boolean flammable;
    private final int flammability;
    private final int fireSpreadSpeed;

    public BlockRotatedPillar(Properties properties) {
        super(properties);
        this.flammable = false;
        this.flammability = 0;
        this.fireSpreadSpeed = 0;
    }

    // 可燃方块使用此构造器
    public BlockRotatedPillar(Properties properties, int flammability, int fireSpreadSpeed) {
        super(properties);
        this.flammable = true;
        this.flammability = flammability;
        this.fireSpreadSpeed = fireSpreadSpeed;
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammability;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return fireSpreadSpeed;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ItemTags.AXES)) {
            if (STRIPPABLES == null) {
                STRIPPABLES = new ImmutableMap.Builder<Block, Block>()
                        .put(BlockInit.BLIGHTED_OAK_LOG.get(), BlockInit.STRIPPED_BLIGHTED_OAK_LOG.get())
                        .put(BlockInit.BLIGHTED_OAK_WOOD.get(), BlockInit.STRIPPED_BLIGHTED_OAK_WOOD.get())
                        .build();
            }
            Block stripped = STRIPPABLES.get(state.getBlock());
            if (stripped != null) {
                BlockState newState = stripped.defaultBlockState().setValue(AXIS, state.getValue(AXIS));
                level.playSound(player, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                if (!level.isClientSide()) {
                    level.setBlock(pos, newState, Block.UPDATE_ALL_IMMEDIATE);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
                    stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
