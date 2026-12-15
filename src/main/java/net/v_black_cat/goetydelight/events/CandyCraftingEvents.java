package net.v_black_cat.goetydelight.events;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.item.CanOfCandyBlockItem;

@EventBusSubscriber(modid = GoetyDelight.MODID)
public final class CandyCraftingEvents {
    private static final String TAG_USED = "CraftUsed";

    private CandyCraftingEvents() {
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack output = event.getCrafting();
        if (!(output.getItem() instanceof CanOfCandyBlockItem)) {
            return;
        }
        CustomData data = output.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.copyTag().contains(TAG_USED)) {
            return;
        }
        int used = data.copyTag().getInt(TAG_USED);
        CustomData.update(DataComponents.CUSTOM_DATA, output, tag -> tag.remove(TAG_USED));
        int extra = used - 1;
        if (extra <= 0) {
            return;
        }
        for (int i = 0; i < event.getInventory().getContainerSize() && extra > 0; i++) {
            ItemStack stack = event.getInventory().getItem(i);
            if (stack.isEmpty() || CandyType.fromStack(stack) == null) {
                continue;
            }
            int take = Math.min(extra, stack.getCount());
            stack.shrink(take);
            extra -= take;
            if (stack.isEmpty()) {
                event.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        if (extra > 0 && event.getEntity() != null) {
            for (int i = 0; i < event.getEntity().getInventory().getContainerSize() && extra > 0; i++) {
                ItemStack stack = event.getEntity().getInventory().getItem(i);
                if (stack.isEmpty() || CandyType.fromStack(stack) == null) {
                    continue;
                }
                int take = Math.min(extra, stack.getCount());
                stack.shrink(take);
                extra -= take;
            }
        }
    }
}
