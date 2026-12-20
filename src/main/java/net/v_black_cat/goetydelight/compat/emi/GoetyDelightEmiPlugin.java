package net.v_black_cat.goetydelight.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.v_black_cat.goetydelight.item.ItemBlackList;

import java.util.HashSet;
import java.util.Set;

/**
 * 隐藏物品不应出现在 EMI 的物品索引中，即使它们仍然注册在物品注册表里。
 */
@EmiEntrypoint
public class GoetyDelightEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        Set<Item> hiddenItems = new HashSet<>(ItemBlackList.getRegistryHiddenItems());
        if (hiddenItems.isEmpty()) {
            return;
        }
        registry.removeEmiStacks(stack -> {
            ItemStack itemStack = stack.getItemStack();
            return !itemStack.isEmpty() && hiddenItems.contains(itemStack.getItem());
        });
    }
}
