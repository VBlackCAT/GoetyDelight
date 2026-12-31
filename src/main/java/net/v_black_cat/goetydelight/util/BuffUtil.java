package net.v_black_cat.goetydelight.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.v_black_cat.goetydelight.buff.ActiveBuffs;
import net.v_black_cat.goetydelight.buff.BuffInstance;
import net.v_black_cat.goetydelight.buff.BuffType;
import net.v_black_cat.goetydelight.init.ModAttachments;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Buff 的公共入口。写操作只在服务端生效，查询永远读取当前附件，不创建空附件。 */
public final class BuffUtil {
    private BuffUtil() {}

    @Nullable
    public static ActiveBuffs getExistingBuffs(LivingEntity entity) {
        return entity.getExistingDataOrNull(ModAttachments.ACTIVE_BUFFS);
    }

    public static void applyBuff(LivingEntity entity, DeferredHolder<BuffType, BuffType> type, int duration, int amplifier) {
        applyBuff(entity, type.getId(), duration, amplifier);
    }

    public static void applyBuff(LivingEntity entity, ResourceLocation id, int duration, int amplifier) {
        ActiveBuffs.applyTo(entity, id, duration, amplifier);
    }

    public static void removeBuff(LivingEntity entity, DeferredHolder<BuffType, BuffType> type) {
        removeBuff(entity, type.getId());
    }

    public static void removeBuff(LivingEntity entity, ResourceLocation id) {
        ActiveBuffs.removeFrom(entity, id);
    }

    public static boolean hasBuff(LivingEntity entity, DeferredHolder<BuffType, BuffType> type) {
        return hasBuff(entity, type.getId());
    }

    public static boolean hasBuff(LivingEntity entity, ResourceLocation id) {
        ActiveBuffs buffs = getExistingBuffs(entity);
        return buffs != null && buffs.hasBuff(id);
    }

    public static int getTotalAmplifier(LivingEntity entity, DeferredHolder<BuffType, BuffType> type) {
        return getTotalAmplifier(entity, type.getId());
    }

    public static int getTotalAmplifier(LivingEntity entity, ResourceLocation id) {
        ActiveBuffs buffs = getExistingBuffs(entity);
        return buffs == null ? 0 : buffs.getTotalAmplifier(id);
    }

    private static List<BuffInstance> instances(LivingEntity entity, ResourceLocation id) {
        ActiveBuffs buffs = getExistingBuffs(entity);
        return buffs == null ? List.of() : buffs.getInstances(id);
    }

    /** 最后加入且仍有效的一层的等级。 */
    public static int getBuffAmplifier(LivingEntity entity, ResourceLocation id) {
        List<BuffInstance> instances = instances(entity, id);
        return instances.isEmpty() ? 0 : instances.getLast().getAmplifier();
    }

    /** 最后加入且仍有效的一层的剩余 tick，永久为 -1，不存在为 0。 */
    public static int getRemainingTicks(LivingEntity entity, ResourceLocation id) {
        List<BuffInstance> instances = instances(entity, id);
        return instances.isEmpty() ? 0 : instances.getLast().getDuration();
    }
}
