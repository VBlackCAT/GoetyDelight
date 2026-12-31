package net.v_black_cat.goetydelight.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;

/** 挂在当前维度的临时计时器。每个实体只登记最近一次唤醒，不持有实体或世界。 */
public final class EntityTimers {
    private record Timer(long due, int entityId) {}

    private final Map<Integer, Timer> byEntity = new HashMap<>();
    private final TreeSet<Timer> ordered = new TreeSet<>(
            Comparator.comparingLong(Timer::due).thenComparingInt(Timer::entityId));

    public void schedule(int id, long due) {
        Timer previous = byEntity.get(id);
        if (previous != null && previous.due == due) return;
        if (previous != null) ordered.remove(previous);
        Timer timer = new Timer(due, id);
        byEntity.put(id, timer);
        ordered.add(timer);
    }

    public void cancel(int id) {
        Timer timer = byEntity.remove(id);
        if (timer != null) ordered.remove(timer);
    }

    public int size() {
        return ordered.size();
    }

    public void tick(ServerLevel level, long now, Consumer<Entity> onExpiry) {
        while (!ordered.isEmpty() && ordered.first().due <= now) {
            Timer timer = ordered.pollFirst();
            byEntity.remove(timer.entityId);
            Entity entity = level.getEntity(timer.entityId);
            if (entity != null && !entity.isRemoved()) onExpiry.accept(entity);
        }
    }
}
