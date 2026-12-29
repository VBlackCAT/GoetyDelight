package net.v_black_cat.goetydelight.screen;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.v_black_cat.goetydelight.init.ModBlocks;
import net.v_black_cat.goetydelight.init.ModMenuTypes;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;

import java.util.Objects;

/**
 * 灵魂之笼 GUI：27 格存储 + 灵魂槽 + 生物槽 + 36 格玩家背包。
 */
public class SoulCageMenu extends AbstractContainerMenu {
    public static final int STORAGE_COLUMNS = 9;
    public static final int STORAGE_ROWS = 3;
    public static final int SLOT_SPACING = 18;
    public static final int STORAGE_START_X = 11;
    public static final int STORAGE_START_Y = 96;
    public static final int SOUL_SLOT_X = 11;
    public static final int SOUL_SLOT_Y = 63;
    public static final int MOB_SLOT_X = 55;
    public static final int MOB_SLOT_Y = 63;
    public static final int PLAYER_START_X = 11;
    public static final int PLAYER_START_Y = 164;
    public static final int HOTBAR_Y = 219;

    private final SoulCageBlockEntity blockEntity;
    private final ItemStackHandler inventory;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    public SoulCageMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, buffer),
                playerInventory.player.level().isClientSide ? new SimpleContainerData(SoulCageBlockEntity.DATA_COUNT) : null);
    }

    public SoulCageMenu(int containerId, Inventory playerInventory, SoulCageBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity);
    }

    private SoulCageMenu(int containerId, Inventory playerInventory, SoulCageBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.SOUL_CAGE.get(), containerId);
        this.blockEntity = blockEntity;
        this.inventory = blockEntity.getInventory();
        this.data = data == null ? new SimpleContainerData(SoulCageBlockEntity.DATA_COUNT) : data;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        for (int row = 0; row < STORAGE_ROWS; row++) {
            for (int col = 0; col < STORAGE_COLUMNS; col++) {
                int index = row * STORAGE_COLUMNS + col;
                this.addSlot(new SlotItemHandler(this.inventory, index,
                        STORAGE_START_X + col * SLOT_SPACING, STORAGE_START_Y + row * SLOT_SPACING));
            }
        }

        this.addSlot(new SlotItemHandler(this.inventory, SoulCageBlockEntity.SOUL_SLOT, SOUL_SLOT_X, SOUL_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return SoulCageBlockEntity.isSoulSource(stack);
            }
        });

        this.addSlot(new SlotItemHandler(this.inventory, SoulCageBlockEntity.MOB_SLOT, MOB_SLOT_X, MOB_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return SoulCageBlockEntity.isMobCage(stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        PLAYER_START_X + col * SLOT_SPACING, PLAYER_START_Y + row * SLOT_SPACING));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, PLAYER_START_X + col * SLOT_SPACING, HOTBAR_Y));
        }

        this.addDataSlots(this.data);
    }

    private static SoulCageBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf buffer) {
        Objects.requireNonNull(playerInventory, "playerInventory");
        Objects.requireNonNull(buffer, "buffer");
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(buffer.readBlockPos());
        if (blockEntity instanceof SoulCageBlockEntity cage) {
            return cage;
        }
        throw new IllegalStateException("Soul cage block entity not found: " + blockEntity);
    }

    public SoulCageBlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    public int getDataValue(int index) {
        return this.data.get(index);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level() == this.blockEntity.getLevel()
                && player.level().getBlockEntity(this.blockEntity.getBlockPos()) == this.blockEntity
                && stillValid(this.access, player, ModBlocks.SOUL_CAGE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copied = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copied = stack.copy();
            if (index < SoulCageBlockEntity.SLOT_COUNT) {
                if (!this.moveItemStackTo(stack, SoulCageBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (SoulCageBlockEntity.isSoulSource(stack)) {
                    if (!this.moveItemStackTo(stack, SoulCageBlockEntity.SOUL_SLOT, SoulCageBlockEntity.SOUL_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (SoulCageBlockEntity.isMobCage(stack)) {
                    if (!this.moveItemStackTo(stack, SoulCageBlockEntity.MOB_SLOT, SoulCageBlockEntity.MOB_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, 0, SoulCageBlockEntity.STORAGE_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == copied.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return copied;
    }
}
