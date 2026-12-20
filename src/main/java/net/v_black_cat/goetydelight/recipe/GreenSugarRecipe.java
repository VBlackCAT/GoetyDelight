package net.v_black_cat.goetydelight.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import net.v_black_cat.goetydelight.item.ModItems;

/**
 * 翡翠糖粉：大锤 + 觉醒绿宝石 + 玉，无序合成；消耗大锤 1 点耐久，一次产出 3 份。
 */
public class GreenSugarRecipe extends CustomRecipe {
    private static final int RESULT_COUNT = 3;

    public GreenSugarRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        int hammer = 0;
        int emerald = 0;
        int jade = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (isHammer(stack)) {
                hammer++;
            } else if (isItem(stack, "goety:magic_emerald")) {
                emerald++;
            } else if (isItem(stack, "goety:jade")) {
                jade++;
            } else {
                return false;
            }
        }
        return hammer == 1 && emerald == 1 && jade == 1;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        return new ItemStack(ModItems.GREEN_SUGAR.get(), RESULT_COUNT);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return new ItemStack(ModItems.GREEN_SUGAR.get(), RESULT_COUNT);
    }

    /**
     * 提供给 JEI 展示的无序配方原料列表；实际匹配仍由 {@link #matches} 处理。
     */
    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        addIngredient(ingredients, "goety:great_hammer");
        addIngredient(ingredients, "goety:magic_emerald");
        addIngredient(ingredients, "goety:jade");
        return ingredients;
    }

    private static void addIngredient(NonNullList<Ingredient> ingredients, String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        if (item != null) {
            ingredients.add(Ingredient.of(item));
        }
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!isHammer(stack)) {
                continue;
            }
            int damage = stack.getDamageValue() + 1;
            if (damage < stack.getMaxDamage()) {
                ItemStack copy = stack.copy();
                copy.setCount(1);
                copy.setDamageValue(damage);
                remaining.set(i, copy);
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.GREEN_SUGAR.get();
    }

    private static boolean isHammer(ItemStack stack) {
        return isItem(stack, "goety:great_hammer") && stack.isDamageableItem();
    }

    private static boolean isItem(ItemStack stack, String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item != null && stack.is(item);
    }
}
