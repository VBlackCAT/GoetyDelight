package net.v_black_cat.goetydelight.item.food;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.compat.curios.CuriosCompat;
import net.v_black_cat.goetydelight.init.ModEffects;

import java.util.List;

public class UnholyCommunionItem extends Item {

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
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (entity instanceof Player player) {
            CompoundTag data = player.getPersistentData();
            if (!data.getBoolean(TAG_EXTRA_HEAD)) {
                data.putBoolean(TAG_EXTRA_HEAD, true);
                CuriosCompat.addExtraHeadSlot(player);
            }
            MobEffectInstance instance = player.getEffect(ModEffects.THE_PALE_MESSENGER);
            if (instance != null && instance.getDuration() > 0) {
                MobEffectInstance doubled = new MobEffectInstance(
                        ModEffects.THE_PALE_MESSENGER,
                        instance.getDuration() * 2,
                        instance.getAmplifier(),
                        instance.isAmbient(),
                        instance.isVisible(),
                        instance.showIcon()
                );
                player.removeEffect(ModEffects.THE_PALE_MESSENGER);
                player.addEffect(doubled);
            }
            if (player.getAbilities().instabuild) {
                return result;
            }
            ItemStack unholyHat = new ItemStack(com.Polarice3.Goety.common.items.ModItems.UNHOLY_HAT.get());
            if (result.isEmpty()) {
                return unholyHat;
            } else if (!player.getInventory().add(unholyHat)) {
                player.drop(unholyHat, false);
            }
        }
        return result;
    }
}
