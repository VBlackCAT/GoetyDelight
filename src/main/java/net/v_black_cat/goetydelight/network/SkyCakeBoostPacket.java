package net.v_black_cat.goetydelight.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraftforge.network.NetworkEvent;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.function.Supplier;

/**
 * 天空蛋糕鞘翅阶段：客户端在滑翔中按下空格 -> 服务端发射一枚三级烟花挂在玩家身上推进。
 */
public class SkyCakeBoostPacket {
    public static void encode(SkyCakeBoostPacket msg, FriendlyByteBuf buffer) {
    }

    public static SkyCakeBoostPacket decode(FriendlyByteBuf buffer) {
        return new SkyCakeBoostPacket();
    }

    public static void handle(SkyCakeBoostPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || !player.isFallFlying()) {
                return;
            }
            if (!BuffUtil.hasBuff(player, ModBuffTypes.SKY_CAKE_ELYTRA.getId())) {
                return;
            }
            ServerLevel level = player.serverLevel();
            ItemStack firework = new ItemStack(Items.FIREWORK_ROCKET);
            CompoundTag tag = firework.getOrCreateTagElement("Fireworks");
            tag.putByte("Flight", (byte) 3);
            level.addFreshEntity(new FireworkRocketEntity(level, firework, player));
        });
        ctx.get().setPacketHandled(true);
    }
}
