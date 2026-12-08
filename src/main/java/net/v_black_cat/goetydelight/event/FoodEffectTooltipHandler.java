package net.v_black_cat.goetydelight.event;

import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.v_black_cat.goetydelight.GoetyDelight;

import java.util.List;

@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, value = Dist.CLIENT)
public class FoodEffectTooltipHandler {

    // 要监视的模组 ID
    private static final String TARGET_MODID = GoetyDelight.MODID;

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        // 1. 是否可食用
        FoodProperties food = stack.getItem().getFoodProperties(stack, event.getEntity());
        if (food == null) return;

        // 2. 是否来自指定模组 ID
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !id.getNamespace().equals(TARGET_MODID)) return;

        // 3. 读取食物定义的效果
        List<Pair<MobEffectInstance, Float>> effects = food.getEffects();
        if (effects.isEmpty()) return;

        // 4. 往 tooltip 追加内容
        List<Component> tooltip = event.getToolTip();
        tooltip.add(Component.empty()); // 空行分隔

        for (Pair<MobEffectInstance, Float> pair : effects) {
            MobEffectInstance instance = pair.getFirst();
            if (instance == null) continue;

            MutableComponent effectText = Component.translatable(instance.getDescriptionId());

            if (instance.getAmplifier() > 0) {
                effectText = Component.translatable("potion.withAmplifier", effectText,
                        Component.translatable("potion.potency." + instance.getAmplifier()));
            }

            if (instance.getDuration() > 20) {
                effectText = Component.translatable("potion.withDuration", effectText,
                        MobEffectUtil.formatDuration(instance, 1.0F));
            }

            tooltip.add(Component.literal(" ")
                    .append(effectText.withStyle(instance.getEffect().getCategory().getTooltipFormatting())));
        }
    }
}