package net.v_black_cat.goetydelight.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.v_black_cat.goetydelight.util.ApocalyptiumBlessing;
import net.v_black_cat.goetydelight.util.BlessedPlayerAttackDamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 神灵金属冰棒祝福：只把玩家造成的这一次伤害包装成带穿透标签的
 * {@link BlessedPlayerAttackDamageSource}，不再修改全局 DamageType 的标签。
 *
 * <p>Mixin 挂在 {@code LivingEntity#hurt} 的 DamageSource 参数上，
 * 因此近战、弹射物、横扫等所有“造成者是该玩家”的伤害都会生效；
 * 其它实体对玩家的伤害不会受影响。</p>
 */
@Mixin(value = LivingEntity.class, priority = 2000)
public abstract class ApocalyptiumBlessingDamageMixin {

    @ModifyVariable(
            method = "hurt",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private DamageSource goetyDelight$applyApocalyptiumBlessing(DamageSource source) {
        if (source instanceof BlessedPlayerAttackDamageSource) {
            return source;
        }
        if (source.getEntity() instanceof Player player && ApocalyptiumBlessing.has(player)) {
            return new BlessedPlayerAttackDamageSource(source);
        }
        return source;
    }
}
