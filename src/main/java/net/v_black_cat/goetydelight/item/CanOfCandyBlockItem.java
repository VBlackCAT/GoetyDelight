package net.v_black_cat.goetydelight.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.v_black_cat.goetydelight.block.CandyType;
import net.v_black_cat.goetydelight.block.CanOfCandyBlockEntity;
import net.v_black_cat.goetydelight.block.CanOfCandySlots;
import net.v_black_cat.goetydelight.init.ModBlocks;
import net.v_black_cat.goetydelight.entities.CandyProjectile;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CanOfCandyBlockItem extends BlockItem {
    public static final String TAG_CANDIES = "Candies";

    public CanOfCandyBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack createWithCandies(CandyType[] candies) {
        ItemStack stack = new ItemStack(ModBlocks.CAN_OF_CANDY.get());
        setCandies(stack, candies);
        return stack;
    }

    public static CandyType[] getCandies(ItemStack stack) {
        CandyType[] result = new CandyType[CanOfCandySlots.CAPACITY];
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return result;
        }
        ListTag list = data.copyTag().getList(TAG_CANDIES, Tag.TAG_STRING);
        for (int i = 0; i < Math.min(list.size(), result.length); i++) {
            result[i] = CandyType.byId(list.getString(i));
        }
        return result;
    }

    public static void setCandies(ItemStack stack, CandyType[] candies) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            ListTag list = new ListTag();
            for (CandyType type : candies) {
                list.add(StringTag.valueOf(type == null ? "" : type.id));
            }
            tag.put(TAG_CANDIES, list);
        });
    }

    public static boolean hasCandy(ItemStack stack) {
        for (CandyType type : getCandies(stack)) {
            if (type != null) {
                return true;
            }
        }
        return false;
    }

    public static CandyType getLastCandy(ItemStack stack) {
        CandyType[] candies = getCandies(stack);
        for (int i = candies.length - 1; i >= 0; i--) {
            if (candies[i] != null) {
                return candies[i];
            }
        }
        return null;
    }

    public static void removeLastCandy(ItemStack stack) {
        CandyType[] candies = getCandies(stack);
        for (int i = candies.length - 1; i >= 0; i--) {
            if (candies[i] != null) {
                candies[i] = null;
                break;
            }
        }
        setCandies(stack, candies);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.FAIL;
        }
        ItemStack placedStack = context.getItemInHand().copy();
        InteractionResult result = super.useOn(context);
        if (result.consumesAction() && !context.getLevel().isClientSide) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            BlockEntity be = context.getLevel().getBlockEntity(pos);
            if (be instanceof CanOfCandyBlockEntity candy) {
                candy.setCandies(getCandies(placedStack));
            }
        }
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CandyType type = getLastCandy(stack);
        if (type == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            CandyProjectile projectile = new CandyProjectile(level, player, type);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 0.0F);
            level.addFreshEntity(projectile);
            removeLastCandy(stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.2F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        CandyType type = getLastCandy(stack);
        if (type == null) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide) {
            type.applyEffect(target);
            removeLastCandy(stack);
            player.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5F, 1.4F);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int red = 0;
        int green = 0;
        int shadow = 0;
        for (CandyType type : getCandies(stack)) {
            if (type == CandyType.RED) {
                red++;
            } else if (type == CandyType.GREEN) {
                green++;
            } else if (type == CandyType.SHADOW) {
                shadow++;
            }
        }
        if (red + green + shadow > 0) {
            tooltip.add(Component.translatable("tooltip.goetydelight.can_of_candy.candies", red, green, shadow));
        }
    }
}
