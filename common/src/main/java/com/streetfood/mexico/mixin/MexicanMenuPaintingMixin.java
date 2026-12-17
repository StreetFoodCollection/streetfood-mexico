package com.streetfood.mexico.mixin;

import com.streetfood.mexico.MexicanMenuItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Painting.class)
abstract class MexicanMenuPaintingMixin {
    @ModifyArg(method = "dropItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/decoration/Painting;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemLike mexico$dropMenu(ItemLike vanilla) {
        return mexico$isMenu() ? BuiltInRegistries.ITEM.get(MexicanMenuItem.VARIANT.location()) : vanilla;
    }

    @Inject(method = "getPickResult", at = @At("HEAD"), cancellable = true)
    private void mexico$pickMenu(CallbackInfoReturnable<ItemStack> callback) {
        if (mexico$isMenu()) callback.setReturnValue(new ItemStack(BuiltInRegistries.ITEM.get(MexicanMenuItem.VARIANT.location())));
    }

    private boolean mexico$isMenu() {
        return ((Painting) (Object) this).getVariant().is(MexicanMenuItem.VARIANT);
    }
}
