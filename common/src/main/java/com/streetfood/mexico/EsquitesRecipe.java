package com.streetfood.mexico;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public final class EsquitesRecipe extends ShapelessRecipe {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("streetfood_mexico", "esquites");
    private static final ResourceLocation MAYONNAISE = ResourceLocation.fromNamespaceAndPath("streetfood_core", "mayonnaise");
    public static final RecipeSerializer<EsquitesRecipe> SERIALIZER = new Serializer();

    private EsquitesRecipe(ShapelessRecipe recipe) {
        super(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = super.getRemainingItems(input);
        var mayonnaise = BuiltInRegistries.ITEM.get(MAYONNAISE);
        for (int slot = 0; slot < input.size(); slot++) {
            if (input.getItem(slot).is(mayonnaise)) {
                remaining.set(slot, new ItemStack(Items.BOWL));
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    private static final class Serializer implements RecipeSerializer<EsquitesRecipe> {
        @Override
        public MapCodec<EsquitesRecipe> codec() {
            return SHAPELESS_RECIPE.codec().xmap(EsquitesRecipe::new, value -> value);
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, EsquitesRecipe> streamCodec() {
            return SHAPELESS_RECIPE.streamCodec().map(EsquitesRecipe::new, value -> value);
        }
    }
}
