package net.v_black_cat.goetydelight.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.v_black_cat.goetydelight.client.SoulCageItemRenderer;

import java.util.function.Consumer;

/**
 * 灵魂之笼的物品形态：需要自定义渲染器，才能和方块本体一样用关闭背面剔除的
 * {@code SoulCageRenderer.CAGE_RENDER_TYPE} 画（物品图标、手持、掉落物都走这里）。
 * <p>
 * 模型 {@code models/item/soul_cage.json} 必须声明 {@code parent: builtin/entity}，
 * 原版才会把渲染交给 {@link IClientItemExtensions#getCustomRenderer()}。
 */
public class SoulCageBlockItem extends BlockItem {
    public SoulCageBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private SoulCageItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new SoulCageItemRenderer();
                }
                return this.renderer;
            }
        });
    }
}
