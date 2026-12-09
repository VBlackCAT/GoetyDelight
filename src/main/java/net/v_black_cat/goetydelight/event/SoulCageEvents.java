package net.v_black_cat.goetydelight.event;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.api.event.PreSetHealthEvent;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.entities.TargetDummyEntity;

/**
 * 靶子实体的攻击事件采集。
 * <p>
 * {@link TargetDummyEntity#hurt} 只覆盖真正造成伤害的路径；这里补充事件层面的攻击：
 * 玩家左键（AttackEntityEvent）、右键交互（EntityInteract）、弹射物命中（ProjectileImpactEvent），
 * 以及可能由其它模组手动触发的 LivingAttack/LivingHurt 事件。多次记录同一 tick 时以后者为准。
 */
@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulCageEvents {
    private SoulCageEvents() {
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getTarget() instanceof TargetDummyEntity dummy) {
            dummy.captureInteraction(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof TargetDummyEntity dummy) {
            dummy.captureInteraction(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof TargetDummyEntity dummy)) {
            return;
        }
        Entity owner = event.getProjectile().getOwner();
        if (owner instanceof LivingEntity living) {
            dummy.captureAttack(null, 1.0F, living);
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof TargetDummyEntity dummy) {
            Entity attacker = event.getSource().getEntity();
            if (attacker == null) {
                attacker = event.getSource().getDirectEntity();
            }
            dummy.captureAttack(event.getSource(), event.getAmount(), attacker);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof TargetDummyEntity dummy) {
            Entity attacker = event.getSource().getEntity();
            if (attacker == null) {
                attacker = event.getSource().getDirectEntity();
            }
            dummy.captureAttack(event.getSource(), event.getAmount(), attacker);
        }
    }

    /** 假目标实体真正死亡时，把原版/模组结算出的掉落直接收进灵魂之笼。 */
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();
        CompoundTag data = target.getPersistentData();
        if (!data.getBoolean("SoulCageFakeTarget")) {
            return;
        }
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos cagePos = BlockPos.of(data.getLong("SoulCageCagePos"));
        if (serverLevel.getBlockEntity(cagePos) instanceof SoulCageBlockEntity cage) {
            event.setCanceled(true);
            cage.collectDropsFromDeath(event.getDrops());
        }
    }

    /** 15 秒无掉血后的保底伤害：在 PreSetHealthEvent 里补 1% 最大生命值。 */
    @SubscribeEvent
    public static void onPreSetHealth(PreSetHealthEvent event) {
        LivingEntity entity = event.getEntity();
        CompoundTag data = entity.getPersistentData();
        if (!data.getBoolean("SoulCageFakeTarget")) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos cagePos = BlockPos.of(data.getLong("SoulCageCagePos"));
        if (serverLevel.getBlockEntity(cagePos) instanceof SoulCageBlockEntity cage && cage.isFallbackDamageActive()) {
            try {
                event.setAmount(event.getAmount() + entity.getMaxHealth() * 0.01F);
            } catch (Exception ignored) {
            }
        }
    }

    /** 30 次攻击后逐步压制治疗：每 30 次 -10%，300 次完全禁疗。 */
    @SubscribeEvent
    public static void onLivingHeal(net.minecraftforge.event.entity.living.LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        CompoundTag data = entity.getPersistentData();
        if (!data.getBoolean("SoulCageFakeTarget")) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos cagePos = BlockPos.of(data.getLong("SoulCageCagePos"));
        if (!(serverLevel.getBlockEntity(cagePos) instanceof SoulCageBlockEntity cage)) {
            return;
        }
        float multiplier = cage.getHealMultiplier();
        if (multiplier <= 0.0F) {
            event.setCanceled(true);
        } else if (multiplier < 1.0F) {
            event.setAmount(event.getAmount() * multiplier);
        }
    }

    @SubscribeEvent
    public static void onLivingExperienceDrop(net.minecraftforge.event.entity.living.LivingExperienceDropEvent event) {
        LivingEntity target = event.getEntity();
        CompoundTag data = target.getPersistentData();
        if (!data.getBoolean("SoulCageFakeTarget")) {
            return;
        }
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos cagePos = BlockPos.of(data.getLong("SoulCageCagePos"));
        if (serverLevel.getBlockEntity(cagePos) instanceof SoulCageBlockEntity cage) {
            event.setCanceled(true);
            cage.collectExperience(event.getDroppedExperience());
        }
    }
}
