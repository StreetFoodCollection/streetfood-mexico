package com.streetfood.mexico.fabric;

import com.streetfood.mexico.MexicoCreativeTab;
import com.streetfood.mexico.MexicoOutfits;
import com.streetfood.mexico.client.FogonOutline;
import com.streetfood.mexico.client.OutfitHatModel;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class MexicoFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WorldRenderEvents.BLOCK_OUTLINE.register((context, outline) -> {
            if (!FogonOutline.matches(outline.blockState())) return true;
            FogonOutline.draw(outline.blockState(), outline.blockPos(), context.matrixStack(),
                outline.vertexConsumer(), outline.cameraX(), outline.cameraY(), outline.cameraZ());
            return false;
        });
        for (var hat : OutfitHatModel.HATS) {
            var model = hat.bake();
            ArmorRenderer.register((poses, buffers, stack, entity, slot, light, original) ->
                ArmorRenderer.renderPart(poses, buffers, light, stack, model.posedLike(entity, original), hat.texture()),
                BuiltInRegistries.ITEM.get(MexicoOutfits.id(hat.item())));
        }
        for (String id : new String[] {"mexican_token", "fogon", "taqueria", "aguas_frescas", "papel_picado", "pinata"}) {
            BlockRenderLayerMap.INSTANCE.putBlock(BuiltInRegistries.BLOCK.get(MexicoCreativeTab.ID.withPath(id)),
                RenderType.cutout());
        }
    }
}
