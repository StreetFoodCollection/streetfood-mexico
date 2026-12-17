package com.streetfood.mexico;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

public final class MexicoCreativeTab {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("streetfood_mexico", "mexico");
    private static final List<String> PUBLIC_ITEMS = List.of(
        "al_pastor_marinade", "marinated_pork", "sliced_al_pastor", "tacos_al_pastor",
        "elote_sauce", "raw_elote", "elote", "raw_quesadilla", "quesadilla", "raw_tamale", "tamale", "esquites", "agua_de_horchata", "agua_de_jamaica", "mexican_token", "fogon", "molcajete", "taqueria", "aguas_frescas", "papel_picado", "pinata", "mexican_menu"
    );

    private MexicoCreativeTab() {}

    public static CreativeModeTab build(CreativeModeTab.Builder builder) {
        return builder.title(Component.translatable("itemGroup.streetfood_mexico.mexico"))
            .icon(() -> BuiltInRegistries.ITEM.get(ID.withPath("tacos_al_pastor")).getDefaultInstance())
            .displayItems((parameters, output) -> {
                PUBLIC_ITEMS.forEach(path -> output.accept(BuiltInRegistries.ITEM.get(ID.withPath(path))));
                MexicoOutfits.PIECES.forEach(piece -> output.accept(piece.item()));
            })
            .build();
    }
}
