package net.v_black_cat.goetydelight.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.v_black_cat.goetydelight.block.SoulCageBlock;
import net.v_black_cat.goetydelight.block.SoulCageBlockEntity;
import net.v_black_cat.goetydelight.init.ModServerConfig;
import org.jetbrains.annotations.Nullable;

/**
 * 灵魂之笼弹出的靶子实体。
 * <p>
 * 无 AI、不移动、不掉血：只负责把受到的攻击（近战 / 弹射物 / 法术 / 右键攻击等，凡是走
 * {@link #hurt(DamageSource, float)} 的伤害都会记录）转交给绑定方块。
 */
public class TargetDummyEntity extends ArmorStand {
    @Nullable
    private BlockPos cagePos;

    public TargetDummyEntity(EntityType<? extends ArmorStand> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setSilent(true);
        this.setInvulnerable(false);
        this.noPhysics = true;
        this.setCustomName(Component.translatable("entity.goetydelight.target_dummy"));
        this.setCustomNameVisible(true);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(ModServerConfig.getSoulCageDummyMaxHealth());
        }
    }

    public void setCagePos(@Nullable BlockPos pos) {
        this.cagePos = pos;
    }

    @Nullable
    public BlockPos getCagePos() {
        return this.cagePos;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        this.setDeltaMovement(Vec3.ZERO);
        BlockPos pos = this.cagePos;
        if (pos == null) {
            this.discard();
            return;
        }
        BlockEntity blockEntity = this.level().getBlockEntity(pos);
        if (!(this.level().getBlockState(pos).getBlock() instanceof SoulCageBlock)
                || !(blockEntity instanceof SoulCageBlockEntity cage)
                || !cage.isSpawnDummy()) {
            if (blockEntity instanceof SoulCageBlockEntity cage) {
                cage.setSpawnDummy(false);
            }
            this.discard();
            return;
        }
        Vec3 target = Vec3.atBottomCenterOf(pos.above());
        double lift = cage.getShuaProgress(0.0F) * 0.5D;
        target = target.add(0.0D, lift, 0.0D);
        if (this.position().distanceToSqr(target) > 1.0E-4D) {
            this.moveTo(target.x, target.y, target.z, this.getYRot(), this.getXRot());
        }
        if (!this.isAlive() || this.getHealth() <= 0.0F) {
            this.discard();
        }
    }

    @Override
    public void setHealth(float health) {
        // 废置 setHealth：靶子永远保持满血。
    }

    @Override
    public float getHealth() {
        return this.getMaxHealth();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || this.isRemoved()) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker == null) {
            attacker = source.getDirectEntity();
        }
        this.captureAttack(source, amount, attacker);
        this.level().playSound(null, this.blockPosition(), SoundEvents.ARMOR_STAND_HIT, SoundSource.NEUTRAL, 0.6F, 1.0F);
        return false;
    }

    /** 事件（AttackEntityEvent / 弹射物 / 右键交互等）记录的入口。 */
    public void captureAttack(@Nullable DamageSource source, float amount, @Nullable Entity attacker) {
        if (this.level().isClientSide || this.isRemoved() || attacker == null || attacker == this) {
            return;
        }
        BlockPos pos = this.cagePos;
        if (pos == null) {
            return;
        }
        BlockEntity blockEntity = this.level().getBlockEntity(pos);
        if (blockEntity instanceof SoulCageBlockEntity cage) {
            cage.recordAttack(source, amount, attacker);
        }
    }

    public void captureInteraction(@Nullable LivingEntity attacker) {
        if (this.level().isClientSide || this.isRemoved() || attacker == null || attacker == this) {
            return;
        }
        BlockPos pos = this.cagePos;
        if (pos == null) {
            return;
        }
        BlockEntity blockEntity = this.level().getBlockEntity(pos);
        if (blockEntity instanceof SoulCageBlockEntity cage) {
            cage.recordInteraction(attacker);
        }
    }

    @Override
    public boolean skipAttackInteraction(Entity entity) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0D;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public void die(DamageSource source) {
        BlockPos pos = this.cagePos;
        if (pos != null && !this.level().isClientSide) {
            BlockEntity blockEntity = this.level().getBlockEntity(pos);
            if (blockEntity instanceof SoulCageBlockEntity cage) {
                cage.setSpawnDummy(false);
            }
        }
        this.discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.cagePos != null) {
            tag.putLong("CagePos", this.cagePos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.cagePos = tag.contains("CagePos") ? BlockPos.of(tag.getLong("CagePos")) : null;
    }

    public boolean isEffectiveAi() {
        return false;
    }

    public boolean canChangeDimensions() {
        return false;
    }
}
