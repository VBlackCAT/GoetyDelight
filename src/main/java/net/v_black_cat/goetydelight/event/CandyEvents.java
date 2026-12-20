package net.v_black_cat.goetydelight.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.entities.CandyProjectile;

/**
 * 糖罐扔出的糖果命中实体：在 NeoForge 的弹射物命中事件里补一次效果应用。
 * <p>
 * {@code CandyProjectile#onHitEntity} 里也会调用；两边走同一个带"只生效一次"标记的入口，
 * 所以无论哪条路径先到，效果都保证只触发一次。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public final class CandyEvents {
    private CandyEvents() {
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof CandyProjectile candy)) {
            return;
        }
        if (candy.level().isClientSide) {
            return;
        }
        if (event.getRayTraceResult() instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target) {
            candy.applyHitEffect(target);
        }
    }
}
