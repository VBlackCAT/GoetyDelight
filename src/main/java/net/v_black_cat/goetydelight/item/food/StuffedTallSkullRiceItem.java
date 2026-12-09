package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import static net.v_black_cat.goetydelight.util.TickConverterUtil.minToTick;
import vectorwing.farmersdelight.common.item.ConsumableItem;


public class StuffedTallSkullRiceItem extends ConsumableItem{

    public StuffedTallSkullRiceItem(Properties pProperties) {
        super(pProperties);
    }
    
    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity entity) {
        
        if (!level.isClientSide && entity instanceof Player player) {
            MobEffectInstance currentBadOmen = player.getEffect(MobEffects.BAD_OMEN);
            
            
            if (currentBadOmen != null) {
                int newAmplifier = Math.min(currentBadOmen.getAmplifier() + 1, 4); 
                int newDuration = currentBadOmen.getDuration() + 6000;
                
                player.removeEffect(MobEffects.BAD_OMEN);

                player.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, newDuration, newAmplifier));
            }else {
                player.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, minToTick(10)));
            }
        }
        
    
    }

}