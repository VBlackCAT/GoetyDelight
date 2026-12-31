package net.v_black_cat.goetydelight.buff;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.v_black_cat.goetydelight.buff.effect.BuffEffect;
import net.v_black_cat.goetydelight.init.ModAttachments;
import net.v_black_cat.goetydelight.init.ModBuffTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 一个实体的 Buff 附件。外部通过 BuffUtil 读写，生命周期回调允许同步增删 Buff。 */
public final class ActiveBuffs implements INBTSerializable<CompoundTag> {
    private static final class Group {
        final List<BuffInstance> instances = new ArrayList<>(1);
        final List<BuffInstance> view = Collections.unmodifiableList(instances);
        int amplifier;

        void add(BuffInstance instance) {
            instances.add(instance);
            amplifier += instance.getAmplifier();
        }

        /** 本轮中新加的层位于末尾，从下轮开始计时。 */
        boolean advance(int count) {
            boolean expired = false;
            for (int i = 0; i < count; i++) {
                BuffInstance instance = instances.get(i);
                instance.tick();
                if (instance.isExpired()) {
                    amplifier -= instance.getAmplifier();
                    expired = true;
                }
            }
            if (expired) instances.removeIf(BuffInstance::isExpired);
            return expired;
        }
    }

    // 仅成员变化时重建执行列表。刷新非叠加类型会换组，旧回调不能扣掉新实例的时间。
    private record TickEntry(ResourceLocation id, Group group, int count, int amplifier, BuffEffect effect) {}

    private final Map<ResourceLocation, Group> groups = new LinkedHashMap<>();
    private final Set<ResourceLocation> types = Collections.unmodifiableSet(groups.keySet());
    private TickEntry[] schedule;
    private TickEntry[] pendingRestore;
    private boolean ticking;
    private boolean dirty;

    public boolean isEmpty() {
        return groups.isEmpty();
    }

    public boolean hasBuff(ResourceLocation typeId) {
        return groups.containsKey(typeId);
    }

    public int getTotalAmplifier(ResourceLocation typeId) {
        Group group = groups.get(typeId);
        return group == null ? 0 : group.amplifier;
    }

    public Set<ResourceLocation> getActiveTypes() {
        return types;
    }

    public List<BuffInstance> getInstances(ResourceLocation typeId) {
        Group group = groups.get(typeId);
        return group == null ? List.of() : group.view;
    }

    private Group insert(BuffInstance instance, BuffType type) {
        ResourceLocation id = instance.getTypeId();
        Group group = type.stackable() ? groups.get(id) : null;
        if (group == null) {
            group = new Group();
            groups.put(id, group);
        }
        group.add(instance);
        schedule = null;
        return group;
    }

    public static void applyTo(LivingEntity entity, ResourceLocation id, int duration, int amplifier) {
        if (entity.level().isClientSide || id == null || (duration != -1 && duration <= 0)) return;
        BuffInstance instance = new BuffInstance(id, duration, amplifier);
        BuffType type = instance.getType();
        if (type == null) return;

        ActiveBuffs buffs = entity.getExistingDataOrNull(ModAttachments.ACTIVE_BUFFS);
        boolean first = buffs == null;
        if (first) buffs = new ActiveBuffs();
        Group old = buffs.groups.get(id);
        int previous = old == null ? 0 : old.amplifier;
        Group current = buffs.insert(instance, type);

        // 先发布已填充的附件，再执行回调。避免 getData 自动创建并同步空附件。
        if (first) {
            entity.setData(ModAttachments.ACTIVE_BUFFS, buffs);
        } else {
            buffs.changed(entity);
        }

        BuffEffect effect = ModBuffTypes.getEffect(id);
        if (effect == null) return;
        if (old == null) {
            effect.onApply(entity, current.amplifier);
        } else if (type.stackable()) {
            effect.onStackChanged(entity, previous, current.amplifier);
        } else {
            effect.onRefresh(entity, previous, current.amplifier);
        }
    }

    public static void removeFrom(LivingEntity entity, ResourceLocation id) {
        if (entity.level().isClientSide) return;
        ActiveBuffs buffs = entity.getExistingDataOrNull(ModAttachments.ACTIVE_BUFFS);
        if (buffs == null) return;
        Group removed = buffs.groups.remove(id);
        if (removed == null) return;
        buffs.changed(entity);
        BuffEffect effect = ModBuffTypes.getEffect(id);
        if (effect != null) effect.onRemove(entity, removed.amplifier);
    }

