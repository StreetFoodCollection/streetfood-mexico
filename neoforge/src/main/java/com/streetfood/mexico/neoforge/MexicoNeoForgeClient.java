package com.streetfood.mexico.neoforge;

import com.streetfood.mexico.MexicoCreativeTab;
import com.streetfood.mexico.MexicoOutfits;
import com.streetfood.mexico.client.FogonOutline;
import com.streetfood.mexico.client.OutfitHatModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = "streetfood_mexico", dist = Dist.CLIENT)
public final class MexicoNeoForgeClient {
    public MexicoNeoForgeClient(IEventBus bus) {
        NeoForge.EVENT_BUS.addListener((RenderHighlightEvent.Block event) -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            var pos = event.getTarget().getBlockPos();
            if (!level.getWorldBorder().isWithinBounds(pos)) return;
            var state = level.getBlockState(pos);
            if (!FogonOutline.matches(state)) return;
            var camera = event.getCamera().getPosition();
            FogonOutline.draw(state, pos, event.getPoseStack(),
                event.getMultiBufferSource().getBuffer(RenderType.lines()), camera.x, camera.y, camera.z);
            event.setCanceled(true);
        });
        bus.addListener((RegisterClientExtensionsEvent event) -> {
            for (var hat : OutfitHatModel.HATS) {
                var model = hat.bake();
                event.registerItem(new IClientItemExtensions() {
                    @Override
                    public Model getGenericArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                      HumanoidModel<?> original) {
                        return model.posedLike(entity, original);
                    }
                }, BuiltInRegistries.ITEM.get(MexicoOutfits.id(hat.item())));
            }
        });
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            for (String id : new String[] {"mexican_token", "fogon", "taqueria", "aguas_frescas", "papel_picado", "pinata"}) {
                ItemBlockRenderTypes.setRenderLayer(BuiltInRegistries.BLOCK.get(MexicoCreativeTab.ID.withPath(id)),
                    RenderType.cutout());
            }
        }));
    }
}
