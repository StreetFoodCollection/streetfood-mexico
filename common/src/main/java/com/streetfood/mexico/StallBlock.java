package com.streetfood.mexico;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class StallBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty SEGMENT = IntegerProperty.create("segment", 0, 8);
    static final int MASTER = 4;
    private static final MapCodec<StallBlock> CODEC = simpleCodec(StallBlock::new);

    public static StallBlock create() {
        return new StallBlock(Properties.of().strength(2).sound(SoundType.WOOD)
            .noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    private StallBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SEGMENT, MASTER));
    }

    @Override
    protected MapCodec<StallBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SEGMENT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(SEGMENT, 1);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return StallShapes.get(state.getValue(FACING), state.getValue(SEGMENT));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    static BlockPos segmentPos(BlockPos master, Direction facing, int segment) {
        return master.relative(facing.getClockWise(), segment % 3 - 1).above(segment / 3 - 1);
    }

    static BlockPos masterPos(BlockPos pos, BlockState state) {
        int segment = state.getValue(SEGMENT);
        return pos.relative(state.getValue(FACING).getClockWise(), 1 - segment % 3).above(1 - segment / 3);
    }

    static boolean isMember(BlockState expected, BlockState actual, int segment) {
        return actual.is(expected.getBlock()) && actual.getValue(SEGMENT) == segment
            && actual.getValue(FACING) == expected.getValue(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(SEGMENT) / 3 == 1 ? new StallInventory(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, StallInventory.type(), StallInventory::tick);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (level instanceof ServerLevel server && !replacement.is(this)) {
            var masterPos = masterPos(pos, state);
            if (state.getValue(SEGMENT) == MASTER) {
                if (level.getBlockEntity(pos) instanceof StallInventory inventory) {
                    inventory.release(server, level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS));
                }
                for (int i = 0; i < 9; i++) {
                    if (i == MASTER) continue;
                    var segmentPos = segmentPos(pos, state.getValue(FACING), i);
                    if (isMember(state, level.getBlockState(segmentPos), i)) {
                        level.setBlock(segmentPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            } else if (isMember(state, level.getBlockState(masterPos), MASTER)) {
                // Remove the owner first. Recursive removals then see that it is gone.
                level.setBlock(masterPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
