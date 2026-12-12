package net.v_black_cat.goetydelight.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.api.event.PreSetHealthEvent;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.entities.TargetDummyEntity;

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

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();
        SoulCageBlockEntity cage = findCage(target);
        if (cage != null) {
            event.setCanceled(true);
            cage.collectDropsFromDeath(event.getDrops());
        }
    }

    @SubscribeEvent
    public static void onPreSetHealth(PreSetHealthEvent event) {
        LivingEntity entity = event.getEntity();
        SoulCageBlockEntity cage = findCage(entity);
        if (cage != null && cage.isFallbackDamageActive()) {
            try {
                event.setAmount(event.getAmount() + entity.getMaxHealth() * 0.01F);
            } catch (Exception ignored) {
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(net.minecraftforge.event.entity.living.LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        SoulCageBlockEntity cage = findCage(entity);
        if (cage == null) {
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
        SoulCageBlockEntity cage = findCage(target);
        if (cage != null) {
            event.setCanceled(true);
            cage.collectExperience(event.getDroppedExperience());
        }
    }




    @Nullable
    private static SoulCageBlockEntity findCage(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();
        if (!data.getBoolean("SoulCageFakeTarget")) {
            return null;
        }
        BlockPos cagePos = BlockPos.of(data.getLong("SoulCageCagePos"));
        String dimension = data.getString("SoulCageCageDim");
        if (entity.level().getServer() != null && !dimension.isEmpty()) {
            ServerLevel cageLevel = entity.level().getServer().getLevel(
                    ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dimension)));
            if (cageLevel != null && cageLevel.getBlockEntity(cagePos) instanceof SoulCageBlockEntity cage) {
                return cage;
            }
        }
        if (entity.level() instanceof ServerLevel serverLevel && serverLevel.getBlockEntity(cagePos) instanceof SoulCageBlockEntity cage) {
            return cage;
        }
        return null;
    }
}
