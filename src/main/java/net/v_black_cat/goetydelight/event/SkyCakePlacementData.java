package net.v_black_cat.goetydelight.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 记录在 y≥255 放置的原版蛋糕及其放置者，用于之后按放置者判定「进入末地」进度。
 */
public class SkyCakePlacementData extends SavedData {
    private static final String DATA_NAME = "goetydelight_sky_cake_placements";

    private static final Factory<SkyCakePlacementData> FACTORY =
            new Factory<>(SkyCakePlacementData::new, SkyCakePlacementData::load);
    private final Map<Long, Map<BlockPos, UUID>> byChunk = new HashMap<>();

    public static SkyCakePlacementData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    /** 旧存档中已被破坏的蛋糕不会再收到计划 tick。只检查当前区块，避免额外加载。 */
    static void pruneLoadedChunk(ServerLevel level, ChunkAccess chunk) {
        SkyCakePlacementData data = level.getDataStorage().get(FACTORY, DATA_NAME);
        if (data == null || data.byChunk.isEmpty()) return;
        long key = chunk.getPos().toLong();
        Map<BlockPos, UUID> entries = data.byChunk.get(key);
        if (entries == null) return;
        if (entries.keySet().removeIf(pos -> !chunk.getBlockState(pos).is(Blocks.CAKE))) {
            if (entries.isEmpty()) data.byChunk.remove(key);
            data.setDirty();
        }
    }

    public static SkyCakePlacementData load(CompoundTag tag, HolderLookup.Provider registries) {
        SkyCakePlacementData data = new SkyCakePlacementData();
        ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.hasUUID("Player")) {
                BlockPos pos = BlockPos.of(entry.getLong("Pos"));
                data.entriesFor(pos).put(pos, entry.getUUID("Player"));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (var entries : byChunk.values()) {
            entries.forEach((pos, player) -> {
                CompoundTag compound = new CompoundTag();
                compound.putLong("Pos", pos.asLong());
                compound.putUUID("Player", player);
                list.add(compound);
            });
        }
        tag.put("Entries", list);
        return tag;
    }

    private Map<BlockPos, UUID> entriesFor(BlockPos pos) {
        return byChunk.computeIfAbsent(ChunkPos.asLong(pos), key -> new HashMap<>());
    }

    public void put(BlockPos pos, UUID player) {
        entriesFor(pos).put(pos.immutable(), player);
        this.setDirty();
    }

    public UUID get(BlockPos pos) {
        var entries = byChunk.get(ChunkPos.asLong(pos));
        return entries == null ? null : entries.get(pos);
    }

    public void remove(BlockPos pos) {
        long key = ChunkPos.asLong(pos);
        var entries = byChunk.get(key);
        if (entries != null && entries.remove(pos) != null) {
            if (entries.isEmpty()) byChunk.remove(key);
            this.setDirty();
        }
    }
}
