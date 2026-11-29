package net.v_black_cat.goetydelight.events;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.v_black_cat.goetydelight.init.ModBlockEntities;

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
    }
}
