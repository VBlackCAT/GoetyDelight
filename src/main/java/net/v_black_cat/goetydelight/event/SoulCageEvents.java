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
import net.minecraftforge.event.level.ExplosionEvent;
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

import java.util.ArrayList;
import java.util.List;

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

    /**
     * 灵魂之笼的防爆区：固定生物的位置（笼子上方一格）连同它周围一圈，一共 3x3x3 格不参与爆炸破坏。
     * 笼子本身抗爆 2400 已经炸不掉，这里保护的是它周围的地形/装饰方块。
     */
    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        List<BlockPos> affected = event.getAffectedBlocks();
        if (affected.isEmpty()) {
            return;
        }

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : affected) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }

        // 防爆区相对笼子坐标是 x/z ±1、y ~ y+2，所以反推一次扫描范围即可
        List<BlockPos> cages = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(minX - 1, minY - 2, minZ - 1, maxX + 1, maxY, maxZ + 1)) {
            if (level.getBlockEntity(pos) instanceof SoulCageBlockEntity) {
                cages.add(pos.immutable());
            }
        }
        if (cages.isEmpty()) {
            return;
        }
        affected.removeIf(pos -> isProtectedByCage(cages, pos));
    }

    private static boolean isProtectedByCage(List<BlockPos> cages, BlockPos pos) {
        for (BlockPos cage : cages) {
            if (Math.abs(pos.getX() - cage.getX()) <= 1
                    && Math.abs(pos.getZ() - cage.getZ()) <= 1
                    && pos.getY() >= cage.getY()
                    && pos.getY() <= cage.getY() + 2) {
                return true;
            }
        }
        return false;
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
