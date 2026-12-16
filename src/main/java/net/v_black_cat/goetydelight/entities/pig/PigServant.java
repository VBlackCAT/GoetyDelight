package net.v_black_cat.goetydelight.entities.pig;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ai.ServantHurtByTargetGoal;
import com.Polarice3.Goety.common.entities.ai.ServantPatrolGoal;
import com.Polarice3.Goety.common.entities.ai.SummonTargetGoal;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.v_black_cat.goetydelight.init.ModEntities;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public final class PigServant extends ServantPigBase {
    long nextRam;

    public PigServant(EntityType<? extends PigServant> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // Vanilla Pig has no attack attribute. Use the adult goat's ram damage.
        return Pig.createAttributes().add(Attributes.ATTACK_DAMAGE, 2.0);
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        AttributeInstance attackDamage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null) attackDamage.setBaseValue(isBaby() ? 1.0 : 2.0);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty,
                                        MobSpawnType reason, SpawnGroupData data) {
        // Goety's egg calls finalize again after assigning the crouching player.
        if (!isAddedToLevel()) data = super.finalizeSpawn(world, difficulty, reason, data);
        checkHostility();
        setNatural(reason != MobSpawnType.MOB_SUMMONED && getOwnerId() == null);
        if (getOwnerId() == null) {
            setWandering(true);
            setStaying(false);
        } else {
            setPersistenceRequired();
            if (!isGuardingArea() && !isPatrolling() && !isStaying()) setFollowing();
            if (getTrueOwner() != null) spawnUpgraded();
        }
        return data;
    }

    @Override
    public PigServant getBreedOffspring(ServerLevel level, AgeableMob other) {
        PigServant child = ModEntities.PIG_SERVANT.get().create(level);
        if (child != null) {
            child.copyTrueOwner(this);
            child.setWandering(getOwnerId() == null);
            if (isUpgraded() || other instanceof PigServant pig && pig.isUpgraded()) child.setUpgraded(true);
            if (isLimitedLife()) child.setLimitedLife(getLifespan());
        }
        return child;
    }

    @Override
    public boolean canFallInLove() {
        return !hasLifespan() && getLifespan() <= 0 && super.canFallInLove();
    }

    @Override
    public void setInLove(Player player) {
        if (!hasLifespan() && getLifespan() <= 0) super.setInLove(player);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Preserve Pig's actual goal objects, including both tempt predicates. FollowParent
        // normally has no flags, so it could otherwise overwrite a command or a ram path.
        for (WrappedGoal entry : List.copyOf(goalSelector.getAvailableGoals())) {
            Goal goal = entry.getGoal();
            if (goal instanceof FloatGoal) continue;
            goalSelector.removeGoal(goal);
            if (goal instanceof FollowParentGoal) goal.setFlags(EnumSet.of(Goal.Flag.MOVE));
            if (goal instanceof WaterAvoidingRandomStrollGoal) goal = new Summoned.WanderGoal<>(this, 1.0);
            addIdleGoal(goal instanceof FollowParentGoal ? 6 : entry.getPriority(), goal);
        }
        goalSelector.addGoal(2, new PigRamGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, getCommandSpeed(), true) {
            @Override public boolean canUse() { return canFight(getTarget()) && super.canUse(); }
            @Override public boolean canContinueToUse() { return canFight(getTarget()) && super.canContinueToUse(); }
        });
        addIdleGoal(2, new ServantPatrolGoal<>(this, getCommandSpeed()));
        addIdleGoal(5, new Summoned.FollowOwnerGoal<>(this, getFollowSpeed(), 10, 2));

        targetSelector.addGoal(1, new Owned.OwnerHurtByTargetGoal<>(this));
        targetSelector.addGoal(2, new Owned.OwnerHurtTargetGoal<>(this));
        targetSelector.addGoal(3, new ServantHurtByTargetGoal(this) {
            @Override public boolean canUse() {
                return super.canUse();
            }
        });
        targetSelector.addGoal(4, new SummonTargetGoal(this) {
            @Override public boolean canUse() {
                return getPacifyTick() <= 0 && super.canUse();
            }
        });
    }

    private void addIdleGoal(int priority, Goal goal) {
        goalSelector.addGoal(priority, new WrappedGoal(priority, goal) {
            private boolean available() {
                return getTarget() == null && !isCommanded() && !isStaying() && !isVehicle();
            }

            @Override public boolean canUse() { return available() && super.canUse(); }
            @Override public boolean canContinueToUse() { return available() && super.canContinueToUse(); }
        });
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        if (other == null) return false;
        if (other == this || super.isAlliedTo(other)) return true;
        UUID id = getOwnerId();
        if (id == null) return false;
        if (id.equals(other.getUUID()) || other instanceof OwnableEntity pet && id.equals(pet.getOwnerUUID())) return true;
        if (other instanceof IOwned owned && (id.equals(owned.getOwnerId()) || MobUtil.ownerStack(this, owned))) return true;
        if (other instanceof LivingEntity living && isAllyWith(living)) return true;
        LivingEntity master = getMasterOwner();
        if (master == null || master == this) return false;
        if (master == other || MobUtil.areAllies(master, other)) return true;
        LivingEntity theirOwner = other instanceof IOwned owned ? owned.getMasterOwner()
                : other instanceof OwnableEntity pet ? pet.getOwner() : null;
        return theirOwner != null && MobUtil.areAllies(master, theirOwner);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return super.canAttack(target);
    }

    boolean canFight(LivingEntity target) {
        return target != null && target == getTarget() && target.isAlive() && target.level() == level()
                && !isVehicle() && !isPassenger() && !isCommanded() && canAttack(target);
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target != null && isGuardingArea() && !isPrioritizing() && !isWithinGuard(target.blockPosition())) return;
        overrideSetTarget(target);
    }

    @Override
    public void overrideSetTarget(LivingEntity target) {
        super.setTarget(target != null && canAttack(target) ? target : null);
    }

    @Override
    public boolean doHurtTarget(Entity victim) {
        if (!(level() instanceof ServerLevel server) || !(victim instanceof LivingEntity target) || !canFight(target)) return false;
        DamageSource source = MobUtil.getServantAttack(this);
        if (!victim.hurt(source, (float)getAttributeValue(Attributes.ATTACK_DAMAGE))) return false;
        EnchantmentHelper.doPostAttackEffects(server, victim, source);
        setLastHurtMob(victim);
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (MobsConfig.ServantsMasterImmune.get() && attacker != null && attacker != getTrueOwner()
                && isAlliedTo(attacker) && (attacker instanceof IOwned || attacker instanceof OwnableEntity)) return false;
        if (!super.hurt(source, amount)) return false;
        setNoHealTime(MathHelper.secondsToTicks(MobsConfig.ServantHealHalt.get()));
        return true;
    }

    @Override public void thunderHit(ServerLevel level, LightningBolt lightning) {
        // A summoned pig must not convert into a zombified piglin and lose its owner/stance.
        if (getOwnerId() == null) super.thunderHit(level, lightning);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("RamCooldown", Math.max(0, nextRam - level().getGameTime()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        nextRam = level().getGameTime() + tag.getLong("RamCooldown");
    }
}
