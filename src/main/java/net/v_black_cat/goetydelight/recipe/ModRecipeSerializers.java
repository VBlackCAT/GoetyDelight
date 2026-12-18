package net.v_black_cat.goetydelight.recipe;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.DollEntityCraftingRecipe;
import net.v_black_cat.goetydelight.recipe.CanOfCandyRecipe;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, GoetyDelight.MODID);

    public static final RegistryObject<RecipeSerializer<CanOfCandyRecipe>> CAN_OF_CANDY =
            SERIALIZERS.register("can_of_candy", () -> new SimpleCraftingRecipeSerializer<>(CanOfCandyRecipe::new));

    public static final RegistryObject<RecipeSerializer<CanOfCandyEmptyRecipe>> CAN_OF_CANDY_EMPTY =
            SERIALIZERS.register("can_of_candy_empty", () -> new SimpleCraftingRecipeSerializer<>(CanOfCandyEmptyRecipe::new));

    public static final RegistryObject<RecipeSerializer<GreenSugarRecipe>> GREEN_SUGAR =
            SERIALIZERS.register("green_sugar", () -> new SimpleCraftingRecipeSerializer<>(GreenSugarRecipe::new));

    public static final RegistryObject<RecipeSerializer<?>> POTION_AMPLIFIER =
            SERIALIZERS.register("potion_amplifier", () -> new PotionAmplifierRecipe.Serializer());

    public static final RegistryObject<RecipeSerializer<?>> RECRAFT_BOAT_PLATE =
            SERIALIZERS.register("recraft_boat_plate", () -> new RecraftBoatPlate.Serializer());

    public static final RegistryObject<RecipeSerializer<DollEntityCraftingRecipe>> DOLL_ENTITY_CRAFTING = SERIALIZERS.register("doll_entity_crafting",
            () -> new SimpleCraftingRecipeSerializer<>(DollEntityCraftingRecipe::new));

    public static final RegistryObject<RecipeSerializer<TenThousandPoisonFeastRecipe>> TEN_THOUSAND_POISON_FEAST =
            SERIALIZERS.register("ten_thousand_poison_feast",
                    () -> new SimpleCraftingRecipeSerializer<>(TenThousandPoisonFeastRecipe::new));

    public static final RegistryObject<RecipeSerializer<WorkstationCookingRecipe>> WORKSTATION_COOKING =
            SERIALIZERS.register("workstation_cooking", WorkstationCookingRecipe.Serializer::new);
}