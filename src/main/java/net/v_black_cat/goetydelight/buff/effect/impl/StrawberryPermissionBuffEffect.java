package net.v_black_cat.goetydelight.buff.effect.impl;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;

/**
 * 草莓的临时权限 buff：到期（或玩家下线）时把权限恢复到食用前的等级。
 */
@Mod.EventBusSubscriber
public class StrawberryPermissionBuffEffect implements BuffEffect {
    public static final String TAG_OLD_PERMISSION = "StrawberryPermissionOld";

    @Override
    public void onApply(LivingEntity entity, int amplifier) {
    }

    @Override
    public void apply(LivingEntity entity, int amplifier) {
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

    /** 玩家离线时也立刻恢复权限，避免临时权限残留。 */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restore(player);
        }
    }
}
