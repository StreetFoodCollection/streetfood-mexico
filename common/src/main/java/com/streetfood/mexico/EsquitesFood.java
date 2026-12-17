package com.streetfood.mexico;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Items;

public final class EsquitesFood {
    private EsquitesFood() {}

    public static FoodProperties properties() {
        return new FoodProperties.Builder()
            .nutrition(8).saturationModifier(0.6F)
            .effect(new MobEffectInstance(MobEffects.JUMP, 2400, 0), 1.0F)
            .usingConvertsTo(Items.BOWL)
            .build();
    }
}
