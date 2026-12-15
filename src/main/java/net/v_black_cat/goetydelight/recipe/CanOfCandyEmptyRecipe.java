package net.v_black_cat.goetydelight.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.init.ModRecipeSerializers;
import net.v_black_cat.goetydelight.item.CanOfCandyBlockItem;

import java.util.ArrayList;
import java.util.List;

public class CanOfCandyEmptyRecipe extends CustomRecipe {
    public CanOfCandyEmptyRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack can = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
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
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack can = findCan(input);
        if (can.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = can.copyWithCount(1);
        CustomData data = result.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            tag.remove(CanOfCandyBlockItem.TAG_CANDIES);
            if (tag.isEmpty()) {
                result.remove(DataComponents.CUSTOM_DATA);
            } else {
                result.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
        }
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        int canSlot = -1;
        ItemStack can = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).getItem() instanceof CanOfCandyBlockItem) {
                canSlot = i;
                can = input.getItem(i);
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
        for (int i = 0; i < input.size(); i++) {
            if (i != canSlot && input.getItem(i).isEmpty()) {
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

    private static ItemStack findCan(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof CanOfCandyBlockItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
