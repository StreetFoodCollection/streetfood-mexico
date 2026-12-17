package com.streetfood.mexico;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public final class StallInteractions {
    private StallInteractions() {}

    // Loader block-use events run before vanilla bypasses block use while crouching with an item.
    public static InteractionResult use(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        var pos = hit.getBlockPos();
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StallBlock) || state.getValue(StallBlock.SEGMENT) / 3 != 1
            || player.isSpectator() || !level.mayInteract(player, pos)) return InteractionResult.PASS;

        var held = player.getItemInHand(hand);
        if (!held.isEmpty() && !held.has(DataComponents.FOOD)) return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        var masterPos = StallBlock.masterPos(pos, state);
        if (!level.hasChunkAt(masterPos) || !level.mayInteract(player, masterPos)
            || !(level.getBlockEntity(masterPos) instanceof StallInventory inventory)
            || !StallBlock.isMember(state, inventory.getBlockState(), StallBlock.MASTER)) return InteractionResult.FAIL;

        var right = state.getValue(StallBlock.FACING).getClockWise();
        var point = hit.getLocation();
        double offset = (point.x - pos.getX() - 0.5) * right.getStepX()
            + (point.z - pos.getZ() - 0.5) * right.getStepZ();
        int slot = (state.getValue(StallBlock.SEGMENT) % 3) * 2 + (offset < 0 ? 0 : 1);
        var stored = inventory.slot(slot);

        if (held.isEmpty()) {
            if (!stored.isEmpty()) {
                int count = player.isShiftKeyDown() ? stored.getCount() : 1;
                player.setItemInHand(hand, stored.split(count));
                inventory.setSlot(slot, stored.isEmpty() ? ItemStack.EMPTY : stored);
            }
        } else if (stored.isEmpty() || ItemStack.isSameItemSameComponents(held, stored)) {
            int requested = player.isShiftKeyDown() ? held.getCount() : 1;
            int count = Math.min(requested, held.getMaxStackSize() - stored.getCount());
            if (count > 0) {
                inventory.setSlot(slot, held.copyWithCount(stored.getCount() + count));
                held.consume(count, player);
            }
        }
        return InteractionResult.CONSUME;
    }
}
