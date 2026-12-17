package com.streetfood.mexico;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PapelPicadoBlock extends Block {
    private static final int MAX_SPAN = 5;
    private static final int VISUAL_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    public static final IntegerProperty SPAN = IntegerProperty.create("span", 1, MAX_SPAN);
    public static final IntegerProperty INDEX = IntegerProperty.create("index", 0, 4);
    public static final IntegerProperty PHASE = IntegerProperty.create("phase", 0, 2);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final MapCodec<PapelPicadoBlock> CODEC = simpleCodec(PapelPicadoBlock::new);
    private static final VoxelShape ALONG_X = box(0, 7, 7, 16, 16, 9);
    private static final VoxelShape ALONG_Z = box(7, 7, 0, 9, 16, 16);

    public PapelPicadoBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X)
            .setValue(SPAN, 1).setValue(INDEX, 0).setValue(PHASE, 0));
    }

    @Override
    protected MapCodec<PapelPicadoBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, SPAN, INDEX, PHASE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var face = context.getClickedFace();
        var axis = face.getAxis().isHorizontal() ? face.getAxis() : context.getHorizontalDirection().getClockWise().getAxis();
        var level = context.getLevel();
        var pos = context.getClickedPos();
        return support(level, pos, axis) == Support.ATTACHED ? defaultBlockState().setValue(AXIS, axis) : null;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(AXIS, rotation.rotate(Direction.get(Direction.AxisDirection.POSITIVE, state.getValue(AXIS))).getAxis());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return support(level, pos, state.getValue(AXIS)) != Support.UNSUPPORTED;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (level instanceof ServerLevel server && (direction == Direction.UP || direction.getAxis() == state.getValue(AXIS))) {
            server.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (level instanceof ServerLevel server && !old.is(this)) reconcile(server, pos, state.getValue(AXIS));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (level instanceof ServerLevel server && !replacement.is(this)) {
            var axis = state.getValue(AXIS);
            schedule(server, pos.relative(axis, -1), axis);
            schedule(server, pos.relative(axis, 1), axis);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        reconcile(level, pos, state.getValue(AXIS));
    }

    // Chunk load callbacks can run before the chunk is visible to the level.
    public static void onChunkLoad(ServerLevel level, LevelChunk chunk) {
        var server = level.getServer();
        server.tell(new TickTask(server.getTickCount(), () -> scheduleBorders(level, chunk)));
    }

    private static void scheduleBorders(ServerLevel level, LevelChunk chunk) {
        var corner = chunk.getPos();
        if (level.getChunkSource().getChunkNow(corner.x, corner.z) != chunk) return;
        for (var direction : Direction.Plane.HORIZONTAL) {
            var neighbor = level.getChunkSource().getChunkNow(corner.x + direction.getStepX(), corner.z + direction.getStepZ());
            if (neighbor == null) continue;
            scheduleEdge(level, chunk, direction);
            // The reloaded chunk may contain only an anchor, with the garland entirely across the border.
            scheduleEdge(level, neighbor, direction.getOpposite());
        }
    }

    private static void scheduleEdge(ServerLevel level, LevelChunk chunk, Direction outward) {
        var corner = chunk.getPos();
        var axis = outward.getAxis();
        int edge = outward.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 15 : 0;
        var pos = new BlockPos.MutableBlockPos();
        var sections = chunk.getSections();
        for (int section = 0; section < sections.length; section++) {
            if (!sections[section].maybeHas(state -> state.getBlock() instanceof PapelPicadoBlock)) continue;
            int baseY = level.getSectionYFromSectionIndex(section) * 16;
            for (int y = baseY; y < baseY + 16; y++) {
                for (int i = 0; i < 16; i++) {
                    int x = corner.getMinBlockX() + (axis == Direction.Axis.X ? edge : i);
                    int z = corner.getMinBlockZ() + (axis == Direction.Axis.Z ? edge : i);
                    schedule(level, pos.set(x, y, z), axis);
                }
            }
        }
    }

    private static void schedule(ServerLevel level, BlockPos pos, Direction.Axis axis) {
        var state = loadedState(level, pos);
        if (matches(state, axis)) level.scheduleTick(pos.immutable(), state.getBlock(), 1);
    }

    private static void reconcile(ServerLevel level, BlockPos pos, Direction.Axis axis) {
        if (!matches(loadedState(level, pos), axis)) return;
        var start = pos.immutable();
        while (matches(loadedState(level, start.relative(axis, -1)), axis)) start = start.relative(axis, -1);
        var run = new ArrayList<BlockPos>();
        for (var cursor = start; matches(loadedState(level, cursor), axis); cursor = cursor.relative(axis, 1)) {
            run.add(cursor);
        }

        for (int first = 0; first < run.size();) {
            var cell = run.get(first);
            boolean ceiling = hasCeiling(level, cell);
            int end = first + 1;
            while (end < run.size() && hasCeiling(level, run.get(end)) == ceiling) end++;
            if (ceiling) {
                for (int offset = first; offset < end; offset += MAX_SPAN) {
                    applySpan(level, run, axis, offset, Math.min(MAX_SPAN, end - offset));
                }
            } else {
                // Both ends must be known before removal or an update to the free-hanging span.
                var support = support(level, cell, axis);
                if (support == Support.UNSUPPORTED) {
                    for (int i = first; i < end; i++) {
                        var unsupported = run.get(i);
                        var state = loadedState(level, unsupported);
                        if (matches(state, axis) && level.setBlock(unsupported, Blocks.AIR.defaultBlockState(), VISUAL_UPDATE)) {
                            Block.dropResources(state, level, unsupported);
                        }
                    }
                } else if (support == Support.ATTACHED) {
                    applySpan(level, run, axis, first, end - first);
                }
            }
            first = end;
        }
    }

    private static void applySpan(ServerLevel level, List<BlockPos> run, Direction.Axis axis, int start, int span) {
        for (int index = 0; index < span; index++) {
            var cell = run.get(start + index);
            int coordinate = axis == Direction.Axis.X ? cell.getX() : cell.getZ();
            var old = loadedState(level, cell);
            var updated = old.setValue(SPAN, span).setValue(INDEX, index).setValue(PHASE, Math.floorMod(coordinate, 3));
            if (updated != old) level.setBlock(cell, updated, VISUAL_UPDATE);
        }
    }

    private enum Support { ATTACHED, UNSUPPORTED, UNKNOWN }

    private static Support support(LevelReader level, BlockPos pos, Direction.Axis axis) {
        if (hasCeiling(level, pos)) return Support.ATTACHED;
        int length = 1;
        boolean anchored = false;
        boolean unknown = false;
        for (var sign : Direction.AxisDirection.values()) {
            var direction = Direction.get(sign, axis);
            var cell = pos.relative(direction);
            var state = loadedState(level, cell);
            while (matches(state, axis) && !hasCeiling(level, cell)) {
                if (++length > MAX_SPAN) return Support.UNSUPPORTED;
                cell = cell.relative(direction);
                state = loadedState(level, cell);
            }
            if (state == null) unknown = true;
            else if (matches(state, axis) || state.isFaceSturdy(level, cell, direction.getOpposite(), SupportType.CENTER)) {
                anchored = true;
            }
        }
        if (unknown) return Support.UNKNOWN;
        return anchored ? Support.ATTACHED : Support.UNSUPPORTED;
    }

    private static boolean hasCeiling(LevelReader level, BlockPos pos) {
        var above = pos.above();
        return loadedState(level, above) != null && canSupportCenter(level, above, Direction.DOWN);
    }

    private static BlockState loadedState(LevelReader level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return Blocks.AIR.defaultBlockState();
        if (level instanceof ServerLevel server) {
            var chunk = server.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk == null ? null : chunk.getBlockState(pos);
        }
        return level.hasChunkAt(pos) ? level.getBlockState(pos) : null;
    }

    private static boolean matches(BlockState state, Direction.Axis axis) {
        return state != null && state.getBlock() instanceof PapelPicadoBlock && state.getValue(AXIS) == axis;
    }
}
