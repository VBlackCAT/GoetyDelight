package net.v_black_cat.goetydelight.item.food;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.compat.curios.CuriosCompat;
import net.v_black_cat.goetydelight.init.ModEffects;
import vectorwing.farmersdelight.common.item.ConsumableItem;

import java.util.List;

/**
 * 不洁圣餐：解锁额外头部饰品栏，并延长苍白信使效果。
 *
 * <p>食用后返还「不洁之帽」，由注册处的 {@code craftRemainder} 声明，
 * {@link ConsumableItem} 在食用后统一处理返还。
 */
public class UnholyCommunionItem extends ConsumableItem {

    private static final String TAG_EXTRA_HEAD = "goetydelight:extra_head_slot";

    public UnholyCommunionItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.goetydelight.unholy_communion.tooltip.1"));
        tooltip.add(Component.translatable("item.goetydelight.unholy_communion.tooltip.2"));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(TAG_EXTRA_HEAD)) {
            data.putBoolean(TAG_EXTRA_HEAD, true);
            CuriosCompat.addExtraHeadSlot(player);
        }

        MobEffectInstance instance = player.getEffect(ModEffects.THE_PALE_MESSENGER);
        if (instance != null && instance.getDuration() > 0) {
            player.removeEffect(ModEffects.THE_PALE_MESSENGER);
            player.addEffect(new MobEffectInstance(
                    ModEffects.THE_PALE_MESSENGER,
                    instance.getDuration() * 2,
                    instance.getAmplifier(),
                    instance.isAmbient(),
                    instance.isVisible(),
                    instance.showIcon()
            ));
        }
    }
}
