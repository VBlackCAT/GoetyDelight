package net.v_black_cat.goetydelight.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.block.CanOfCandySlots;
import net.v_black_cat.goetydelight.item.CanOfCandyBlockItem;

public class CanOfCandyRecipe extends CustomRecipe {
    public CanOfCandyRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        ItemStack can = ItemStack.EMPTY;
        ItemStack candy = ItemStack.EMPTY;
        int nonEmpty = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            nonEmpty++;
            if (stack.getItem() instanceof CanOfCandyBlockItem) {
                if (!can.isEmpty()) {
                    return false;
                }
                can = stack;
            } else if (CandyType.fromStack(stack) != null) {
                if (!candy.isEmpty()) {
                    return false;
                }
                candy = stack;
            } else {
                return false;
            }
        }
        if (nonEmpty != 2 || can.isEmpty() || candy.isEmpty()) {
            return false;
        }
        return getSpace(can) > 0;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack can = findCan(container);
        ItemStack candy = findCandy(container);
        if (can.isEmpty() || candy.isEmpty()) {
            return ItemStack.EMPTY;
        }
        CandyType type = CandyType.fromStack(candy);
        if (type == null) {
            return ItemStack.EMPTY;
        }
        CandyType[] candies = CanOfCandyBlockItem.getCandies(can);
        int used = Math.min(candy.getCount(), getSpace(can));
        int added = 0;
        for (int i = 0; i < candies.length && added < used; i++) {
            if (candies[i] == null) {
                candies[i] = type;
                added++;
            }
        }
        ItemStack result = can.copyWithCount(1);
        CanOfCandyBlockItem.setCandies(result, candies);
        result.getOrCreateTag().putInt("CraftUsed", used);
        return result;
    }

    private static int getSpace(ItemStack can) {
        int used = 0;
        for (CandyType type : CanOfCandyBlockItem.getCandies(can)) {
            if (type != null) {
                used++;
            }
        }
        return CanOfCandySlots.CAPACITY - used;
    }

    private static ItemStack findCan(CraftingContainer container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.getItem() instanceof CanOfCandyBlockItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack findCandy(CraftingContainer container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (CandyType.fromStack(stack) != null) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CAN_OF_CANDY.get();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }
}
