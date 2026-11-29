package net.v_black_cat.goetydelight.events;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.CursedIngotPotBlockEntity;
import net.v_black_cat.goetydelight.init.ModBlocks;

/**
 * 亡灵注入诅咒金属锅的物品提示。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public final class CursedIngotPotTooltipHandler {

    private CursedIngotPotTooltipHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModBlocks.CURSED_INGOT_POT.get().asItem())) {
            return;
        }
        if (CursedIngotPotBlockEntity.hasNecroticTag(stack)) {
            event.getToolTip().add(Component.translatable(
                    "tooltip.goetydelight.cursed_ingot_pot.necrotic_infused"));
        }
    }
}
