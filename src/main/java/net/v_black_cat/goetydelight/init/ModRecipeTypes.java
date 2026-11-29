package net.v_black_cat.goetydelight.init;

import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.recipe.WorkstationCookingRecipe;

public class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_TYPE, GoetyDelight.MODID);

    /** 带工作方块/灵魂消耗要求的农夫乐事锅配方（诅咒金属锅、亡灵注入锅）。 */
    public static final DeferredHolder<RecipeType<?>, RecipeType<WorkstationCookingRecipe>> WORKSTATION_COOKING =
            RECIPE_TYPES.register("workstation_cooking", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return GoetyDelight.MODID + ":workstation_cooking";
                }
            });

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
    }
}