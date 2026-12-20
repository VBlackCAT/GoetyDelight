package net.v_black_cat.goetydelight.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.CursedIngotPotBlockEntity;
import net.v_black_cat.goetydelight.compat.CompatManager;
import net.v_black_cat.goetydelight.init.ModBlocks;
import net.v_black_cat.goetydelight.item.ItemBlackList;
import net.v_black_cat.goetydelight.recipe.GreenSugarRecipe;
import net.v_black_cat.goetydelight.recipe.WorkstationCookingRecipe;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * JEI 分区：
 * <ul>
 *     <li>诅咒烹饪：农夫乐事普通锅配方 + 诅咒金属锅专属配方；</li>
 *     <li>神灵烹饪：农夫乐事锅、诅咒金属锅和天启锅专属配方；</li>
 *     <li>神灵烹饪：亡灵火炉：由 goety:brazier 转换而来的天启锅配方。</li>
 * </ul>
 */
@JeiPlugin
public class GoetyDelightJeiPlugin implements IModPlugin {

    public static final RecipeType<RecipeHolder<CookingPotRecipe>> CURSED_COOKING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "cursed_cooking"));
    public static final RecipeType<RecipeHolder<CookingPotRecipe>> CURSED_BRAZIER =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "cursed_brazier"));
    public static final RecipeType<RecipeHolder<CookingPotRecipe>> APOCALYPTIUM_COOKING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "apocalyptium_cooking"));
    public static final RecipeType<RecipeHolder<CookingPotRecipe>> APOCALYPTIUM_BRAZIER =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "apocalyptium_brazier"));

    private IJeiRuntime jeiRuntime;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "jei");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.jeiRuntime = runtime;
        hideRegistryHiddenItems();
    }

    @Override
    public void onRuntimeUnavailable() {
        this.jeiRuntime = null;
    }

    private void hideRegistryHiddenItems() {
        if (this.jeiRuntime == null) {
            return;
        }
        Set<Item> hiddenItems = new HashSet<>(ItemBlackList.getRegistryHiddenItems());
        if (hiddenItems.isEmpty()) {
            return;
        }
        List<ItemStack> hiddenStacks = new ArrayList<>();
        for (ItemStack stack : this.jeiRuntime.getIngredientManager().getAllItemStacks()) {
            if (!stack.isEmpty() && hiddenItems.contains(stack.getItem())) {
                hiddenStacks.add(stack);
            }
        }
        if (!hiddenStacks.isEmpty()) {
            this.jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(
                    mezz.jei.api.constants.VanillaTypes.ITEM_STACK, hiddenStacks);
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        registration.addRecipeCategories(new WorkstationCookingRecipeCategory(
                guiHelper,
                CURSED_COOKING,
                guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.CURSED_INGOT_POT.get())),
                Component.translatable("jei.goetydelight.cursed_cooking")
        ));
        registration.addRecipeCategories(new WorkstationCookingRecipeCategory(
                guiHelper,
                CURSED_BRAZIER,
                guiHelper.createDrawableItemStack(infusedCursedPot()),
                Component.translatable("jei.goetydelight.cursed_brazier"),
                true
        ));

        if (CompatManager.isGoetyRevelationLoaded()) {
            ApocCategory.addCategories(registration, guiHelper);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        List<RecipeHolder<CookingPotRecipe>> farmerCooking = new ArrayList<>();
        List<RecipeHolder<CookingPotRecipe>> cursed = new ArrayList<>();
        List<RecipeHolder<CookingPotRecipe>> apocalyptium = new ArrayList<>();
        List<RecipeHolder<CookingPotRecipe>> brazier = new ArrayList<>();

        for (RecipeHolder<?> recipeObject : level.getRecipeManager().getRecipes()) {
            if (!(recipeObject.value() instanceof CookingPotRecipe recipe)) {
                continue;
            }
            RecipeHolder<CookingPotRecipe> holder = new RecipeHolder<>(recipeObject.id(), recipe);

            if (recipe instanceof WorkstationCookingRecipe workstationRecipe) {
                if (workstationRecipe.isCursedIngotPot()) {
                    cursed.add(holder);
                } else if (workstationRecipe.isApocalyptiumPot()) {
                    if (recipeObject.id().getPath().startsWith("necrotic_brazier/")) {
                        brazier.add(holder);
                    } else {
                        apocalyptium.add(holder);
                    }
                }
                continue;
            }

            // 原版农夫乐事锅配方：归入诅咒烹饪/神灵烹饪的基础内容。
            if (recipe.getType() == ModRecipeTypes.COOKING.get()) {
                farmerCooking.add(holder);
            }
        }

        // 诅咒烹饪：农夫乐事锅 + 诅咒金属锅专属
        List<RecipeHolder<CookingPotRecipe>> cursedRecipes = new ArrayList<>(farmerCooking);
        cursedRecipes.addAll(cursed);
        if (!cursedRecipes.isEmpty()) {
            registration.addRecipes(CURSED_COOKING, cursedRecipes);
        }
        if (!brazier.isEmpty()) {
            registration.addRecipes(CURSED_BRAZIER, brazier);
        }

        if (CompatManager.isGoetyRevelationLoaded()) {
            // 神灵烹饪：在诅咒烹饪基础上追加天启锅专属（不含亡灵火炉）
            List<RecipeHolder<CookingPotRecipe>> apocRecipes = new ArrayList<>(cursedRecipes);
            apocRecipes.addAll(apocalyptium);
            if (!apocRecipes.isEmpty()) {
                registration.addRecipes(APOCALYPTIUM_COOKING, apocRecipes);
            }
            if (!brazier.isEmpty()) {
                registration.addRecipes(APOCALYPTIUM_BRAZIER, brazier);
            }
        }
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        // 翡翠糖粉是 CustomRecipe，JEI 不会把它当成普通无序配方显示；
        // 注册扩展后它会出现在原版工作台分类里，和 Goety 的贤者之石合成一样。
        registration.getCraftingCategory().addExtension(
                GreenSugarRecipe.class, new GreenSugarExtension());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(ModBlocks.CURSED_INGOT_POT.get()), CURSED_COOKING);
        registration.addRecipeCatalyst(infusedCursedPot(), CURSED_BRAZIER);

        if (CompatManager.isGoetyRevelationLoaded()) {
            ApocCategory.addCatalysts(registration);
        }
    }

    private static final class GreenSugarExtension implements ICraftingCategoryExtension<GreenSugarRecipe> {

        @Override
        public void setRecipe(RecipeHolder<GreenSugarRecipe> recipeHolder,
                              IRecipeLayoutBuilder builder,
                              ICraftingGridHelper craftingGridHelper,
                              IFocusGroup focuses) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            GreenSugarRecipe recipe = recipeHolder.value();
            List<List<ItemStack>> inputs = new ArrayList<>();
            for (Ingredient ingredient : recipe.getIngredients()) {
                inputs.add(List.of(ingredient.getItems()));
            }
            ItemStack result = recipe.getResultItem(level.registryAccess());
            craftingGridHelper.createAndSetOutputs(builder, List.of(result));
            // 0x0 让 JEI 使用无序配方布局。
            craftingGridHelper.createAndSetInputs(builder, inputs, 0, 0);
        }
    }

    private static ItemStack infusedCursedPot() {
        ItemStack stack = new ItemStack(ModBlocks.CURSED_INGOT_POT.get());
        CursedIngotPotBlockEntity.setNecroticTag(stack);
        return stack;
    }

    private static ItemStack apocalyptiumPot() {
        return new ItemStack(ModBlocks.APOCALYPTIUM_POT.get());
    }

    private static ItemStack necroBrazierIcon() {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("goety", "necro_brazier"));
        return item == null ? apocalyptiumPot() : new ItemStack(item);
    }

    /**
     * 类隔离：未安装 goety_revelation 时不要解析天启锅相关类。
     */
    private static final class ApocCategory {
        static void addCategories(IRecipeCategoryRegistration registration, IGuiHelper guiHelper) {
            registration.addRecipeCategories(
                    new WorkstationCookingRecipeCategory(
                            guiHelper,
                            APOCALYPTIUM_COOKING,
                            guiHelper.createDrawableItemStack(apocalyptiumPot()),
                            Component.translatable("jei.goetydelight.apocalyptium_cooking")
                    ),
                    new WorkstationCookingRecipeCategory(
                            guiHelper,
                            APOCALYPTIUM_BRAZIER,
                            guiHelper.createDrawableItemStack(necroBrazierIcon()),
                            Component.translatable("jei.goetydelight.apocalyptium_brazier")
                    )
            );
        }

        static void addCatalysts(IRecipeCatalystRegistration registration) {
            ItemStack apocPot = apocalyptiumPot();
            registration.addRecipeCatalyst(apocPot, APOCALYPTIUM_COOKING);
            registration.addRecipeCatalyst(apocPot, APOCALYPTIUM_BRAZIER);
        }
    }
}
