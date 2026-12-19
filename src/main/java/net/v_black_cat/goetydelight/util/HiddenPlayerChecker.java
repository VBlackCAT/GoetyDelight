package net.v_black_cat.goetydelight.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 隐藏玩家检测：在游戏加载（模组注册）阶段读取游戏目录的 usercache.json，
 * 判断是否有名为 TachibanaHikari 的玩家（加入过游戏）。
 */
public final class HiddenPlayerChecker {
    public static final String HIDDEN_PLAYER_NAME = "TachibanaHikari";

    private static Boolean cached;

    private HiddenPlayerChecker() {
    }

    /** 游戏加载阶段检测：usercache.json 中是否存在名为 TachibanaHikari 的玩家。 */
    public static boolean hasHiddenPlayer() {
        if (cached == null) {
            cached = detectInUserCache();
        }
        return cached;
    }

    public static boolean isHiddenPlayer(Player player) {
        return player != null && isHiddenPlayer(player.getGameProfile().getName());
    }

    public static boolean isHiddenPlayer(String name) {
        return name != null && HIDDEN_PLAYER_NAME.equalsIgnoreCase(name);
    }

    private static boolean detectInUserCache() {
        try {
            Path cache = FMLPaths.GAMEDIR.get().resolve("usercache.json");
            if (!Files.exists(cache)) {
                return false;
            }
            String content = Files.readString(cache, StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(content);
            if (root == null || !root.isJsonArray()) {
                return false;
            }
            JsonArray array = root.getAsJsonArray();
            for (JsonElement element : array) {
                if (element != null && element.isJsonObject()
                        && element.getAsJsonObject().has("name")
                        && isHiddenPlayer(element.getAsJsonObject().get("name").getAsString())) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }
}
