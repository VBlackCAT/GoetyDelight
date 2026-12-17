package net.v_black_cat.goetydelight.events;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.v_black_cat.goetydelight.init.ModBlockEntities;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;

/**
 * NeoForge 能力注册。
 */
public final class CapabilityEventHandler {

    private CapabilityEventHandler() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.BAKAHAOZI_BE.get(),
                (blockEntity, side) -> blockEntity.getWaterTank()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.SOUL_CAGE_BE.get(),
                (blockEntity, side) -> side == null || side == net.minecraft.core.Direction.DOWN
                        ? blockEntity.getStorageHandler() : null
        );
    }
}
