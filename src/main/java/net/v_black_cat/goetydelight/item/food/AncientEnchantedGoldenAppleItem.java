package net.v_black_cat.goetydelight.item.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;
import vectorwing.farmersdelight.common.item.ConsumableItem;

@EventBusSubscriber(modid = GoetyDelight.MODID)
public class AncientEnchantedGoldenAppleItem extends ConsumableItem {
    private static final int CHARGES = 60;

    public AncientEnchantedGoldenAppleItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return true;
    }

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            BuffUtil.applyBuff(entity, ModBuffTypes.ANCIENT_ENCHANTED_GOLDEN_APPLE, -1, CHARGES);
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();

        var type = ModBuffTypes.ANCIENT_ENCHANTED_GOLDEN_APPLE;
        int charges = BuffUtil.getTotalAmplifier(entity, type);
        if (charges <= 0 || event.getNewDamage() <= 0) return;

        // Pre 阶段已结算护甲和抗性，保留前面所有减伤。
        event.setNewDamage(event.getNewDamage() * 0.8F);
        if (charges == 1) {
            BuffUtil.removeBuff(entity, type);
        } else {
            BuffUtil.applyBuff(entity, type, BuffUtil.getRemainingTicks(entity, type.getId()), charges - 1);
        }
    }
}
