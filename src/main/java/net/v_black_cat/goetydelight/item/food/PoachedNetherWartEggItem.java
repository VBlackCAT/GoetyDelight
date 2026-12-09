package net.v_black_cat.goetydelight.item.food;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 水煮下界疣蛋：清除全部负面效果。
 *
 * <p>碗的返还在注册处用 {@code craftRemainder(Items.BOWL)} 声明，由 {@link ConsumableItem} 统一处理。
 */
public class PoachedNetherWartEggItem extends ConsumableItem {

    public PoachedNetherWartEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        List<Holder<MobEffect>> effectsToRemove = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                effectsToRemove.add(instance.getEffect());
            }
        }

        for (Holder<MobEffect> holder : effectsToRemove) {
            entity.removeEffect(holder);
        }

        serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.5F);

        for (int i = 0; i < 15; i++) {
            double x = entity.getX() + (level.random.nextDouble() - 0.5) * 2.0;
            double y = entity.getY() + level.random.nextDouble() * 2.0;
            double z = entity.getZ() + (level.random.nextDouble() - 0.5) * 2.0;
            serverLevel.sendParticles(ParticleTypes.ENCHANT, x, y, z, 1, 0, 0, 0, 0.1);
        }

        if (!effectsToRemove.isEmpty()) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.2F);
        }
    }
}
