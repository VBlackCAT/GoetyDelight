package net.v_black_cat.goetydelight.item.food;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.util.HiddenPlayerChecker;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;
import vectorwing.farmersdelight.common.item.ConsumableItem;

/** 草莓蛋糕切片兼容普通、猪咪和顶部草莓三种变种。 */
public class StrawberryCakeSliceItem extends ConsumableItem {
    private static final String TAG_ATTACK_BONUS = "ZhumiCakeAttackBonus";
    private static final ResourceLocation BONUS_ID =
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "zhumi_cake_attack");

    private static final FoodProperties ZHUMI_FOOD = new FoodProperties.Builder()
            .alwaysEdible().nutrition(0).saturationModifier(0.0F)
            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60 * 20, 1), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 30 * 20, 2), 1.0F)
            .build();
    private static final FoodProperties STRAWBERRY_FOOD = new FoodProperties.Builder()
            .alwaysEdible().nutrition(0).saturationModifier(0.0F)
            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300 * 20, 14), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 20, 254), 1.0F)
            .build();

    public StrawberryCakeSliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return switch (StrawberryCakeVariants.getVariant(stack)) {
            case StrawberryCakeVariants.ZHUMI -> "item.goetydelight.zhumi_cake_slice";
            case StrawberryCakeVariants.STRAWBERRY -> "item.goetydelight.strawberry";
            default -> super.getDescriptionId(stack);
        };
    }

    @Override
    public FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) {
        return switch (StrawberryCakeVariants.getVariant(stack)) {
            case StrawberryCakeVariants.ZHUMI -> ZHUMI_FOOD;
            case StrawberryCakeVariants.STRAWBERRY -> STRAWBERRY_FOOD;
            default -> super.getFoodProperties(stack, entity);
        };
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        boolean zhumi = StrawberryCakeVariants.isZhumi(stack);
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (zhumi && !level.isClientSide && entity instanceof ServerPlayer player
                && !player.getPersistentData().getBoolean(TAG_ATTACK_BONUS)) {
            player.getPersistentData().putBoolean(TAG_ATTACK_BONUS, true);
            boolean hidden = HiddenPlayerChecker.isHiddenPlayer(player);
            AttributeInstance attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attribute != null && !attribute.hasModifier(BONUS_ID)) {
                attribute.addPermanentModifier(new AttributeModifier(
                        BONUS_ID, hidden ? 5.0D : 2.0D, AttributeModifier.Operation.ADD_VALUE));
            }
            if (hidden) {
                if (player.getServer() != null) {
                    player.getServer().getPlayerList().broadcastSystemMessage(Component.literal("你是？"), false);
                }
            } else {
                player.sendSystemMessage(Component.literal("呃啊，生气了。"));
                player.kill();
            }
        }
        return result;
    }
}
