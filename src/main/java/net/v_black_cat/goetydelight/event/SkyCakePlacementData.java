package net.v_black_cat.goetydelight.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 记录在 y≥255 放置的原版蛋糕及其放置者，用于之后按放置者判定「进入末地」进度。
 */
public class SkyCakePlacementData extends SavedData {
    private static final String DATA_NAME = "goetydelight_sky_cake_placements";

    private final Map<BlockPos, UUID> placers = new HashMap<>();

    public static SkyCakePlacementData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<SkyCakePlacementData>(
                        SkyCakePlacementData::new, SkyCakePlacementData::load),
                DATA_NAME);
    }

    public static SkyCakePlacementData load(CompoundTag tag, HolderLookup.Provider registries) {
        SkyCakePlacementData data = new SkyCakePlacementData();
        ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.hasUUID("Player")) {
                data.placers.put(BlockPos.of(entry.getLong("Pos")), entry.getUUID("Player"));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, UUID> entry : this.placers.entrySet()) {
            CompoundTag compound = new CompoundTag();
            compound.putLong("Pos", entry.getKey().asLong());
            compound.putUUID("Player", entry.getValue());
            list.add(compound);
        }
        tag.put("Entries", list);
        return tag;
    }

    public void put(BlockPos pos, UUID player) {
        this.placers.put(pos.immutable(), player);
        this.setDirty();
    }

    public UUID get(BlockPos pos) {
        return this.placers.get(pos);
    }

    public void remove(BlockPos pos) {
        if (this.placers.remove(pos) != null) {
            this.setDirty();
        }
    }
}
