package net.v_black_cat.goetydelight.network.payload;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.v_black_cat.goetydelight.screen.SoulCageMenu;

/** 客户端到服务端：灵魂之笼 GUI 操作。 */
public record CageActionPayload(BlockPos pos, int action, int value) implements CustomPacketPayload {
    public static final int ACTION_TOGGLE_DUMMY = 0;
    public static final int ACTION_INTERVAL_DELTA = 1;
    public static final int ACTION_CLEAR_RECORDS = 2;
    public static final int ACTION_CLAIM_EXPERIENCE = 3;
    public static final int ACTION_TOGGLE_RUNNING = 4;
    public static final Type<CageActionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("goetydelight", "soul_cage_action"));
    public static final StreamCodec<ByteBuf, CageActionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CageActionPayload::pos,
            ByteBufCodecs.VAR_INT, CageActionPayload::action,
            ByteBufCodecs.VAR_INT, CageActionPayload::value,
            CageActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CageActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (player.containerMenu instanceof SoulCageMenu menu
                    && menu.getBlockEntity().getBlockPos().equals(payload.pos())
                    && menu.stillValid(player)) {
                menu.getBlockEntity().handleAction(player, payload.action(), payload.value());
            }
        });
    }
}
