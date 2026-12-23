package net.v_black_cat.goetydelight.compat;

import java.util.List;
import java.util.Map;
import java.util.Set;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class GoetyDelightMixinPlugin implements IMixinConfigPlugin {

    private static final String MIXIN_PACKAGE = "net.v_black_cat.goetydelight.mixin";

    private static final String STARTUP_CONFIG_FILE = "goetydelight-startup.toml";

    private static final Map<String, String> MIXIN_REQUIREMENTS = Map.of(
            MIXIN_PACKAGE + ".BookContentResourceListenerLoaderMixin", "patchouli"
    );

    private static final String LOG_EMPTY_INGREDIENT_TAGS_MIXIN =
            MIXIN_PACKAGE + ".IngredientTagValueMixin";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (LOG_EMPTY_INGREDIENT_TAGS_MIXIN.equals(mixinClassName)) {
            return readBooleanFromStartup("logEmptyIngredientTags", false);
        }
        String modId = MIXIN_REQUIREMENTS.get(mixinClassName);
        return modId == null || isModPresent(modId);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass,
            String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
            String mixinClassName, IMixinInfo mixinInfo) {
    }

    private static boolean isModPresent(String modId) {
        try {
            LoadingModList loading = LoadingModList.get();
            if (loading != null) {
                return loading.getModFileById(modId) != null;
            }
            ModList loaded = ModList.get();
            return loaded != null && loaded.isLoaded(modId);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean readBooleanFromStartup(String key, boolean defaultValue) {
        try {
            final java.nio.file.Path file =
                    net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve(STARTUP_CONFIG_FILE);
            if (!java.nio.file.Files.isRegularFile(file)) {
                return defaultValue;
            }
            for (String raw : java.nio.file.Files.readAllLines(file)) {
                final String line = raw.trim();
                if (line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                final int eq = line.indexOf('=');
                if (!key.equals(line.substring(0, eq).trim())) {
                    continue;
                }
                return !"false".equalsIgnoreCase(line.substring(eq + 1).trim());
            }
        } catch (Throwable ignored) {
        }
        return defaultValue;
    }
}
