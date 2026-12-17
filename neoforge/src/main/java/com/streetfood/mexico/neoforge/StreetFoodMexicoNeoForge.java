package com.streetfood.mexico.neoforge;

import com.streetfood.mexico.MexicoFireworks;
import com.streetfood.mexico.StallBlock;
import com.streetfood.mexico.MexicanMenuItem;
import com.streetfood.mexico.PapelPicadoBlock;
import com.streetfood.mexico.PinataBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.event.level.ChunkEvent;
import com.streetfood.mexico.StallInventory;
import com.streetfood.mexico.StallItem;
import com.streetfood.mexico.StallInteractions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import com.streetfood.core.content.ModContent;
import com.streetfood.core.content.StoveBlock;
import com.streetfood.core.content.MixingBowlBlock;
import com.streetfood.mexico.RegionalDevices;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import com.streetfood.core.content.CountryTokenBlock;
import com.streetfood.core.neoforge.NeoForgeCountryTokenItem;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("streetfood_mexico")
public final class StreetFoodMexicoNeoForge {
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "streetfood_mexico");
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("streetfood_mexico");
    private static final DeferredBlock<CountryTokenBlock> MEXICAN_TOKEN = BLOCKS.register("mexican_token",
        () -> new CountryTokenBlock(BlockBehaviour.Properties.of().strength(0.5F)));
    private static final DeferredBlock<StoveBlock> FOGON = BLOCKS.register("fogon", RegionalDevices::fogon);
    private static final DeferredBlock<MixingBowlBlock> MOLCAJETE = BLOCKS.register("molcajete", RegionalDevices::molcajete);
    private static final DeferredBlock<StallBlock> TAQUERIA = BLOCKS.register("taqueria", StallBlock::create);
    private static final DeferredBlock<StallBlock> AGUAS_FRESCAS = BLOCKS.register("aguas_frescas", StallBlock::create);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "streetfood_mexico");
    private static final DeferredBlock<PapelPicadoBlock> PAPEL_PICADO = BLOCKS.register("papel_picado",
        () -> new PapelPicadoBlock(BlockBehaviour.Properties.of().strength(0.1F).sound(SoundType.WOOL)
            .noCollission().pushReaction(PushReaction.DESTROY)));
    private static final DeferredBlock<PinataBlock> PINATA = BLOCKS.register("pinata",
        () -> new PinataBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOL)
            .noCollission().pushReaction(PushReaction.DESTROY)));
    private static final DeferredRegister<ArmorMaterial> OUTFIT_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, "streetfood_mexico");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("streetfood_mexico");
    private static final java.util.function.Supplier<Item> ELOTE_SAUCE =
        ITEMS.register("elote_sauce", () -> new Item(new Item.Properties()));

    private static final java.util.function.Supplier<Item> RAW_ELOTE =
        ITEMS.register("raw_elote", () -> new Item(new Item.Properties()));
    private static final java.util.function.Supplier<Item> ELOTE =
        ITEMS.register("elote", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(6).saturationModifier(0.6F)
                .effect(new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 0), 1.0F).build())));
    private static final java.util.function.Supplier<Item> JAMAICA =
        ITEMS.register("agua_de_jamaica", JamaicaItem::new);
    private static final java.util.function.Supplier<Item> HORCHATA =
        ITEMS.register("agua_de_horchata", BottledDrinkItem::new);
    private static final java.util.function.Supplier<Item> ESQUITES =
        ITEMS.register("esquites", () -> new Item(new Item.Properties().stacksTo(16).food(EsquitesFood.properties())));
    private static final java.util.function.Supplier<Item> RAW_TAMALE =
        ITEMS.register("raw_tamale", () -> new Item(new Item.Properties()));
    private static final java.util.function.Supplier<Item> TAMALE =
        ITEMS.register("tamale", () -> new Item(new Item.Properties().food(TamaleFood.properties())));
    private static final java.util.function.Supplier<Item> RAW_QUESADILLA =
        ITEMS.register("raw_quesadilla", () -> new Item(new Item.Properties()));
    private static final java.util.function.Supplier<Item> QUESADILLA =
        ITEMS.register("quesadilla", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(4).saturationModifier(0.8F)
                .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0), 1.0F).build())));
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, "streetfood_mexico");

    static {
        var outfitMaterials = new HashMap<String, Holder<ArmorMaterial>>();
        for (String material : MexicoOutfits.MATERIALS) {
            outfitMaterials.put(material, OUTFIT_MATERIALS.register(material, () -> MexicoOutfits.material(material)));
        }
        for (MexicoOutfits.Piece piece : MexicoOutfits.PIECES) {
            ITEMS.register(piece.path(), () -> piece.create(outfitMaterials.get(piece.material())));
        }
        BLOCK_ENTITIES.register(StallInventory.ID.getPath(), () ->
            BlockEntityType.Builder.of(StallInventory::new, TAQUERIA.get(), AGUAS_FRESCAS.get()).build(null));
        ITEMS.register("taqueria", () -> new StallItem(TAQUERIA.get()));
        ITEMS.register("aguas_frescas", () -> new StallItem(AGUAS_FRESCAS.get()));
        ITEMS.registerSimpleBlockItem(PAPEL_PICADO);
        ITEMS.registerSimpleBlockItem(PINATA);
        ITEMS.register("mexican_menu", MexicanMenuItem::new);
        ITEMS.registerSimpleBlockItem(FOGON);
        ITEMS.registerSimpleBlockItem(MOLCAJETE);
        ITEMS.register("mexican_token", () -> new NeoForgeCountryTokenItem(MEXICAN_TOKEN.get(), new Item.Properties()));
        RECIPE_SERIALIZERS.register(RawEloteRecipe.ID.getPath(), () -> RawEloteRecipe.SERIALIZER);
        RECIPE_SERIALIZERS.register(EsquitesRecipe.ID.getPath(), () -> EsquitesRecipe.SERIALIZER);
        ITEMS.register("al_pastor_marinade", () -> new Item(new Item.Properties()));
        ITEMS.register("marinated_pork", () -> new Item(new Item.Properties()));
        ITEMS.register("sliced_al_pastor", () -> new Item(new Item.Properties()));
        ITEMS.register("tacos_al_pastor", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(8).saturationModifier(0.3F)
                .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0), 1.0F).build())));
    }

    public StreetFoodMexicoNeoForge(IEventBus bus) {
        MexicoFireworks.register();
        BLOCKS.register(bus);
        bus.addListener((BlockEntityTypeAddBlocksEvent event) -> {
            event.modify(ModContent.STOVE_ENTITY.get(), FOGON.get());
            event.modify(ModContent.MIXING_BOWL_ENTITY.get(), MOLCAJETE.get());
        });
        OUTFIT_MATERIALS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        NeoForge.EVENT_BUS.addListener((ChunkEvent.Load event) -> {
            if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
                PapelPicadoBlock.onChunkLoad(level, chunk);
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerInteractEvent.RightClickBlock event) -> {
            if (event.getUseBlock() == TriState.FALSE) return;
            var result = StallInteractions.use(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
            if (result != InteractionResult.PASS) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            }
        });
        TABS.register(MexicoCreativeTab.ID.getPath(), () -> MexicoCreativeTab.build(CreativeModeTab.builder()));
        TABS.register(bus);
        RECIPE_SERIALIZERS.register(bus);
        bus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.INGREDIENTS) {
                event.accept(ELOTE_SAUCE.get());
                event.accept(RAW_ELOTE.get());
                event.accept(RAW_QUESADILLA.get());
                event.accept(RAW_TAMALE.get());
            } else if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS) {
                event.accept(ELOTE.get());
                event.accept(QUESADILLA.get());
                event.accept(TAMALE.get());
                event.accept(ESQUITES.get());
                event.accept(HORCHATA.get());
                event.accept(JAMAICA.get());
            }
        });
    }
}
