package net.v_black_cat.goetydelight.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.v_black_cat.goetydelight.client.SoulCageItemRenderer;

/** 灵魂之笼物品，使用与方块一致的双面 BER 渲染。 */
public class SoulCageBlockItem extends BlockItem {
    public SoulCageBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new ClientExtensions(),
                net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goetydelight", "soul_cage")));
    }

    private static final class ClientExtensions implements IClientItemExtensions {
        private final BlockEntityWithoutLevelRenderer renderer = new SoulCageItemRenderer();

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return renderer;
        }
    }
}
