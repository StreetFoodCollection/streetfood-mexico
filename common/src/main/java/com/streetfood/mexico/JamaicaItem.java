package com.streetfood.mexico;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class JamaicaItem extends BottledDrinkItem {
    public JamaicaItem() {
        super(false);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        boolean returnBottle = stack.has(DataComponents.FOOD)
                && consumer instanceof Player player && !player.hasInfiniteMaterials();
        ItemStack remaining = super.finishUsingItem(stack, level, consumer);
        if (!returnBottle) return remaining;

        var bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (remaining.isEmpty()) return bottle;
        // A stacked drink leaves the held slot occupied. Vanilla inventory insertion can fail.
        if (!level.isClientSide) ((Player) consumer).getInventory().placeItemBackInInventory(bottle);
        return remaining;
    }
}
