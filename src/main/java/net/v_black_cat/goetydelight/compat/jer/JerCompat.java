package net.v_black_cat.goetydelight.compat.jer;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * JER（Just Enough Resources）软兼容：只在 JER 存在时通过反射读取其 MobRegistry 的掉落列表。
 * <p>
 * 不直接依赖 JER 的类，避免未安装 JER 时类加载失败；读取失败时由调用方回退到原版战利品表。
 */
public final class JerCompat {
    private static final boolean LOADED = ModList.get().isLoaded("jeresources");

    private JerCompat() {
    }

    public static boolean isLoaded() {
        return LOADED;
    }

    public static List<ItemStack> getDrops(EntityType<?> type) {
        if (!LOADED || type == null) {
            return List.of();
        }
        try {
            Class<?> registryClass = Class.forName("jeresources.registry.MobRegistry");
            Object registry = registryClass.getMethod("getInstance").invoke(null);
            Object mobsObject = registryClass.getMethod("getMobs").invoke(registry);
            if (!(mobsObject instanceof List<?> mobs)) {
                return List.of();
            }
            for (Object mob : mobs) {
                if (mob == null) {
                    continue;
                }
                Method getEntity = mob.getClass().getMethod("getEntity");
                Object entity = getEntity.invoke(mob);
                if (!(entity instanceof LivingEntity living) || living.getType() != type) {
                    continue;
                }
                Method getStacks = mob.getClass().getMethod("getDropsItemStacks");
                Object stacks = getStacks.invoke(mob);
                if (stacks instanceof List<?> list) {
                    List<ItemStack> result = new ArrayList<>();
                    for (Object stack : list) {
                        if (stack instanceof ItemStack itemStack && !itemStack.isEmpty()) {
                            result.add(itemStack.copy());
                        }
                    }
                    return result;
                }
            }
        } catch (Throwable ignored) {
        }
        return List.of();
    }
}
