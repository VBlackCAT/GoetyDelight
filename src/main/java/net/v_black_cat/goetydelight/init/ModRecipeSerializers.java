package net.v_black_cat.goetydelight.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.events.recipe.RecraftBoatPlate;
import net.v_black_cat.goetydelight.events.recipe.TenThousandPoisonFeastRecipe;
import net.v_black_cat.goetydelight.init.doll.DollEntityCraftingRecipe;
import net.v_black_cat.goetydelight.recipe.PotionAmplifierRecipe;
import net.v_black_cat.goetydelight.recipe.CanOfCandyEmptyRecipe;
import net.v_black_cat.goetydelight.recipe.CanOfCandyRecipe;
import net.v_black_cat.goetydelight.recipe.WorkstationCookingRecipe;
import net.v_black_cat.goetydelight.recipe.GreenSugarRecipe;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, GoetyDelight.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DollEntityCraftingRecipe>> DOLL_ENTITY_CRAFTING =
            RECIPE_SERIALIZERS.register("doll_entity_crafting",
                    () -> new SimpleCraftingRecipeSerializer<>(DollEntityCraftingRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PotionAmplifierRecipe>> POTION_AMPLIFIER =
            RECIPE_SERIALIZERS.register("potion_amplifier",
                    () -> new SimpleCraftingRecipeSerializer<>(PotionAmplifierRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TenThousandPoisonFeastRecipe>> TEN_THOUSAND_POISON_FEAST =
            RECIPE_SERIALIZERS.register("ten_thousand_poison_feast",
                    () -> new SimpleCraftingRecipeSerializer<>(TenThousandPoisonFeastRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RecraftBoatPlate>> RECRAFT_BOAT_PLATE =
            RECIPE_SERIALIZERS.register("recraft_boat_plate",
                    () -> new SimpleCraftingRecipeSerializer<>(RecraftBoatPlate::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CanOfCandyRecipe>> CAN_OF_CANDY =
            RECIPE_SERIALIZERS.register("can_of_candy",
                    () -> new SimpleCraftingRecipeSerializer<>(CanOfCandyRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CanOfCandyEmptyRecipe>> CAN_OF_CANDY_EMPTY =
            RECIPE_SERIALIZERS.register("can_of_candy_empty",
                    () -> new SimpleCraftingRecipeSerializer<>(CanOfCandyEmptyRecipe::new));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WorkstationCookingRecipe>> WORKSTATION_COOKING =
            RECIPE_SERIALIZERS.register("workstation_cooking", WorkstationCookingRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GreenSugarRecipe>> GREEN_SUGAR =
            RECIPE_SERIALIZERS.register("green_sugar", () -> new SimpleCraftingRecipeSerializer<>(GreenSugarRecipe::new));

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
