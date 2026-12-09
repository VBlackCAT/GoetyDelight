package net.v_black_cat.goetydelight.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;

import java.util.function.Supplier;

/**
 * 客户端 -> 服务端：灵魂之笼 GUI 上的按钮操作。
 */
public class CageActionPacket {
    public static final int ACTION_TOGGLE_DUMMY = 0;
    public static final int ACTION_INTERVAL_DELTA = 1;
    public static final int ACTION_CLEAR_RECORDS = 2;
    public static final int ACTION_CLAIM_EXPERIENCE = 3;
    public static final int ACTION_TOGGLE_RUNNING = 4;

    private final BlockPos pos;
    private final int action;
    private final int value;

    public CageActionPacket(BlockPos pos, int action, int value) {
        this.pos = pos;
        this.action = action;
        this.value = value;
    }

    public CageActionPacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.action = buf.readVarInt();
        this.value = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeVarInt(this.action);
        buf.writeVarInt(this.value);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            if (player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) > 64.0D) {
                return;
            }
            BlockEntity blockEntity = player.level().getBlockEntity(this.pos);
            if (blockEntity instanceof SoulCageBlockEntity cage) {
                cage.handleAction(player, this.action, this.value);
            }
        });
        context.setPacketHandled(true);
    }
}
