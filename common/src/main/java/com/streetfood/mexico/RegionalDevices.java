package com.streetfood.mexico;

import com.streetfood.core.content.MixingBowlBlock;
import com.streetfood.core.content.StoveBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class RegionalDevices {
    private RegionalDevices() {}

    public static StoveBlock fogon() {
        return new StoveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
            .strength(3.5F).sound(SoundType.METAL).noOcclusion()
            .lightLevel(state -> state.getValue(StoveBlock.LIT) ? 10 : 0));
    }

    public static MixingBowlBlock molcajete() {
        return new MixingBowlBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
            .strength(1.0F, 2.5F).sound(SoundType.STONE).noOcclusion().pushReaction(PushReaction.DESTROY));
    }
}
