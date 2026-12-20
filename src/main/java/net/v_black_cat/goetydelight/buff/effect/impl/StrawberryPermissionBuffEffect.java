package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;

/** 草莓临时权限 buff，到期或下线时恢复食用前的权限。 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public class StrawberryPermissionBuffEffect implements BuffEffect {
    public static final String TAG_OLD_PERMISSION = "StrawberryPermissionOld";

    @Override
    public void apply(LivingEntity entity, int amplifier) {
        // 权限变化只发生在食用、过期和下线时，不需要每 tick 处理。
    }

    @Override
    public void onRemove(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player) {
            restore(player);
        }
    }

    public static void restore(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(TAG_OLD_PERMISSION)) {
            return;
        }
        int old = data.getInt(TAG_OLD_PERMISSION);
        data.remove(TAG_OLD_PERMISSION);
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        if (old >= 2) {
            server.getPlayerList().getOps().add(new ServerOpListEntry(player.getGameProfile(), old, false));
        } else {
            server.getPlayerList().getOps().remove(player.getGameProfile());
        }
        if (player.connection != null) {
            player.connection.send(new ClientboundEntityEventPacket(player, (byte) (24 + Math.max(0, old))));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
        }
    }
}
