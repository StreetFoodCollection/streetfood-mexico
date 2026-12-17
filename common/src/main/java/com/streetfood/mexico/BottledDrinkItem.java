package com.streetfood.mexico;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

public class BottledDrinkItem extends Item {
    public BottledDrinkItem() {
        this(true);
    }

    protected BottledDrinkItem(boolean vanillaRemainder) {
        super(new Properties().stacksTo(16).food(food(vanillaRemainder)));
    }

    private static FoodProperties food(boolean vanillaRemainder) {
        var builder = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F);
        if (vanillaRemainder) builder.usingConvertsTo(Items.GLASS_BOTTLE);
        return builder.build();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
}
