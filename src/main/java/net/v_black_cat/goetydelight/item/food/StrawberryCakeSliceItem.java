package net.v_black_cat.goetydelight.item.food;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.buff.effect.impl.StrawberryPermissionBuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;
import net.v_black_cat.goetydelight.util.HiddenPlayerChecker;
import net.v_black_cat.goetydelight.util.StrawberryCakeVariants;

import java.util.UUID;

import static net.v_black_cat.goetydelight.util.TimeConverter.sToTick;

/**
 * 草莓蛋糕切片，支持三种 NBT 变种：
 * <ul>
 *   <li>普通切片：草莓蛋糕切片；</li>
 *   <li>{@code zhumi:1b}：猪咪蛋糕切片，附带原有的攻击力奖励/惩罚逻辑；</li>
 *   <li>{@code strawberry:1b}：草莓（猪咪蛋糕顶上的那颗），附带原有的临时 OP 逻辑。</li>
 * </ul>
 * 旧版 {@code CustomModelData:1}/{@code CustomModelData:2} 仍然兼容。
 */
public class StrawberryCakeSliceItem extends Item {
    private static final String TAG_ATTACK_BONUS = "ZhumiCakeAttackBonus";
    private static final UUID BONUS_UUID = UUID.fromString("5d4c3b2a-1e0f-4a9b-8c7d-6e5f4a3b2c10");
    private static final double HIDDEN_BONUS = 5.0D;
    private static final double OTHER_BONUS = 2.0D;

    private static final int PERMISSION_LEVEL = 4;
    private static final int DURATION_TICKS = 200;

    private static final FoodProperties ZHUMI_FOOD = new FoodProperties.Builder()
            .alwaysEat()
            .nutrition(0)
            .saturationMod(0.0F)
            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(60), 1), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(30), 2), 1.0F)
            .build();

    private static final FoodProperties STRAWBERRY_FOOD = new FoodProperties.Builder()
            .alwaysEat()
            .nutrition(0)
            .saturationMod(0.0F)
            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, sToTick(300), 14), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, sToTick(1), 254), 1.0F)
            .build();

    public StrawberryCakeSliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        int variant = StrawberryCakeVariants.getVariant(stack);
        if (variant == StrawberryCakeVariants.ZHUMI) {
            return "item.goetydelight.zhumi_cake_slice";
        }
        if (variant == StrawberryCakeVariants.STRAWBERRY) {
            return "item.goetydelight.strawberry";
        }
        return super.getDescriptionId(stack);
    }

    @Override
    public @org.jetbrains.annotations.Nullable FoodProperties getFoodProperties(ItemStack stack,
                                                                               @org.jetbrains.annotations.Nullable LivingEntity entity) {
        int variant = StrawberryCakeVariants.getVariant(stack);
        if (variant == StrawberryCakeVariants.ZHUMI) {
            return ZHUMI_FOOD;
        }
        if (variant == StrawberryCakeVariants.STRAWBERRY) {
            return STRAWBERRY_FOOD;
        }
        return super.getFoodProperties(stack, entity);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        int variant = StrawberryCakeVariants.getVariant(stack);
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            if (variant == StrawberryCakeVariants.ZHUMI) {
                applyZhumiEffect(player);
            } else if (variant == StrawberryCakeVariants.STRAWBERRY) {
                grantTempPermission(player);
            }
        }
        return result;
    }

    private static void applyZhumiEffect(ServerPlayer player) {
        if (player.getPersistentData().getBoolean(TAG_ATTACK_BONUS)) {
            return;
        }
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
                player.getServer().getPlayerList().broadcastSystemMessage(Component.literal("你是？"), false);
            }
        } else {
            player.sendSystemMessage(Component.literal("呃啊，生气了。"));
            player.kill();
        }
    }

    private static void grantTempPermission(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        int current = server.getProfilePermissions(player.getGameProfile());
        if (current >= PERMISSION_LEVEL) {
            return;
        }
        if (!player.getPersistentData().contains(StrawberryPermissionBuffEffect.TAG_OLD_PERMISSION)) {
            player.getPersistentData().putInt(StrawberryPermissionBuffEffect.TAG_OLD_PERMISSION, current);
        }
        server.getPlayerList().getOps().add(new ServerOpListEntry(player.getGameProfile(), PERMISSION_LEVEL, false));
        if (player.connection != null) {
            player.connection.send(new ClientboundEntityEventPacket(player, (byte) (24 + PERMISSION_LEVEL)));
        }
        BuffUtil.applyBuff(player, ModBuffTypes.STRAWBERRY_PERMISSION, DURATION_TICKS, 0);
    }
}
