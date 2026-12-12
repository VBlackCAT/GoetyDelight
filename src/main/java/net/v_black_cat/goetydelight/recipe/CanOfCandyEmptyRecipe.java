package net.v_black_cat.goetydelight.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.item.CanOfCandyBlockItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Empty a candy jar in the crafting grid: a jar that still holds candies turns back into an empty
 * jar, and every candy inside is handed back at once (one stack per candy type).
 */
public class CanOfCandyEmptyRecipe extends CustomRecipe {
    public CanOfCandyEmptyRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        ItemStack can = ItemStack.EMPTY;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!(stack.getItem() instanceof CanOfCandyBlockItem) || !can.isEmpty()) {
                return false;
            }
            can = stack;
        }
        return !can.isEmpty() && CanOfCandyBlockItem.hasCandy(can);
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack can = findCan(container);
        if (can.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = can.copyWithCount(1);
        if (result.getTag() != null) {
            result.getTag().remove(CanOfCandyBlockItem.TAG_CANDIES);
            // Keep the empty jar identical to a freshly made one so the two stack together.
            if (result.getTag().isEmpty()) {
                result.setTag(null);
            }
        }
        return result;
    }

    /**
     * The candies are handed over as "remaining items" so that taking the empty jar out of the
     * result slot puts every stored candy straight into the crafting grid (vanilla moves them to
     * the player's inventory / drops them when the grid is closed).
     */
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        int canSlot = -1;
        ItemStack can = ItemStack.EMPTY;
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).getItem() instanceof CanOfCandyBlockItem) {
                canSlot = i;
                can = container.getItem(i);
                break;
            }
        }
        if (canSlot < 0) {
            return remaining;
        }

        CandyType[] stored = CanOfCandyBlockItem.getCandies(can);
        List<ItemStack> loot = new ArrayList<>();
        for (CandyType type : CandyType.values()) {
            int count = 0;
            for (CandyType candy : stored) {
                if (candy == type) {
                    count++;
                }
            }
            if (count > 0) {
                ItemStack stack = type.createStack();
                stack.setCount(count);
                loot.add(stack);
            }
        }
        if (loot.isEmpty()) {
            return remaining;
        }

        List<Integer> freeSlots = new ArrayList<>();
        freeSlots.add(canSlot);
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (i != canSlot && container.getItem(i).isEmpty()) {
                freeSlots.add(i);
            }
        }
        for (int i = 0; i < loot.size() && i < freeSlots.size(); i++) {
            remaining.set(freeSlots.get(i), loot.get(i));
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CAN_OF_CANDY_EMPTY.get();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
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
}
