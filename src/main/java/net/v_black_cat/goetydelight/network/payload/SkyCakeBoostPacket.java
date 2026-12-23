package net.v_black_cat.goetydelight.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.List;

/**
 * 天空蛋糕鞘翅阶段：客户端在滑翔中按下空格 -> 服务端发射一枚三级烟花挂在玩家身上推进。
 * <p>1.21.1 使用 NeoForge payload 系统；空包体用 {@link StreamCodec#unit(Object)} 编解码。
 */
public record SkyCakeBoostPacket() implements CustomPacketPayload {
    private static final String LAST_BOOST_TICK = "GoetyDelightSkyCakeLastBoostTick";
    private static final int BOOST_COOLDOWN_TICKS = 10;
    public static final Type<SkyCakeBoostPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "sky_cake_boost"));
    public static final StreamCodec<ByteBuf, SkyCakeBoostPacket> STREAM_CODEC =
            StreamCodec.unit(new SkyCakeBoostPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SkyCakeBoostPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!player.isFallFlying()) {
                return;
            }
            if (!BuffUtil.hasBuff(player, ModBuffTypes.SKY_CAKE_ELYTRA)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            long now = level.getGameTime();
            long lastBoost = player.getPersistentData().getLong(LAST_BOOST_TICK);
            if (player.getPersistentData().contains(LAST_BOOST_TICK)
                    && now >= lastBoost && now - lastBoost < BOOST_COOLDOWN_TICKS) {
                return;
            }
            player.getPersistentData().putLong(LAST_BOOST_TICK, now);
            ItemStack firework = new ItemStack(Items.FIREWORK_ROCKET);
            // 1.21.1 烟花数据改为 DataComponents.FIREWORKS；Flight 3 对应 flight_duration = 3
            firework.set(DataComponents.FIREWORKS, new Fireworks(3, List.of()));
            level.addFreshEntity(new FireworkRocketEntity(level, firework, player));
        });
    }
}
