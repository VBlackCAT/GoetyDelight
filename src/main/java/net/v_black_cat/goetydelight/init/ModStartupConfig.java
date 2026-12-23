package net.v_black_cat.goetydelight.init;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 启动时配置：在游戏启动早期读取，用于决定注册/加载行为，改动需要重启游戏。
 * <p>
 * 对应配置文件：goetydelight-startup.toml
 */
public class ModStartupConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ==================== Goety Revelation 兼容性 ====================
    private static final ModConfigSpec.BooleanValue ENABLE_GOETY_REVELATION_COMPATIBILITY = BUILDER
            .comment("Whether to enable compatibility with goety_revelation mod\n是否启用与goety_revelation模组的兼容性")
            .define("enableGoetyRevelationCompatibility", false);

    // ==================== 可食用大理石 ====================
    private static final ModConfigSpec.BooleanValue ENABLE_EDIBLE_MARBLE = BUILDER
            .comment("Make Goety's marble and heavy silt marble edible\n是否让 Goety 的大理石与重质粉砂大理石可食用")
            .define("enableEdibleMarble", false);

    // ==================== 空物品标签日志 ====================
    private static final ModConfigSpec.BooleanValue LOG_EMPTY_INGREDIENT_TAGS = BUILDER
            .comment("Log an error with stack trace when a recipe ingredient item tag resolves to empty instead of silently replacing it with an Empty Tag barrier\n当配方原料的物品标签解析为空时输出错误和堆栈，而不是静默替换为 Empty Tag 占位物品")
            .define("logEmptyIngredientTags", false);

    // ==================== 构建 Spec ====================
    public static final ModConfigSpec SPEC = BUILDER.build();

    // ==================== Getter / 辅助方法 ====================

    public static boolean isGoetyRevelationCompatibilityEnabled() {
        return ENABLE_GOETY_REVELATION_COMPATIBILITY.get();
    }

    public static boolean isEdibleMarbleEnabled() {
        return ENABLE_EDIBLE_MARBLE.get();
    }

    public static boolean isLogEmptyIngredientTagsEnabled() {
        return LOG_EMPTY_INGREDIENT_TAGS.get();
    }
}
