package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.v_black_cat.goetydelight.block.TripleIceCreamBlock;

/**
 * 三色冰淇淋：共可食用 3 次，每次效果不同；潜行 + 右键放置为方块（右键可继续吃）。
 * 第 3 次吃完后返还玻璃瓶。
 */
public class TripleIceCreamItem extends BlockItem {
    private static final String TAG_BITES = "Bites";
    private static final int MAX_BITES = 3;

    public TripleIceCreamItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static int getBites(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null ? data.copyTag().getInt(TAG_BITES) : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            // 潜行 + 右键：正常放置方块
            return super.useOn(context);
        }
        // 普通右键方块：直接吃一口
        if (!context.getLevel().isClientSide) {
            player.startUsingItem(context.getHand());
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        int bites = getBites(stack) + 1;
        if (!level.isClientSide) {
            TripleIceCreamBlock.applyServingEffects(entity, Math.min(bites, MAX_BITES));
        }
        if (bites >= MAX_BITES) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_BITES, bites));
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 24;
    }
}
