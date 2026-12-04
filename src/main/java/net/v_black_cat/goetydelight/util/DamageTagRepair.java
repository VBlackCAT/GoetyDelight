package net.v_black_cat.goetydelight.util;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 修复旧版神灵金属冰棒祝福通过 {@code Holder.Reference#bindTags} 造成的全局伤害类型污染。
 *
 * <p>旧实现会把 6 个穿透标签永久写进共享的 {@code DamageType} Holder。这里从
 * {@link Registry#getTags()} 读取数据包定义的原始标签，只移除“当前存在、但原始标签中不存在”
 * 的那几个穿透标签，不会影响其它正常标签。</p>
 */
public final class DamageTagRepair {

    private static final Set<TagKey<DamageType>> SUSPECT_TAGS = Set.of(
            DamageTypeTags.BYPASSES_COOLDOWN,
            DamageTypeTags.BYPASSES_EFFECTS,
            DamageTypeTags.BYPASSES_ARMOR,
            DamageTypeTags.BYPASSES_ENCHANTMENTS,
            DamageTypeTags.BYPASSES_RESISTANCE,
            DamageTypeTags.BYPASSES_SHIELD
    );

    private DamageTagRepair() {
    }

    /**
     * @return 实际被修复的伤害类型 ID 列表
     */
    public static List<ResourceLocation> repair(Registry<DamageType> registry) {
        Map<Holder.Reference<DamageType>, Set<TagKey<DamageType>>> originalTags = new IdentityHashMap<>();
        registry.getTags().forEach((Pair<TagKey<DamageType>, HolderSet.Named<DamageType>> pair) -> {
            TagKey<DamageType> tag = pair.getFirst();
            for (Holder<DamageType> holder : pair.getSecond()) {
                if (holder instanceof Holder.Reference<DamageType> reference) {
                    originalTags.computeIfAbsent(reference, ignored -> new HashSet<>()).add(tag);
                }
            }
        });

        List<ResourceLocation> repaired = new ArrayList<>();
        for (Holder.Reference<DamageType> holder : registry.holders().toList()) {
            Set<TagKey<DamageType>> current = holder.tags().collect(Collectors.toCollection(HashSet::new));

            // 旧 bug 会一次性写入全部 6 个标签；只处理疑似被它污染的类型。
            if (!current.containsAll(SUSPECT_TAGS)) {
                continue;
            }

            Set<TagKey<DamageType>> original = originalTags.getOrDefault(holder, Set.of());
            if (original.containsAll(SUSPECT_TAGS)) {
                // 数据包本来就定义了全部 6 个标签，不是污染。
                continue;
            }

            Set<TagKey<DamageType>> cleaned = new HashSet<>(current);
            boolean changed = false;
            for (TagKey<DamageType> tag : SUSPECT_TAGS) {
                if (!original.contains(tag) && cleaned.remove(tag)) {
                    changed = true;
                }
            }

            if (changed) {
                holder.bindTags(cleaned);
                repaired.add(holder.key().location());
            }
        }
        return repaired;
    }
}
