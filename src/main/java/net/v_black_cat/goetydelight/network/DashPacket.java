package net.v_black_cat.goetydelight.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 客户端双击空格 -> 服务端执行一次冲刺（需要「远地点」buff）。
 */
public class DashPacket {
    private static final Map<UUID, Long> COOLDOWN = new ConcurrentHashMap<>();
    private static final int COOLDOWN_TICKS = 12;

    public static void encode(DashPacket msg, FriendlyByteBuf buffer) {
    }

    public static DashPacket decode(FriendlyByteBuf buffer) {
        return new DashPacket();
    }

    public static void handle(DashPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || !BuffUtil.hasBuff(player, ModBuffTypes.APOGEE.getId())) {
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
        ctx.get().setPacketHandled(true);
    }
}
