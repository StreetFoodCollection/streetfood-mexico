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

public final class RawEloteRecipe extends ShapelessRecipe {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("streetfood_mexico", "raw_elote");
    private static final ResourceLocation SAUCE = ResourceLocation.fromNamespaceAndPath("streetfood_mexico", "elote_sauce");
    public static final RecipeSerializer<RawEloteRecipe> SERIALIZER = new Serializer();

    private RawEloteRecipe(ShapelessRecipe recipe) {
        super(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = super.getRemainingItems(input);
        var sauce = BuiltInRegistries.ITEM.get(SAUCE);
        for (int slot = 0; slot < input.size(); slot++) {
            if (input.getItem(slot).is(sauce)) {
                remaining.set(slot, new ItemStack(Items.BOWL));
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    private static final class Serializer implements RecipeSerializer<RawEloteRecipe> {
        @Override
        public MapCodec<RawEloteRecipe> codec() {
            return SHAPELESS_RECIPE.codec().xmap(RawEloteRecipe::new, value -> value);
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RawEloteRecipe> streamCodec() {
            return SHAPELESS_RECIPE.streamCodec().map(RawEloteRecipe::new, value -> value);
        }
    }
}
