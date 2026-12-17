package net.v_black_cat.goetydelight.events;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.entities.TargetDummyEntity;

import java.util.ArrayList;
import java.util.List;

public final class SoulCageEvents {
    private SoulCageEvents() {
    }

    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getTarget() instanceof TargetDummyEntity dummy) {
            dummy.captureInteraction(event.getEntity());
        }
    }

    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof TargetDummyEntity dummy) {
            dummy.captureInteraction(event.getEntity());
        }
    }

    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof TargetDummyEntity dummy)) {
            return;
        }
        Entity owner = event.getProjectile().getOwner();
        if (owner instanceof LivingEntity living) {
            dummy.captureAttack(null, 1.0F, living);
        }
    }

    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof TargetDummyEntity dummy) {
            Entity attacker = event.getSource().getEntity();
            if (attacker == null) {
                attacker = event.getSource().getDirectEntity();
            }
            dummy.captureAttack(event.getSource(), event.getNewDamage(), attacker);
        }
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity target = event.getEntity();
        SoulCageBlockEntity cage = findCage(target);
        if (cage != null) {
            event.setCanceled(true);
            cage.collectDropsFromDeath(event.getDrops());
        }
    }

    public static void onLivingHeal(LivingHealEvent event) {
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

    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        LivingEntity target = event.getEntity();
        SoulCageBlockEntity cage = findCage(target);
        if (cage != null) {
            event.setCanceled(true);
            cage.collectExperience(event.getDroppedExperience());
        }
    }

    /**
     * 灵魂之笼的防爆区：固定生物的位置（笼子上方一格）连同它周围一圈，共 3x3x3 格。
     * <p>
     * 笼子<b>运行期间</b>：
     * <ul>
     *   <li>防爆区里产生的爆炸直接取消 —— 区域内根本不会产生爆炸；</li>
     *   <li>区外打进来的爆炸，把区内的方块和实体从影响列表里摘掉 —— 爆炸传不进来。</li>
     * </ul>
     */
    private static final int CAGE_ZONE_RADIUS = 1;
    private static final int CAGE_ZONE_HEIGHT = 2;

    public static void onExplosionStart(ExplosionEvent.Start event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        Explosion explosion = event.getExplosion();
        // 灵魂之笼刷取实体的爆炸一律取消：笼子是在"离线"模拟那只生物（苦力怕/凋灵等），
        // 它受伤后仍然会走自身的 explode 逻辑，位置就在笼子里。这类爆炸跟爆炸中心无关，直接抹掉。
        if (isCageFarmedEntity(explosion.getDirectSourceEntity())
                || isCageFarmedEntity(explosion.getIndirectSourceEntity())) {
            event.setCanceled(true);
            return;
        }
        // 区外爆炸对笼区的方块和实体影响由 Detonate 阶段过滤。
    }

    /**
     * 是否是灵魂之笼刷取的实体：笼子模拟的生物（{@code SoulCageFakeTarget} 标记）或它的假目标替身。
     */
    private static boolean isCageFarmedEntity(@Nullable Entity entity) {
        return entity instanceof TargetDummyEntity
                || (entity != null && entity.getPersistentData().getBoolean("SoulCageFakeTarget"));
    }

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

        // 防爆区相对笼子坐标是 x/z ±1、y ~ y+2，反推一次扫描范围即可
        List<BlockPos> cages = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(minX - 1, minY - 2, minZ - 1, maxX + 1, maxY, maxZ + 1)) {
            if (level.getBlockEntity(pos) instanceof SoulCageBlockEntity cage && cage.isRunning()) {
                cages.add(pos.immutable());
            }
        }
        if (cages.isEmpty()) {
            return;
        }
        affected.removeIf(pos -> isInCageZone(cages, pos));
        event.getAffectedEntities().removeIf(entity -> isInCageZone(cages, BlockPos.containing(entity.position())));
    }

    /**
     * 找覆盖该位置的、正在运行的灵魂之笼（防爆区以笼子为中心：x/z ±1、y ~ y+2）。
     */
    @Nullable
    private static SoulCageBlockEntity findRunningCageCovering(Level level, BlockPos pos) {
        for (int dy = -CAGE_ZONE_HEIGHT; dy <= 0; dy++) {
            for (int dx = -CAGE_ZONE_RADIUS; dx <= CAGE_ZONE_RADIUS; dx++) {
                for (int dz = -CAGE_ZONE_RADIUS; dz <= CAGE_ZONE_RADIUS; dz++) {
                    if (level.getBlockEntity(pos.offset(dx, dy, dz)) instanceof SoulCageBlockEntity cage
                            && cage.isRunning()) {
                        return cage;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isInCageZone(List<BlockPos> cages, BlockPos pos) {
        for (BlockPos cage : cages) {
            if (Math.abs(pos.getX() - cage.getX()) <= CAGE_ZONE_RADIUS
                    && Math.abs(pos.getZ() - cage.getZ()) <= CAGE_ZONE_RADIUS
                    && pos.getY() >= cage.getY()
                    && pos.getY() <= cage.getY() + CAGE_ZONE_HEIGHT) {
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
                    ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(dimension.split(":", 2)[0], dimension.split(":", 2).length > 1 ? dimension.split(":", 2)[1] : "overworld")));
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
