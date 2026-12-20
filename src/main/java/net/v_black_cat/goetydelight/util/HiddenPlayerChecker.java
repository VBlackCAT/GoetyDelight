package net.v_black_cat.goetydelight.util;

import net.minecraft.world.entity.player.Player;

import java.util.Set;

/** 仅在游戏运行时按玩家名识别隐藏蛋糕变种，不影响注册表。 */
public final class HiddenPlayerChecker {
    public static final String HIDDEN_PLAYER_NAME = "TachibanaHikari";
    private static final Set<String> HIDDEN_PLAYER_NAMES = Set.of(
            HIDDEN_PLAYER_NAME,
            "Player_VI",
            "Dev"
    );
    private HiddenPlayerChecker() {
    }

    public static boolean isHiddenPlayer(Player player) {
        return player != null && isHiddenPlayer(player.getGameProfile().getName());
    }

    public static boolean isHiddenPlayer(String name) {
        return name != null && HIDDEN_PLAYER_NAMES.stream().anyMatch(hiddenName -> hiddenName.equalsIgnoreCase(name));
    }

}
