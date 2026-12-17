package com.streetfood.mexico;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public final class MexicoOutfits {
    public static final List<String> MATERIALS = List.of("charro", "vendor", "charro_hat", "vendor_hat");
    public static final List<Piece> PIECES = List.of(
        new Piece("charro_sombrero", "charro_hat", ArmorItem.Type.HELMET, 55),
        new Piece("charro_jacket", "charro", ArmorItem.Type.CHESTPLATE, 80),
        new Piece("charro_trousers", "charro", ArmorItem.Type.LEGGINGS, 75),
        new Piece("charro_boots", "charro", ArmorItem.Type.BOOTS, 65),
        new Piece("vendor_cap", "vendor_hat", ArmorItem.Type.HELMET, 55),
        new Piece("vendor_apron", "vendor", ArmorItem.Type.CHESTPLATE, 80),
        new Piece("vendor_trousers", "vendor", ArmorItem.Type.LEGGINGS, 75),
        new Piece("vendor_shoes", "vendor", ArmorItem.Type.BOOTS, 65)
    );

    private MexicoOutfits() {}

    public static ResourceLocation id(String path) {
        return MexicoCreativeTab.ID.withPath(path);
    }

    public static ArmorMaterial material(String path) {
        ArmorMaterial leather = ArmorMaterials.LEATHER.value();
        return new ArmorMaterial(Map.copyOf(leather.defense()), leather.enchantmentValue(), leather.equipSound(),
            () -> Ingredient.of(Items.LEATHER), List.of(new ArmorMaterial.Layer(id(path))), 0.0F, 0.0F);
    }

    public record Piece(String path, String material, ArmorItem.Type type, int durability) {
        public ArmorItem create(Holder<ArmorMaterial> holder) {
            return new ArmorItem(holder, type, new Item.Properties().durability(durability));
        }

        public Item item() {
            return BuiltInRegistries.ITEM.get(id(path));
        }
    }
}
