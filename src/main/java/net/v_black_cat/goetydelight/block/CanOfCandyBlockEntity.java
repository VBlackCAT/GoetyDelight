package net.v_black_cat.goetydelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;

public class CanOfCandyBlockEntity extends BlockEntity {
    private static final String TAG_CANDIES = "Candies";

    private final CandyType[] candies = new CandyType[CanOfCandySlots.CAPACITY];

    public CanOfCandyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAN_OF_CANDY_BE.get(), pos, state);
    }

    public boolean addCandy(CandyType type) {
        for (int i = 0; i < this.candies.length; i++) {
            if (this.candies[i] == null) {
                this.candies[i] = type;
                this.setChanged();
                this.sync();
                return true;
            }
        }
        return false;
    }

    @Nullable
    public CandyType removeLastCandy() {
        for (int i = this.candies.length - 1; i >= 0; i--) {
            if (this.candies[i] != null) {
                CandyType type = this.candies[i];
                this.candies[i] = null;
                this.setChanged();
                this.sync();
                return type;
            }
        }
        return null;
    }

    @Nullable
    public CandyType getLastCandy() {
        for (int i = this.candies.length - 1; i >= 0; i--) {
            if (this.candies[i] != null) {
                return this.candies[i];
            }
        }
        return null;
    }

    public int getCount() {
        int count = 0;
        for (CandyType type : this.candies) {
            if (type != null) {
                count++;
            }
        }
        return count;
    }

    public boolean isEmpty() {
        return this.getCount() == 0;
    }

    public boolean isFull() {
        return this.getCount() >= this.candies.length;
    }

    public CandyType[] getCandies() {
        return this.candies.clone();
    }

    public void setCandies(CandyType[] types) {
        for (int i = 0; i < this.candies.length; i++) {
            this.candies[i] = i < types.length ? types[i] : null;
        }
        this.setChanged();
        this.sync();
    }

    private void sync() {
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        java.util.Arrays.fill(this.candies, null);
        ListTag list = tag.getList(TAG_CANDIES, Tag.TAG_STRING);
        for (int i = 0; i < Math.min(list.size(), this.candies.length); i++) {
            this.candies[i] = CandyType.byId(list.getString(i));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (CandyType type : this.candies) {
            list.add(net.minecraft.nbt.StringTag.valueOf(type == null ? "" : type.id));
        }
        tag.put(TAG_CANDIES, list);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        this.saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        this.load(tag);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) {
            this.load(packet.getTag());
        }
    }
}
