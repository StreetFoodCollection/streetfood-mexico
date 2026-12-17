package com.streetfood.mexico;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;

public final class MexicanMenuItem extends Item {
    public static final ResourceKey<PaintingVariant> VARIANT =
        ResourceKey.create(Registries.PAINTING_VARIANT, MexicoCreativeTab.ID.withPath("mexican_menu"));

    public MexicanMenuItem() {
        super(new Properties());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        var side = context.getClickedFace();
        var pos = context.getClickedPos().relative(side);
        var level = context.getLevel();
        var stack = context.getItemInHand();
        if (player == null || side.getAxis().isVertical() || !level.isInWorldBounds(pos)
            || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, side, stack)) return InteractionResult.FAIL;
        var variant = level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT).getHolder(VARIANT);
        if (variant.isEmpty()) return InteractionResult.FAIL;

        var painting = new Painting(level, pos, side, variant.get());
        if (!painting.survives()) return InteractionResult.CONSUME;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!level.addFreshEntity(painting)) return InteractionResult.FAIL;
        painting.playPlacementSound();
        level.gameEvent(player, GameEvent.ENTITY_PLACE, painting.position());
        stack.consume(1, player);
        return InteractionResult.CONSUME;
    }
}
