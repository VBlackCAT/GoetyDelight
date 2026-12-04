package net.v_black_cat.goetydelight.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 神灵金属冰棒的“穿透祝福”状态。
 *
 * <p>祝福存在玩家持久化 NBT 中，并在登录时恢复到内存缓存。
 * 只表示“该玩家造成的伤害获得穿透标签”，不会修改全局 DamageType 的标签。</p>
 */
public final class ApocalyptiumBlessing {

    public static final String PERSISTENT_TAG = "goetydelight:apocalyptium_blessing";

    /** 已确认有祝福的玩家。 */
    private static final Set<UUID> BLESSED_PLAYERS = ConcurrentHashMap.newKeySet();

    /** 已确认没有祝福的玩家，避免每次攻击都去读 NBT。 */
    private static final Set<UUID> CLEARED_PLAYERS = ConcurrentHashMap.newKeySet();

    private ApocalyptiumBlessing() {
    }

    public static boolean has(Player player) {
        UUID uuid = player.getUUID();
        if (BLESSED_PLAYERS.contains(uuid)) {
            return true;
        }
        if (CLEARED_PLAYERS.contains(uuid)) {
            return false;
        }

        // 尚未确认过的玩家：读一次 NBT，然后缓存正/负结果。
        if (hasPersistentTag(player)) {
            BLESSED_PLAYERS.add(uuid);
            CLEARED_PLAYERS.remove(uuid);
            return true;
        }
        CLEARED_PLAYERS.add(uuid);
        return false;
    }

    public static void grant(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag forgeData = persistentData.getCompound(Player.PERSISTED_NBT_TAG);
        forgeData.putBoolean(PERSISTENT_TAG, true);
        persistentData.put(Player.PERSISTED_NBT_TAG, forgeData);
        BLESSED_PLAYERS.add(player.getUUID());
        CLEARED_PLAYERS.remove(player.getUUID());
    }

    public static void restore(Player player) {
        if (hasPersistentTag(player)) {
            BLESSED_PLAYERS.add(player.getUUID());
            CLEARED_PLAYERS.remove(player.getUUID());
        } else {
            BLESSED_PLAYERS.remove(player.getUUID());
            CLEARED_PLAYERS.add(player.getUUID());
        }
    }

    public static void logout(Player player) {
        BLESSED_PLAYERS.remove(player.getUUID());
        CLEARED_PLAYERS.remove(player.getUUID());
    }

    private static boolean hasPersistentTag(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        if (!persistentData.contains(Player.PERSISTED_NBT_TAG)) {
            return false;
        }
        return persistentData.getCompound(Player.PERSISTED_NBT_TAG).getBoolean(PERSISTENT_TAG);
    }
}
