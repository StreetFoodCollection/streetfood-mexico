package com.streetfood.mexico;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class StallShapes {
    // Both stalls share these model cuboids. The three continuous canopy strips are combined.
    private static final double[][] PART_0 = {
        {0, 0, 2, 16, 14, 14},
        {1, 2, 1.5, 15, 13, 2},
        {0, 14, 0, 16, 16, 16},
        {0, 0, 1, 16, 2, 15},
    };
    private static final double[][] PART_3 = {
        {1, 0, 1, 3, 16, 3},
        {1, 0, 13, 3, 16, 15},
        {3, 14, 1.5, 7, 16, 2},
        {9, 14, 1.5, 13, 16, 2},
        {15, 14, 1.5, 16, 16, 2},
        {4, 13, 1.5, 6, 14, 2},
        {10, 13, 1.5, 12, 14, 2},
        {0.5, 0, 4.5, 7.5, 0.5, 11.5},
        {8.5, 0, 4.5, 15.5, 0.5, 11.5},
        {0.5, 0.5, 4.5, 1.5, 1, 11.5},
        {6.5, 0.5, 4.5, 7.5, 1, 11.5},
        {1.5, 0.5, 4.5, 6.5, 1, 5.5},
        {1.5, 0.5, 10.5, 6.5, 1, 11.5},
        {8.5, 0.5, 4.5, 9.5, 1, 11.5},
        {14.5, 0.5, 4.5, 15.5, 1, 11.5},
        {9.5, 0.5, 4.5, 14.5, 1, 5.5},
        {9.5, 0.5, 10.5, 14.5, 1, 11.5},
    };
    private static final double[][] PART_4 = {
        {0, 14, 1.5, 3, 16, 2},
        {5, 14, 1.5, 9, 16, 2},
        {11, 14, 1.5, 15, 16, 2},
        {0, 13, 1.5, 2, 14, 2},
        {6, 13, 1.5, 8, 14, 2},
        {12, 13, 1.5, 14, 14, 2},
        {0.5, 0, 4.5, 7.5, 0.5, 11.5},
        {8.5, 0, 4.5, 15.5, 0.5, 11.5},
        {0.5, 0.5, 4.5, 1.5, 1, 11.5},
        {6.5, 0.5, 4.5, 7.5, 1, 11.5},
        {1.5, 0.5, 4.5, 6.5, 1, 5.5},
        {1.5, 0.5, 10.5, 6.5, 1, 11.5},
        {8.5, 0.5, 4.5, 9.5, 1, 11.5},
        {14.5, 0.5, 4.5, 15.5, 1, 11.5},
        {9.5, 0.5, 4.5, 14.5, 1, 5.5},
        {9.5, 0.5, 10.5, 14.5, 1, 11.5},
    };
    private static final double[][] PART_5 = {
        {13, 0, 1, 15, 16, 3},
        {13, 0, 13, 15, 16, 15},
        {1, 14, 1.5, 5, 16, 2},
        {7, 14, 1.5, 11, 16, 2},
        {2, 13, 1.5, 4, 14, 2},
        {8, 13, 1.5, 10, 14, 2},
        {0.5, 0, 4.5, 7.5, 0.5, 11.5},
        {8.5, 0, 4.5, 15.5, 0.5, 11.5},
        {0.5, 0.5, 4.5, 1.5, 1, 11.5},
        {6.5, 0.5, 4.5, 7.5, 1, 11.5},
        {1.5, 0.5, 4.5, 6.5, 1, 5.5},
        {1.5, 0.5, 10.5, 6.5, 1, 11.5},
        {8.5, 0.5, 4.5, 9.5, 1, 11.5},
        {14.5, 0.5, 4.5, 15.5, 1, 11.5},
        {9.5, 0.5, 4.5, 14.5, 1, 5.5},
        {9.5, 0.5, 10.5, 14.5, 1, 11.5},
    };
    private static final double[][] PART_6 = {
        {1, 0, 1, 3, 11, 3},
        {1, 0, 13, 3, 11, 15},
        {0, 12, 0, 16, 14, 16},
        {0, 9, 0, 16, 12, 1},
        {0, 10, 15, 16, 12, 16},
        {0, 8, 1, 16, 9, 3},
        {7, 2, 1, 16, 8, 2},
        {3, 0, 1.5, 7, 1, 2},
        {9, 0, 1.5, 13, 1, 2},
        {15, 0, 1.5, 16, 1, 2},
        {2, 1, 1.5, 16, 1.5, 2},
    };
    private static final double[][] PART_7 = {
        {0, 12, 0, 16, 14, 16},
        {0, 9, 0, 16, 12, 1},
        {0, 10, 15, 16, 12, 16},
        {0, 8, 1, 16, 9, 3},
        {0, 2, 1, 16, 8, 2},
        {0, 0, 1.5, 3, 1, 2},
        {5, 0, 1.5, 9, 1, 2},
        {11, 0, 1.5, 15, 1, 2},
        {0, 1, 1.5, 16, 1.5, 2},
    };
    private static final double[][] PART_8 = {
        {13, 0, 1, 15, 11, 3},
        {13, 0, 13, 15, 11, 15},
        {0, 12, 0, 16, 14, 16},
        {0, 9, 0, 16, 12, 1},
        {0, 10, 15, 16, 12, 16},
        {0, 8, 1, 16, 9, 3},
        {0, 2, 1, 9, 8, 2},
        {1, 0, 1.5, 5, 1, 2},
        {7, 0, 1.5, 11, 1, 2},
        {0, 1, 1.5, 14, 1.5, 2},
    };
    private static final double[][][] PARTS = { PART_0, PART_0, PART_0, PART_3, PART_4, PART_5, PART_6, PART_7, PART_8 };
    private static final VoxelShape[][] ROTATED = new VoxelShape[4][PARTS.length];

    static {
        for (int turns = 0; turns < ROTATED.length; turns++) {
            for (int part = 0; part < PARTS.length; part++) {
                VoxelShape shape = Shapes.empty();
                for (double[] box : PARTS[part]) {
                    double x1 = box[0], z1 = box[2], x2 = box[3], z2 = box[5];
                    for (int turn = 0; turn < turns; turn++) {
                        double nextX1 = 16 - z2, nextX2 = 16 - z1;
                        z1 = x1;
                        z2 = x2;
                        x1 = nextX1;
                        x2 = nextX2;
                    }
                    shape = Shapes.or(shape, Block.box(x1, box[1], z1, x2, box[4], z2));
                }
                ROTATED[turns][part] = shape.optimize();
            }
        }
    }

    private StallShapes() {}

    static VoxelShape get(Direction facing, int segment) {
        int turns = (facing.get2DDataValue() + 2) % 4;
        return ROTATED[turns][segment];
    }
}
