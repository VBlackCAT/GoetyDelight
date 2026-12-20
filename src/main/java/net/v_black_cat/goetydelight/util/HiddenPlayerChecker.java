package net.v_black_cat.goetydelight.util;

import net.minecraft.world.entity.player.Player;

/**
 * 隐藏玩家检测：只按玩家名判断。
 * <p>
 * 仅用于运行期行为与可见性判断。不要在模组注册阶段读取本地 usercache.json
 * 来决定是否注册方块/物品，否则客户端与服务端、或不同玩家的注册表会不一致。
 */
public final class HiddenPlayerChecker {
    public static final String HIDDEN_PLAYER_NAME = "TachibanaHikari";

    private HiddenPlayerChecker() {
    }

    public static boolean isHiddenPlayer(Player player) {
        return player != null && isHiddenPlayer(player.getGameProfile().getName());
    }

    public static boolean isHiddenPlayer(String name) {
        return name != null && HIDDEN_PLAYER_NAME.equalsIgnoreCase(name);
    }
}
