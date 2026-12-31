package net.v_black_cat.goetydelight.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModAttachments;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.init.ModEffects;
import net.v_black_cat.goetydelight.util.BuffUtil;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static net.v_black_cat.goetydelight.GoetyDelight.LOGGER;

@EventBusSubscriber(modid = GoetyDelight.MODID)
public class WardenEffect extends MobEffect {
    public WardenEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x000000);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) return true;

        VibrationState state = entity.getData(ModAttachments.WARDEN_VIBRATIONS);
        if (state.remainingTicks > 0 && --state.remainingTicks == 0) {
            state.targetId = null;
        }
        // 首次注册和跨区段移动都由 DynamicGameEventListener 处理。
        state.listener.move(serverLevel);
        VibrationSystem.Ticker.tick(serverLevel, state.data, state);
        return true;
    }

    private static void detach(Entity entity, ServerLevel level) {
        VibrationState state = entity.removeData(ModAttachments.WARDEN_VIBRATIONS);
        if (state != null) state.listener.remove(level);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEffect().value() instanceof WardenEffect && event.getEntity().level() instanceof ServerLevel level) {
            detach(event.getEntity(), level);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        var instance = event.getEffectInstance();
        if (instance != null && instance.getEffect().value() instanceof WardenEffect
                && event.getEntity().level() instanceof ServerLevel level) {
            detach(event.getEntity(), level);
        }
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity().hasData(ModAttachments.WARDEN_VIBRATIONS)) {
            detach(event.getEntity(), level);
        }
    }

    @Override
    public void onMobRemoved(LivingEntity entity, int amplifier, Entity.RemovalReason reason) {
        super.onMobRemoved(entity, amplifier, reason);
        if (entity.level() instanceof ServerLevel level) detach(entity, level);
    }

    public static boolean hasDamageBoostAgainst(LivingEntity attacker, LivingEntity target) {
        if (attacker == null || target == null || !attacker.hasEffect(ModEffects.WARDEN)) return false;
        if (BuffUtil.hasBuff(target, ModBuffTypes.WARDEN_DETECTED.getId())) return true;
        VibrationState state = attacker.getExistingDataOrNull(ModAttachments.WARDEN_VIBRATIONS);
        return state != null && state.remainingTicks > 0 && target.getUUID().equals(state.targetId);
    }

    public static float getDamageBoostMultiplier() {
        return 1.5f;
    }

    /** 只随当前实体存在，重新载入或换维度后由效果的下一次 tick 重建。 */
    public static final class VibrationState implements VibrationSystem, VibrationSystem.User {
        private final VibrationSystem.Data data = new VibrationSystem.Data();
        private final DynamicGameEventListener<VibrationSystem.Listener> listener =
                new DynamicGameEventListener<>(new VibrationSystem.Listener(this));
        private UUID targetId;
        private int remainingTicks;

        @Override
        public VibrationSystem.Data getVibrationData() {
            return data;
        }

        @Override
        public VibrationSystem.User getVibrationUser() {
            return this;
        }

        private static final int LISTENER_RANGE = 16;
        private static final int DAMAGE_BOOST_DURATION = 100;
        private final EntityPositionSource positionSource;
        private final LivingEntity owner;

        public VibrationState(LivingEntity owner) {
            this.owner = owner;
            this.positionSource = new EntityPositionSource(owner, owner.getEyeHeight());
        }

        @Override
        public int getListenerRadius() {
            return LISTENER_RANGE;
        }

        @Override
        public PositionSource getPositionSource() {
            return this.positionSource;
        }

        @Override
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.WARDEN_CAN_LISTEN;
        }

        @Override
        public boolean canReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> event, GameEvent.Context context) {
            if (context != null && context.sourceEntity() == owner) return false;
            return true;
        }

        @Override
        public void onReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> event,
                                       @Nullable Entity source, @Nullable Entity projectile, float distance) {
            String srcName = (source != null ? source.getName().getString() : "Environment");
            LOGGER.debug("[WardenEffect] {} sensed vibration event from {}", owner.getName().getString(), srcName);

            if (source instanceof LivingEntity target && owner.hasEffect(ModEffects.WARDEN)) {
                targetId = target.getUUID();
                remainingTicks = DAMAGE_BOOST_DURATION;
                BuffUtil.applyBuff(target, ModBuffTypes.WARDEN_DETECTED.getId(), DAMAGE_BOOST_DURATION, 0);
            }

            // 粒子效果
            double dx = pos.getX() + level.random.nextDouble();
            double dy = pos.getY() + 1.0;
            double dz = pos.getZ() + level.random.nextDouble();
            level.sendParticles(ParticleTypes.SONIC_BOOM, dx, dy, dz, 1, 0, 0, 0, 0);
        }

        @Override
        public boolean requiresAdjacentChunksToBeTicking() {
            return false;
        }

        @Override
        public int calculateTravelTimeInTicks(float distance) {
            return Mth.floor(distance);
        }

        @Override
        public boolean isValidVibration(Holder<GameEvent> event, GameEvent.Context context) {
            return true;
        }

        @Override
        public void onDataChanged() {
        }
    }
}