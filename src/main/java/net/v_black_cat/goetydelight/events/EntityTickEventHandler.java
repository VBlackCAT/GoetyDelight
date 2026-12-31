package net.v_black_cat.goetydelight.events;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.v_black_cat.goetydelight.buff.BuffEventHandler;
import net.v_black_cat.goetydelight.buff.effect.impl.MinionBoostBuffEffect;

public class EntityTickEventHandler {
    public static void onEntityTick(EntityTickEvent.Post event) {
        BuffEventHandler.onEntityTick(event);
        if (event.getEntity() instanceof LivingEntity minion && minion instanceof IOwned owned
                && !minion.level().isClientSide && (minion.tickCount + minion.getId()) % 20 == 0) {
            MinionBoostBuffEffect.reconcile(minion, owned);
        }
    }
}
