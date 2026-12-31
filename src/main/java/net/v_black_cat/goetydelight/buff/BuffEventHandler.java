package net.v_black_cat.goetydelight.buff;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.v_black_cat.goetydelight.init.ModAttachments;

public final class BuffEventHandler {
    private BuffEventHandler() {}

    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide) return;
        ActiveBuffs buffs = living.getExistingDataOrNull(ModAttachments.ACTIVE_BUFFS);
        if (buffs != null) buffs.tick(living);
    }
}
