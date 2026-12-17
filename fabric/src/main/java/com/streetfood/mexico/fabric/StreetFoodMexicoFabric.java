package com.streetfood.mexico.fabric;

import com.streetfood.mexico.MexicoFireworks;
import com.streetfood.mexico.StallBlock;
import com.streetfood.mexico.MexicanMenuItem;
import com.streetfood.mexico.PapelPicadoBlock;
import com.streetfood.mexico.PinataBlock;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.PushReaction;
import com.streetfood.mexico.StallInventory;
import com.streetfood.mexico.StallItem;
import com.streetfood.mexico.StallInteractions;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import com.streetfood.core.fabric.FabricRegionalDevices;
import com.streetfood.mexico.RegionalDevices;
import net.minecraft.world.item.BlockItem;
import com.streetfood.core.content.CountryTokenBlock;
import com.streetfood.core.fabric.FabricCountryTokenItem;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.streetfood.mexico.EsquitesFood;
import com.streetfood.mexico.EsquitesRecipe;
import com.streetfood.mexico.BottledDrinkItem;
import com.streetfood.mexico.JamaicaItem;
import com.streetfood.mexico.MexicoCreativeTab;
import com.streetfood.mexico.MexicoOutfits;
import java.util.HashMap;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import com.streetfood.mexico.RawEloteRecipe;
import com.streetfood.mexico.TamaleFood;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public final class StreetFoodMexicoFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        MexicoFireworks.register();
        var token = Registry.register(BuiltInRegistries.BLOCK, MexicoCreativeTab.ID.withPath("mexican_token"),
            new CountryTokenBlock(BlockBehaviour.Properties.of().strength(0.5F)));
        Registry.register(BuiltInRegistries.ITEM, MexicoCreativeTab.ID.withPath("mexican_token"),
            new FabricCountryTokenItem(token, new Item.Properties()));
        var fogon = Registry.register(BuiltInRegistries.BLOCK, MexicoCreativeTab.ID.withPath("fogon"), RegionalDevices.fogon());
        var molcajete = Registry.register(BuiltInRegistries.BLOCK, MexicoCreativeTab.ID.withPath("molcajete"), RegionalDevices.molcajete());
        Registry.register(BuiltInRegistries.ITEM, MexicoCreativeTab.ID.withPath("fogon"), new BlockItem(fogon, new Item.Properties()));
        Registry.register(BuiltInRegistries.ITEM, MexicoCreativeTab.ID.withPath("molcajete"), new BlockItem(molcajete, new Item.Properties()));
        FabricRegionalDevices.registerStove(fogon);
        FabricRegionalDevices.registerMixingBowl(molcajete);

        var taqueria = registerStall("taqueria");
        var aguasFrescas = registerStall("aguas_frescas");
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, StallInventory.ID,
            FabricBlockEntityTypeBuilder.create(StallInventory::new, taqueria, aguasFrescas).build());
        UseBlockCallback.EVENT.register(StallInteractions::use);

        var papelPicado = Registry.register(BuiltInRegistries.BLOCK, MexicoCreativeTab.ID.withPath("papel_picado"),
            new PapelPicadoBlock(BlockBehaviour.Properties.of().strength(0.1F).sound(SoundType.WOOL)
                .noCollission().pushReaction(PushReaction.DESTROY)));
        var pinata = Registry.register(BuiltInRegistries.BLOCK, MexicoCreativeTab.ID.withPath("pinata"),
            new PinataBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL)
                .noCollission().pushReaction(PushReaction.DESTROY)));
        Registry.register(BuiltInRegistries.ITEM, MexicoCreativeTab.ID.withPath("papel_picado"),
            new BlockItem(papelPicado, new Item.Properties()));
        Registry.register(BuiltInRegistries.ITEM, MexicoCreativeTab.ID.withPath("pinata"),
            new BlockItem(pinata, new Item.Properties()));
        Registry.register(BuiltInRegistries.ITEM, MexicanMenuItem.VARIANT.location(), new MexicanMenuItem());
        ServerChunkEvents.CHUNK_LOAD.register(PapelPicadoBlock::onChunkLoad);

        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, RawEloteRecipe.ID, RawEloteRecipe.SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, EsquitesRecipe.ID, EsquitesRecipe.SERIALIZER);
        var jamaica = Registry.register(BuiltInRegistries.ITEM,
            MexicoCreativeTab.ID.withPath("agua_de_jamaica"), new JamaicaItem());
        var horchata = Registry.register(BuiltInRegistries.ITEM,
            MexicoCreativeTab.ID.withPath("agua_de_horchata"), new BottledDrinkItem());
        var esquites = register("esquites", new Item.Properties().stacksTo(16).food(EsquitesFood.properties()));
        var rawTamale = register("raw_tamale", new Item.Properties());
        var tamale = register("tamale", new Item.Properties().food(TamaleFood.properties()));
        var rawQuesadilla = register("raw_quesadilla", new Item.Properties());
        var quesadilla = register("quesadilla", new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(4).saturationModifier(0.8F)
                .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0), 1.0F).build()));
        var rawElote = register("raw_elote", new Item.Properties());
        var elote = register("elote", new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(6).saturationModifier(0.6F)
                .effect(new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 0), 1.0F).build()));
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS)
            .register(entries -> {
                entries.accept(elote);
                entries.accept(quesadilla);
                entries.accept(tamale);
                entries.accept(esquites);
                entries.accept(horchata);
                entries.accept(jamaica);
            });
        var eloteSauce = register("elote_sauce", new Item.Properties());
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.INGREDIENTS)
            .register(entries -> {
                entries.accept(eloteSauce);
                entries.accept(rawElote);
                entries.accept(rawQuesadilla);
                entries.accept(rawTamale);
            });
        register("al_pastor_marinade", new Item.Properties());
        register("marinated_pork", new Item.Properties());
        register("sliced_al_pastor", new Item.Properties());
        register("tacos_al_pastor", new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(8).saturationModifier(0.3F)
                .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0), 1.0F).build()));
        var outfitMaterials = new HashMap<String, Holder<ArmorMaterial>>();
        for (String material : MexicoOutfits.MATERIALS) {
            outfitMaterials.put(material, Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL,
                MexicoOutfits.id(material), MexicoOutfits.material(material)));
        }
        for (MexicoOutfits.Piece piece : MexicoOutfits.PIECES) {
            Registry.register(BuiltInRegistries.ITEM, MexicoOutfits.id(piece.path()),
                piece.create(outfitMaterials.get(piece.material())));
        }
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MexicoCreativeTab.ID,
            MexicoCreativeTab.build(FabricItemGroup.builder()));
    }

    private static StallBlock registerStall(String path) {
        var id = MexicoCreativeTab.ID.withPath(path);
        var block = Registry.register(BuiltInRegistries.BLOCK, id, StallBlock.create());
        Registry.register(BuiltInRegistries.ITEM, id, new StallItem(block));
        return block;
    }

    private static Item register(String name, Item.Properties properties) {
        return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath("streetfood_mexico", name),
                new Item(properties));
    }
}
