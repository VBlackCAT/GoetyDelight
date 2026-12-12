package net.v_black_cat.goetydelight.entities;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity living) {
            this.getCandyType().applyEffect(living);
        }
        this.discard();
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
