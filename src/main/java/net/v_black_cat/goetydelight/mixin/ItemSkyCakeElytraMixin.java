package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 天空蛋糕的「鞘翅效果」：buff 期间把任何（胸槽）物品都视为可飞行，
 * 这样玩家不必穿鞘翅也能像原版一样按空格起飞滑翔，无需每 tick 强行设置飞行状态。
 */
@Mixin(Item.class)
public abstract class ItemSkyCakeElytraMixin {
    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return entity != null && BuffUtil.hasBuff(entity, ModBuffTypes.SKY_CAKE_ELYTRA.getId());
    }

    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        return entity != null && BuffUtil.hasBuff(entity, ModBuffTypes.SKY_CAKE_ELYTRA.getId());
    }
}
