package net.v_black_cat.goetydelight.recipe;

import com.Polarice3.Goety.common.crafting.BrazierRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 在服务端启动后，把两类配方转换成带工作方块要求的配方：
 * <ul>
 *     <li>goetydelight 的 cooking 配方中，含 {@code goety:unholy_blood} 的 -> 诅咒金属锅；</li>
 *     <li>goety:brazier 配方 -> 亡灵注入锅（诅咒金属锅注入后）可用的配方。</li>
 * </ul>
 * 诅咒金属锅注入亡灵之力后，即可烹饪亡灵火炉（brazier）配方。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public final class WorkstationRecipeManager {

    private static final ResourceLocation UNHOLY_BLOOD =
            ResourceLocation.fromNamespaceAndPath("goety", "unholy_blood");

    private WorkstationRecipeManager() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        convert(event.getServer().getRecipeManager(), event.getServer().registryAccess());
    }

    /**
     * 数据包同步前执行转换，覆盖服务端启动后的首次同步以及 /reload 后的再次同步。
     * 此时标签已经由 updateRegistryTags() 绑定到注册表，配方原料解析不会再拿到空标签。
     */
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        var server = event.getPlayerList().getServer();
        convert(server.getRecipeManager(), server.registryAccess());
    }

    private static void convert(RecipeManager recipeManager, HolderLookup.Provider registries) {
        List<RecipeHolder<?>> convertedRecipes = new ArrayList<>();
        Set<ResourceLocation> ids = new HashSet<>();
        boolean changed = false;

        // 1) 含不洁之血的 goetydelight 烹饪配方 -> 诅咒金属锅专属配方
        for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
            Recipe<?> recipe = holder.value();
            ids.add(holder.id());

            if (recipe instanceof WorkstationCookingRecipe) {
                convertedRecipes.add(holder);
                continue;
            }

            if (recipe instanceof CookingPotRecipe cookingPotRecipe
                    && holder.id().getNamespace().equals(GoetyDelight.MODID)
                    && containsUnholyBlood(cookingPotRecipe)) {
                WorkstationCookingRecipe converted = new WorkstationCookingRecipe(
                        cookingPotRecipe.getGroup(),
                        cookingPotRecipe.getRecipeBookTab(),
                        cookingPotRecipe.getIngredients(),
                        cookingPotRecipe.getResultItem(registries).copy(),
                        cookingPotRecipe.getOutputContainer() == null
                                ? ItemStack.EMPTY : cookingPotRecipe.getOutputContainer().copy(),
                        cookingPotRecipe.getExperience(),
                        cookingPotRecipe.getCookTime(),
                        WorkstationCookingRecipe.CURSED_INGOT_POT,
                        0
                );
                convertedRecipes.add(new RecipeHolder<>(holder.id(), converted));
                changed = true;
                continue;
            }

            convertedRecipes.add(holder);
        }

        // 2) Goety 亡灵火炉（brazier）配方 -> 亡灵注入锅配方
        for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
            if (!(holder.value() instanceof BrazierRecipe brazierRecipe)) {
                continue;
            }

            NonNullList<Ingredient> ingredients = brazierRecipe.getIngredients();
            if (ingredients.isEmpty() || ingredients.size() > CookingPotRecipe.INPUT_SLOTS) {
                continue;
            }

            ItemStack resultStack = brazierRecipe.getResultItem(registries).copy();
            if (resultStack.isEmpty()) {
                continue;
            }

            ResourceLocation sourceId = holder.id();
            String recipePath = sourceId.getNamespace() + "_" + sourceId.getPath().replace('/', '_');
            ResourceLocation generatedId = ResourceLocation.fromNamespaceAndPath(
                    GoetyDelight.MODID, "necrotic_brazier/" + recipePath);
            if (!ids.add(generatedId)) {
                continue;
            }

            int soulCost = Math.max(1, brazierRecipe.getSoulCost());
            int cookTime = Math.max(1, soulCost / 5);
            float experience = soulCost / 2.0F;

            convertedRecipes.add(new RecipeHolder<>(generatedId, new WorkstationCookingRecipe(
                    "brazier",
                    CookingPotRecipeBookTab.MISC,
                    ingredients,
                    resultStack,
                    ItemStack.EMPTY,
                    experience,
                    cookTime,
                    WorkstationCookingRecipe.APOCALYPTIUM_COOKING_POT,
                    soulCost
            )));
            changed = true;
        }

        if (changed) {
            recipeManager.replaceRecipes(convertedRecipes);
            GoetyDelight.LOGGER.info("[workstation] 已生成带工作方块限制的烹饪/亡灵火炉配方");
        }
    }

    private static boolean containsUnholyBlood(CookingPotRecipe recipe) {
        for (Ingredient ingredient : recipe.getIngredients()) {
            for (ItemStack stack : ingredient.getItems()) {
                if (UNHOLY_BLOOD.equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                    return true;
                }
            }
        }
        return false;
    }
}
