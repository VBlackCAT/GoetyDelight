package net.v_black_cat.goetydelight.item.food;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import vectorwing.farmersdelight.common.item.ConsumableItem;

public class CrispBiscuitItem extends ConsumableItem {


    public CrispBiscuitItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void affectConsumer(ItemStack stack, Level world, LivingEntity entity) {
        if (!world.isClientSide && entity instanceof Player player) {
            
            handleCorpseEaterEffect(player);

            
            handleSaveEffects(player);

            MinecraftServer server = world.getServer();
            if (server != null) {
                player.displayClientMessage(Component.translatable("message.goety.crisp_biscuit").withStyle(ChatFormatting.RED),true);
            }
        }

    
    }

    private void handleCorpseEaterEffect(Player player) {
        MobEffectInstance currentEffect = player.getEffect(GoetyEffects.CORPSE_EATER);

        int newAmplifier = 0;
        int newDuration = 1200; 

        if (currentEffect != null) {
            
            newAmplifier = Math.min(currentEffect.getAmplifier() + 1, 3);
            
            newDuration = Math.min(currentEffect.getDuration() * 2, 12000); 
        }

        
        player.addEffect(new MobEffectInstance(
                GoetyEffects.CORPSE_EATER,
                newDuration,
                newAmplifier,
                false, 
                true,  
                true   
        ));
    }

    private void handleSaveEffects(Player player) {
        MobEffectInstance currentEffect = player.getEffect(GoetyEffects.SAVE_EFFECTS);
        int durationToAdd = 36000; 

        int newDuration = durationToAdd;
        int amplifier = 0;

        if (currentEffect != null) {
            
            newDuration = currentEffect.getDuration() + durationToAdd;
            amplifier = currentEffect.getAmplifier();
        }

        
        player.addEffect(new MobEffectInstance(
                GoetyEffects.SAVE_EFFECTS,
                newDuration,
                amplifier,
                false, 
                true,  
                true   
        ));
    }
}