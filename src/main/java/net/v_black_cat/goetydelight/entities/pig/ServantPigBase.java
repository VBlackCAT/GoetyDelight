package net.v_black_cat.goetydelight.entities.pig;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Vivideru.Goety.common.entities.util.OwnerCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Pig already owns the animal/steering data. Supply storage for Goety's default methods here. */
abstract class ServantPigBase extends Pig implements IServant, OwnableEntity {
    private final OwnerCache ownerCache = new OwnerCache();
    private boolean hostileTargetGoalAdded;
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> OWNER_ID =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HOSTILE =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> NATURAL =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WANDERING =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STAYING =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> UPGRADED =
            SynchedEntityData.defineId(ServantPigBase.class, EntityDataSerializers.BOOLEAN);

    protected ServantPigBase(EntityType<? extends Pig> type, Level level) {
        super(type, level);
        checkHostility();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, Optional.empty());
        builder.define(OWNER_ID, -1);
        builder.define(HOSTILE, false);
        builder.define(NATURAL, false);
        builder.define(WANDERING, false);
        builder.define(STAYING, false);
        builder.define(UPGRADED, false);
    }

    @Override
    public LivingEntity getTrueOwner() {
        UUID id = getOwnerId();
        if (id == null || id.equals(getUUID()) || hasEffect(GoetyEffects.WILD_RAGE)) return null;
        if (!level().isClientSide) return ownerCache.get(level(), id);
        Entity candidate = level().getEntity(getOwnerClientId());
        return candidate instanceof LivingEntity owner && id.equals(owner.getUUID()) ? owner : null;
    }

    @Override public UUID getOwnerUUID() { return getOwnerId(); }
    @Override public LivingEntity getOwner() { return getTrueOwner(); }
    @Override public UUID getOwnerId() { return entityData.get(OWNER).orElse(null); }
    @Override public void setOwnerId(UUID id) { entityData.set(OWNER, Optional.ofNullable(id)); }
    @Override public int getOwnerClientId() { return entityData.get(OWNER_ID); }
    @Override public void setOwnerClientId(int id) { entityData.set(OWNER_ID, id); }
    @Override public boolean isHostile() { return entityData.get(HOSTILE); }
    @Override
    public void setHostile(boolean value) {
        entityData.set(HOSTILE, value);
        if (value && !hostileTargetGoalAdded) {
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                    player -> isHostile() && player != getTrueOwner() && !isAlliedTo(player)
                            && MobUtil.isOwnedTargetable(this, player)));
            hostileTargetGoalAdded = true;
        }
    }
    @Override public boolean isNatural() { return entityData.get(NATURAL); }
    @Override public void setNatural(boolean value) { entityData.set(NATURAL, value); }
    @Override public boolean isWandering() { return entityData.get(WANDERING); }
    @Override public void setWandering(boolean value) { entityData.set(WANDERING, value); }
    @Override public boolean isStaying() { return entityData.get(STAYING) && !isCommanded() && getControllingPassenger() == null; }
    @Override public void setStaying(boolean value) { entityData.set(STAYING, value); }
    @Override public boolean isUpgraded() { return entityData.get(UPGRADED); }
    @Override public void setUpgraded(boolean value) { entityData.set(UPGRADED, value); }

    @Override
    public void setTrueOwner(LivingEntity owner) {
        if (owner == null) return;
        setOwnerId(owner.getUUID());
        setOwnerClientId(owner.getId());
        setNatural(false);
        setFollowing();
        setPersistenceRequired();
        spawnUpgraded();
    }

    @Override public void removeTrueOwner() {
        IServant.super.removeTrueOwner();
        setFollowing();
    }

    @Override public void checkHostility() { IServant.super.checkHostility(); }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target != null && getPacifyTick() <= 0 && super.canAttack(target)
                && !(this instanceof PigServant servant && servant.isAlliedTo(target));
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return !isAlliedTo(other) && !isStaying() && super.canCollideWith(other);
    }

    @Override public void push(Entity other) { if (!isStaying() && !isAlliedTo(other)) super.push(other); }
    @Override protected void doPush(Entity other) { if (!isStaying() && !isAlliedTo(other)) super.doPush(other); }

    @Override
    public PlayerTeam getTeam() {
        LivingEntity owner = getTrueOwner();
        return owner != null && owner != this && !areOwnedByEachOther(owner) && owner.getTeam() != null
                ? owner.getTeam() : super.getTeam();
    }

    private boolean areOwnedByEachOther(LivingEntity owner) {
        return owner instanceof IOwned owned && owned.getTrueOwner() == this && getTrueOwner() == owner;
    }

    @Override
    public boolean isPersistenceRequired() {
        return super.isPersistenceRequired() || getTrueOwner() != null;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return isHostile();
    }

    private BlockPos boundPos, commandPos;
    private LivingEntity commandEntity, priorityTarget;
    private String boundDim = Level.OVERWORLD.location().toString();

    @Override public boolean canUpdateMove() { return true; }
    @Override public boolean isCommanded() { return commandPos != null; }
    @Override public BlockPos getCommandPos() { return commandPos; }
    @Override public LivingEntity getCommandPosEntity() { return commandEntity; }
    @Override public LivingEntity getPriorityTarget() { return priorityTarget; }
    @Override public BlockPos getBoundPos() { return boundPos; }
    @Override public String getBoundDim() { return boundDim; }
    @Override public void setBoundDim(String dim) { boundDim = dim; }

    @Override
    public void setBoundPos(BlockPos pos) {
        boundPos = pos;
        IServant.super.setBoundPos(pos);
    }

    @Override
    public void setCommandPos(BlockPos pos, boolean removeEntity) {
        if (removeEntity) commandEntity = null;
        commandPos = pos;
        setCommandTick(MathHelper.secondsToTicks(10));
    }

    @Override
    public void setCommandPosEntity(LivingEntity entity) {
        commandEntity = entity;
        if (entity != null) setCommandPos(entity.blockPosition(), false);
    }

    @Override
    public void setPriorityTarget(LivingEntity target) {
        if (target != null && !canAttack(target)) return;
        priorityTarget = target;
        IServant.super.setPriorityTarget(target);
    }

    @Override
    public void tryKill(Player player) {
        hurt(ModDamageSource.getDamageSource(level(), ModDamageSource.DISMISSED), Float.MAX_VALUE);
    }

    @Override
    public void tick() {
        super.tick();
        ownedTick();
        servantTick();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        saveOwnedData(tag);
        saveServantData(tag);
        // isStaying() temporarily returns false while executing a command.
        tag.putBoolean("staying", entityData.get(STAYING));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        readOwnedData(tag);
        readServantData(tag);
        if (tag.contains("commandTick")) setCommandTick(tag.getInt("commandTick"));
    }

    private List<GlobalPos> patrolRoute = List.of();
    @Override public List<GlobalPos> getPatrolRoute() { return patrolRoute; }
    @Override public void setPatrolRoute(List<GlobalPos> value) { patrolRoute = value; }

    private int patrolIndex;
    @Override public int getPatrolIndex() { return patrolIndex; }
    @Override public void setPatrolIndex(int value) { patrolIndex = value; }

    private int priorityTime;
    @Override public int getPriorityTime() { return priorityTime; }
    @Override public void setPriorityTime(int value) { priorityTime = value; }

    private BlockPos priorityPos;
    @Override public BlockPos getPriorityPos() { return priorityPos; }
    @Override public void setPriorityPos(BlockPos value) { priorityPos = value; }

    private int commandTick;
    @Override public int getCommandTick() { return commandTick; }
    @Override public void setCommandTick(int value) { commandTick = value; }

    private int noHealTime;
    @Override public int getNoHealTime() { return noHealTime; }
    @Override public void setNoHealTime(int value) { noHealTime = value; }

    private int killChance;
    @Override public int getKillChance() { return killChance; }
    @Override public void setKillChance(int value) { killChance = value; }

    private int pacifyTick;
    @Override public int getPacifyTick() { return pacifyTick; }
    @Override public void setPacifyTick(int value) { pacifyTick = value; }

    private int lifespan;
    @Override public int getLifespan() { return lifespan; }
    @Override public void setLifespan(int value) { lifespan = value; }

    private boolean hasLifespan;
    @Override public boolean hasLifespan() { return hasLifespan; }
    @Override public void setHasLifespan(boolean value) { hasLifespan = value; }

    private int hasSummonCheck;
    @Override public int getHasSummonCheck() { return hasSummonCheck; }
    @Override public void setHasSummonCheck(int value) { hasSummonCheck = value; }

    private int revivingTime;
    @Override public int getRevivingTime() { return revivingTime; }
    @Override public void setRevivingTime(int value) { revivingTime = value; }

    private BlockPos revivePos;
    @Override public BlockPos getRevivePos() { return revivePos; }
    @Override public void setRevivePos(BlockPos value) { revivePos = value; }

    private String reviveDim = Level.OVERWORLD.location().toString();
    @Override public String getReviveDim() { return reviveDim; }
    @Override public void setReviveDim(String value) { reviveDim = value; }

    private long ticketTime;
    @Override public long getTicketTime() { return ticketTime; }
    @Override public void setTicketTime(long value) { ticketTime = value; }

    @Override public long decreaseTicketTime() { return --ticketTime; }
}