    private void changed(LivingEntity entity) {
        schedule = null;
        dirty = true;
        if (!ticking) flush(entity);
    }

    /** 仅同步成员变化，同一轮回调中的多次变化合并为一份附件更新。 */
    private void flush(LivingEntity entity) {
        if (!dirty) return;
        dirty = false;
        if (groups.isEmpty()) {
            entity.removeData(ModAttachments.ACTIVE_BUFFS);
        } else {
            entity.syncData(ModAttachments.ACTIVE_BUFFS);
        }
    }

    private TickEntry[] schedule() {
        if (schedule == null) {
            schedule = new TickEntry[groups.size()];
            int i = 0;
            for (var entry : groups.entrySet()) {
                ResourceLocation id = entry.getKey();
                Group group = entry.getValue();
                schedule[i++] = new TickEntry(id, group, group.instances.size(), group.amplifier, ModBuffTypes.getEffect(id));
            }
        }
        return schedule;
    }

    void tick(LivingEntity entity) {
        if (ticking || groups.isEmpty()) return;
        ticking = true;
        try {
            TickEntry[] entries = schedule();
            if (pendingRestore != null) {
                TickEntry[] restored = pendingRestore;
                pendingRestore = null;
                for (TickEntry entry : restored) {
                    if (entry.effect != null && groups.get(entry.id) == entry.group) {
                        entry.effect.onRestore(entity, entry.group.amplifier);
                    }
                }
            }
            // 所有本轮有效的效果先执行，再统一扣时，避免最后一 tick 受注册顺序影响。
            for (TickEntry entry : entries) {
                if (entry.effect != null && groups.get(entry.id) == entry.group) {
                    entry.effect.apply(entity, entry.amplifier);
                }
            }
            for (TickEntry entry : entries) {
                Group group = entry.group;
                if (groups.get(entry.id) != group) continue;
                int previous = group.amplifier;
                if (!group.advance(entry.count)) continue;

                boolean ended = group.instances.isEmpty();
                if (ended) groups.remove(entry.id);
                changed(entity);
                if (entry.effect == null) continue;
                if (ended) {
                    entry.effect.onRemove(entity, previous);
                    entry.effect.onExpire(entity, previous);
                } else {
                    entry.effect.onStackChanged(entity, previous, group.amplifier);
                }
            }
        } finally {
            ticking = false;
            flush(entity);
        }
    }

    /** 网络解码只恢复数据，不执行服务端回调。 */
    public static ActiveBuffs fromNetwork(List<BuffInstance> instances) {
        ActiveBuffs buffs = new ActiveBuffs();
        for (BuffInstance instance : instances) {
            BuffType type = instance.getType();
            if (type != null && !instance.isExpired()) buffs.insert(instance, type);
        }
        return buffs;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (Group group : groups.values()) {
            for (BuffInstance instance : group.instances) {
                CompoundTag saved = new CompoundTag();
                saved.putString("type", instance.getTypeId().toString());
                saved.putInt("duration", instance.getDuration());
                saved.putInt("amplifier", instance.getAmplifier());
                list.add(saved);
            }
        }
        tag.put("buffs", list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        groups.clear();
        schedule = null;
        dirty = false;
        ListTag list = tag.getList("buffs", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag saved = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(saved.getString("type"));
            if (id == null) continue;
            BuffInstance instance = new BuffInstance(id, saved.getInt("duration"), saved.getInt("amplifier"));
            BuffType type = instance.getType();
            if (type == null || instance.isExpired()) continue;
            // 旧版远古附魔金苹果耗尽后留下了永久零次记录。
            if (id.equals(ModBuffTypes.ANCIENT_ENCHANTED_GOLDEN_APPLE.getId()) && instance.getAmplifier() <= 0) continue;
            insert(instance, type);
        }
        // 复用执行列表，只对读档时的组恢复一次，跳过首次 tick 前已被移除或刷新的组。
        pendingRestore = groups.isEmpty() ? null : schedule();
    }
}
