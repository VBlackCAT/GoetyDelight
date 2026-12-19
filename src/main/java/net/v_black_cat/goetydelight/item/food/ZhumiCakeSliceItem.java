package net.v_black_cat.goetydelight.item.food;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.util.HiddenPlayerChecker;

import java.util.UUID;

/**
 * 猪咪草莓蛋糕切片：通用效果（抗性 II 1 分钟、再生 III 30s，由 FoodProperties 提供）之外：
 * <ul>
 *   <li>食用者是 TachibanaHikari：永久攻击力 +5（每人限一次），全体聊天框播放「你是？」；</li>
 *   <li>其他玩家：永久攻击力 +2（每人限一次），只在该玩家聊天框播放「呃啊，生气了。」，并对其执行一次 kill。</li>
 * </ul>
 */
public class ZhumiCakeSliceItem extends Item {
    private static final String TAG_ATTACK_BONUS = "ZhumiCakeAttackBonus";
    private static final UUID BONUS_UUID = UUID.fromString("5d4c3b2a-1e0f-4a9b-8c7d-6e5f4a3b2c10");
    private static final double HIDDEN_BONUS = 5.0D;
    private static final double OTHER_BONUS = 2.0D;

    public ZhumiCakeSliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            if (!player.getPersistentData().getBoolean(TAG_ATTACK_BONUS)) {
                player.getPersistentData().putBoolean(TAG_ATTACK_BONUS, true);
                boolean hidden = HiddenPlayerChecker.isHiddenPlayer(player);
                AttributeInstance attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
                if (attribute != null) {
                    attribute.addPermanentModifier(new AttributeModifier(BONUS_UUID,
                            "goetydelight:zhumi_cake_attack", hidden ? HIDDEN_BONUS : OTHER_BONUS,
                            AttributeModifier.Operation.ADDITION));
                }
                if (hidden) {
                    if (player.getServer() != null) {
                        player.getServer().getPlayerList()
                                .broadcastSystemMessage(Component.literal("你是？"), false);
                    }
                } else {
                    player.sendSystemMessage(Component.literal("呃啊，生气了。"));
                    player.kill();
                }
            }
        }
        return result;
    }
}
