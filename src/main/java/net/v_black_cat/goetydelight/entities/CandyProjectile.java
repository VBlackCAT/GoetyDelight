package net.v_black_cat.goetydelight.entities;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.v_black_cat.goetydelight.block.CandyType;

public class CandyProjectile extends ThrowableProjectile {
    private static final EntityDataAccessor<String> DATA_TYPE =
            SynchedEntityData.defineId(CandyProjectile.class, EntityDataSerializers.STRING);

    /** 命中效果是否已经触发过（防止 onHitEntity / 事件两条路径重复应用） */
    private boolean hitEffectApplied;

    public CandyProjectile(EntityType<? extends CandyProjectile> type, Level level) {
        super(type, level);
    }

    public CandyProjectile(Level level, LivingEntity shooter, CandyType type) {
        super(ModEntities.CANDY_PROJECTILE.get(), shooter, level);
        this.setCandyType(type);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_TYPE, CandyType.RED.id);
    }

    public CandyType getCandyType() {
        CandyType type = CandyType.byId(this.entityData.get(DATA_TYPE));
        return type == null ? CandyType.RED : type;
    }

    public void setCandyType(CandyType type) {
        this.entityData.set(DATA_TYPE, type.id);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        this.applyHitEffect(result.getEntity());
        this.discard();
    }

    /**
     * 命中实体时应用糖果效果（只生效一次）。
     * 同时被 {@code onHitEntity} 与 {@code ProjectileImpactEvent} 调用，带标记防止重复。
     */
    public void applyHitEffect(Entity target) {
        if (this.hitEffectApplied || this.level().isClientSide) {
            return;
        }
        if (!(target instanceof LivingEntity living)) {
            return;
        }
        this.hitEffectApplied = true;
        this.getCandyType().applyEffect(living);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    living.getX(), living.getY() + living.getBbHeight() * 0.6D, living.getZ(),
                    8, 0.35D, 0.35D, 0.35D, 0.0D);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("CandyType", this.getCandyType().id);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CandyType")) {
            CandyType type = CandyType.byId(tag.getString("CandyType"));
            if (type != null) {
                this.setCandyType(type);
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}
