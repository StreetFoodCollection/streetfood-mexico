package com.streetfood.mexico;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class StallItem extends BlockItem {
    private static final int[] PLACEMENT_ORDER = {0, 1, 2, 3, 5, 6, 7, 8, StallBlock.MASTER};
    public StallItem(StallBlock block) {
        super(block, new Properties());
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        var level = context.getLevel();
        var player = context.getPlayer();
        if (player == null || context.getItemInHand().has(DataComponents.BLOCK_STATE)) return false;

        var facing = context.getHorizontalDirection().getOpposite();
        var master = context.getClickedPos().above();
        var collision = CollisionContext.of(player);
        var positions = new BlockPos[9];
        var previous = new BlockState[9];
        var placed = new BlockState[9];

        for (int i = 0; i < positions.length; i++) {
            var pos = StallBlock.segmentPos(master, facing, i);
            var part = state.setValue(StallBlock.FACING, facing).setValue(StallBlock.SEGMENT, i);
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.hasChunkAt(pos)
                || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand())
                || !level.isUnobstructed(part, pos, collision)) return false;

            var old = level.getBlockState(pos);
            if (!old.canBeReplaced() || !old.getFluidState().isEmpty() || old.hasBlockEntity()) return false;
            positions[i] = pos;
            previous[i] = old;
            placed[i] = part;
        }

        // The native BlockItem handles the clicked center-bottom cell's sound, consumption and statistics.
        // Set the owner last, so a failed write cannot trigger teardown of partially placed segments.
        for (int index = 0; index < PLACEMENT_ORDER.length; index++) {
            int segment = PLACEMENT_ORDER[index];
            if (!level.setBlock(positions[segment], placed[segment], Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE)) {
                for (int rollback = index - 1; rollback >= 0; rollback--) {
                    int prior = PLACEMENT_ORDER[rollback];
                    level.setBlock(positions[prior], previous[prior], Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                return false;
            }
        }
        for (var pos : positions) level.updateNeighborsAt(pos, getBlock());
        return true;
    }
}
