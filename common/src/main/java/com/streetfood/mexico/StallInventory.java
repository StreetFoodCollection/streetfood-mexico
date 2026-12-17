package com.streetfood.mexico;

import com.mojang.math.Transformation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public final class StallInventory extends BlockEntity {
    public static final ResourceLocation ID = MexicoCreativeTab.ID.withPath("stall");
    private static final float DISPLAY_SCALE = 0.35F;
    // The ceramic base is half a model pixel high.
    private static final double DISPLAY_CENTER_Y = 0.5 / 16 + DISPLAY_SCALE / 2;
    private final NonNullList<ItemStack> contents;
    private final ProductDisplay[] displays = new ProductDisplay[2];
    private boolean displayDirty = true;

    public StallInventory(BlockPos pos, BlockState state) {
        super(type(), pos, state);
        contents = state.getValue(StallBlock.SEGMENT) == StallBlock.MASTER
            ? NonNullList.withSize(6, ItemStack.EMPTY) : NonNullList.create();
    }

    @SuppressWarnings("unchecked")
    static BlockEntityType<StallInventory> type() {
        return (BlockEntityType<StallInventory>) BuiltInRegistries.BLOCK_ENTITY_TYPE.get(ID);
    }

    ItemStack slot(int index) {
        return contents.get(index);
    }

    void setSlot(int index, ItemStack stack) {
        contents.set(index, stack);
        setChanged();
        var state = getBlockState();
        var columnPos = StallBlock.segmentPos(worldPosition, state.getValue(StallBlock.FACING), 3 + index / 2);
        if (level != null && level.hasChunkAt(columnPos) && level.getBlockEntity(columnPos) instanceof StallInventory column) {
            column.displayDirty = true;
        }
    }

    static void tick(Level level, BlockPos pos, BlockState state, StallInventory segment) {
        boolean periodic = (level.getGameTime() + pos.asLong()) % 20 == 0;
        if (!segment.displayDirty && !periodic) return;
        segment.displayDirty = false;
        var masterPos = StallBlock.masterPos(pos, state);
        if (!level.hasChunkAt(masterPos)) {
            segment.clearDisplays();
            return;
        }

        int column = state.getValue(StallBlock.SEGMENT) % 3;
        if (!StallBlock.isMember(state, level.getBlockState(masterPos), StallBlock.MASTER)) {
            // Recover an orphaned column after a partial cross-chunk save.
            for (int row = 0; row < 3; row++) {
                var cell = pos.above(row - 1);
                if (StallBlock.isMember(state, level.getBlockState(cell), row * 3 + column)) {
                    level.removeBlock(cell, false);
                }
            }
            return;
        }

        if (!(level.getBlockEntity(masterPos) instanceof StallInventory master)) {
            segment.clearDisplays();
            return;
        }

        if (segment == master && periodic) {
            for (int i = 0; i < 9; i++) {
                var cell = StallBlock.segmentPos(masterPos, state.getValue(StallBlock.FACING), i);
                if (level.hasChunkAt(cell) && !StallBlock.isMember(state, level.getBlockState(cell), i)) {
                    level.removeBlock(masterPos, false);
                    return;
                }
            }
        }

        for (int side = 0; side < 2; side++) {
            segment.updateDisplay((ServerLevel) level, side, master.slot(column * 2 + side));
        }
    }

    private void updateDisplay(ServerLevel level, int side, ItemStack stored) {
        var display = displays[side];
        if (stored.isEmpty()) {
            if (display != null) display.discard();
            displays[side] = null;
            return;
        }

        if (display == null || display.isRemoved()) {
            var facing = getBlockState().getValue(StallBlock.FACING);
            var right = facing.getClockWise();
            double offset = side == 0 ? -0.25 : 0.25;
            display = new ProductDisplay(level);
            display.moveTo(worldPosition.getX() + 0.5 + offset * right.getStepX(),
                worldPosition.getY() + DISPLAY_CENTER_Y, worldPosition.getZ() + 0.5 + offset * right.getStepZ(),
                facing.toYRot(), 0);
            display.getSlot(0).set(stored.copyWithCount(1));
            if (level.addFreshEntity(display)) displays[side] = display;
        } else if (!ItemStack.isSameItemSameComponents(display.getSlot(0).get(), stored)) {
            display.getSlot(0).set(stored.copyWithCount(1));
        }
    }

    void release(ServerLevel level, boolean drop) {
        if (drop) Containers.dropContents(level, worldPosition, contents);
        contents.clear();
        clearDisplays();
    }

    @Override
    public void setRemoved() {
        clearDisplays();
        super.setRemoved();
    }

    private void clearDisplays() {
        for (int i = 0; i < displays.length; i++) {
            if (displays[i] != null) displays[i].discard();
            displays[i] = null;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!contents.isEmpty()) ContainerHelper.saveAllItems(tag, contents, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contents.clear();
        displayDirty = true;
        if (!contents.isEmpty()) ContainerHelper.loadAllItems(tag, contents, registries);
    }

    private static final class ProductDisplay extends Display.ItemDisplay {
        ProductDisplay(ServerLevel level) {
            super(EntityType.ITEM_DISPLAY, level);
            var settings = new CompoundTag();
            var transform = new Transformation(null, null, new Vector3f(DISPLAY_SCALE), null);
            settings.put("transformation", Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE, transform).getOrThrow());
            readAdditionalSaveData(settings);
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }
}
