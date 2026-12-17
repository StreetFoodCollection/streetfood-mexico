package com.streetfood.mexico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.streetfood.core.content.StoveBlock;
import com.streetfood.mexico.MexicoCreativeTab;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Selection highlight for the Fogón shell. Stove targeting and collision stay shared. */
public final class FogonOutline {
    private static final Map<Direction, VoxelShape> SHELLS = shells();

    private FogonOutline() {}

    public static boolean matches(BlockState state) {
        return MexicoCreativeTab.ID.withPath("fogon").equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    public static void draw(BlockState state, BlockPos pos, PoseStack poses, VertexConsumer lines,
                            double cameraX, double cameraY, double cameraZ) {
        var pose = poses.last();
        double x = pos.getX() - cameraX;
        double y = pos.getY() - cameraY;
        double z = pos.getZ() - cameraZ;
        SHELLS.get(state.getValue(StoveBlock.FACING)).forAllEdges((x0, y0, z0, x1, y1, z1) -> {
            double dx = x1 - x0;
            double dy = y1 - y0;
            double dz = z1 - z0;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            float nx = (float) (dx / length);
            float ny = (float) (dy / length);
            float nz = (float) (dz / length);
            lines.addVertex(pose, (float) (x + x0), (float) (y + y0), (float) (z + z0))
                .setColor(0, 0, 0, 102).setNormal(pose, nx, ny, nz);
            lines.addVertex(pose, (float) (x + x1), (float) (y + y1), (float) (z + z1))
                .setColor(0, 0, 0, 102).setNormal(pose, nx, ny, nz);
        });
    }

    private static Map<Direction, VoxelShape> shells() {
        var shapes = new EnumMap<Direction, VoxelShape>(Direction.class);
        // Trace the masonry shell and cooktop, including the opening opposite the rear wall.
        var base = Shapes.or(Block.box(0, 0, 0, 16, 1, 16),
            Block.box(0, 8, 0, 16, 14, 16), Block.box(2, 14, 2, 14, 16, 14));
        shapes.put(Direction.NORTH, Shapes.or(base, Block.box(0, 1, 0, 4, 8, 16),
            Block.box(12, 1, 0, 16, 8, 16), Block.box(4, 1, 8, 12, 8, 16)));
        shapes.put(Direction.EAST, Shapes.or(base, Block.box(0, 1, 0, 16, 8, 4),
            Block.box(0, 1, 12, 16, 8, 16), Block.box(0, 1, 4, 8, 8, 12)));
        shapes.put(Direction.SOUTH, Shapes.or(base, Block.box(0, 1, 0, 4, 8, 16),
            Block.box(12, 1, 0, 16, 8, 16), Block.box(4, 1, 0, 12, 8, 8)));
        shapes.put(Direction.WEST, Shapes.or(base, Block.box(0, 1, 0, 16, 8, 4),
            Block.box(0, 1, 12, 16, 8, 16), Block.box(8, 1, 4, 16, 8, 12)));
        return Map.copyOf(shapes);
    }
}
