package net.v_black_cat.goetydelight.item.food;

import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.v_black_cat.goetydelight.buff.effect.impl.StrawberryPermissionBuffEffect;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

/**
 * 草莓（猪咪蛋糕顶上的那颗）：食用后 10 秒内把食用者权限临时提升到 4（同 OP 4 / 作弊模式）。
 */
public class StrawberryItem extends Item {
    private static final int PERMISSION_LEVEL = 4;
    private static final int DURATION_TICKS = 200;

    public StrawberryItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            grantTempPermission(player);
        }
        return result;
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
