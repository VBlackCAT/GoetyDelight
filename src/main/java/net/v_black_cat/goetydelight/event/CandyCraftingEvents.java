package net.v_black_cat.goetydelight.event;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.item.CanOfCandyBlockItem;

@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CandyCraftingEvents {
    private static final String TAG_USED = "CraftUsed";

    private CandyCraftingEvents() {
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack output = event.getCrafting();
        if (!(output.getItem() instanceof CanOfCandyBlockItem) || output.getTag() == null
                || !output.getTag().contains(TAG_USED)) {
            return;
        }
        int used = output.getTag().getInt(TAG_USED);
        output.getTag().remove(TAG_USED);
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
