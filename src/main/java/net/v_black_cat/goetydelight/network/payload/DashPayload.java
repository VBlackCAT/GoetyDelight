package net.v_black_cat.goetydelight.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客户端双击空格 -> 服务端执行一次冲刺（需要「远地点」buff）。
 */
public record DashPayload() implements CustomPacketPayload {
    public static final Type<DashPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "dash"));
    public static final StreamCodec<ByteBuf, DashPayload> STREAM_CODEC = StreamCodec.unit(new DashPayload());

    private static final Map<UUID, Long> COOLDOWN = new ConcurrentHashMap<>();
    private static final int COOLDOWN_TICKS = 12;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DashPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!BuffUtil.hasBuff(player, ModBuffTypes.APOGEE.getId())) {
                return;
            }
            long now = player.level().getGameTime();
            Long last = COOLDOWN.get(player.getUUID());
            if (last != null && now - last < COOLDOWN_TICKS) {
                return;
            }
            COOLDOWN.put(player.getUUID(), now);
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(look.x * 2.0D, 0.32D, look.z * 2.0D);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_RIPTIDE_1, SoundSource.PLAYERS, 1.0F, 1.4F);
        });
    }
}
