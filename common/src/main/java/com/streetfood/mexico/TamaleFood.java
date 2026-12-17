package com.streetfood.mexico;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

public final class TamaleFood {
    private TamaleFood() {}

    public static FoodProperties properties() {
        return new FoodProperties.Builder()
            .nutrition(8).saturationModifier(0.7F)
            .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0), 1.0F)
            .build();
    }
}
