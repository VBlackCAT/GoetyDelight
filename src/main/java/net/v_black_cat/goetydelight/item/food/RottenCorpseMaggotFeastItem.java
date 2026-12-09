package net.v_black_cat.goetydelight.item.food;

import com.Polarice3.Goety.common.events.WightSpawner;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;

public class RottenCorpseMaggotFeastItem extends ConsumableItem {
    public RottenCorpseMaggotFeastItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide && livingEntity instanceof ServerPlayer serverPlayer) {
            ServerLevel serverLevel = (ServerLevel) level;

            if (serverLevel.getRandom().nextFloat() < 0.25F) {

                int sePercent = 10;
                WightSpawner.summonWight(serverLevel, serverPlayer, sePercent);

            }
        }

    
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {return (int) (32 * 2);
    }
}
