package net.v_black_cat.goetydelight.events;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.v_black_cat.goetydelight.init.ModStartupConfig;

public final class EdibleMarbleHandler {

    private static final FoodProperties MARBLE_FOOD = new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(0.5F)
            .build();

    private EdibleMarbleHandler() {
    }

    public static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        if (!ModStartupConfig.isEdibleMarbleEnabled()) {
            return;
        }
        applyFood(event, "goety:marble");
        applyFood(event, "goety:silt_marble_heavy");
    }

    private static void applyFood(ModifyDefaultComponentsEvent event, String itemId) {
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(itemId))
                .ifPresent(item -> event.modify(item,
                        builder -> builder.set(DataComponents.FOOD, MARBLE_FOOD)));
    }
}
