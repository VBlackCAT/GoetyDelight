package net.v_black_cat.goetydelight.entities.pig;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.RamTarget;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.goat.GoatAi;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Pig charge goal using vanilla goat windup, range, speed, and cooldown values. */
final class PigRamGoal extends Goal {
    private final PigServant pig;
    private LivingEntity target;
    private int ticks;
    private Vec3 destination;
    private Vec3 direction;

    PigRamGoal(PigServant pig) {
        this.pig = pig;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (pig.nextRam > pig.level().getGameTime() || !pig.onGround() || pig.isCommanded()) return false;
        LivingEntity enemy = pig.getTarget();
        if (!pig.canFight(enemy)) return false;
        double distance = pig.distanceToSqr(enemy);
        return distance >= Mth.square(GoatAi.RAM_MIN_DISTANCE) && distance <= Mth.square(GoatAi.RAM_MAX_DISTANCE)
                && pig.getSensing().hasLineOfSight(enemy);
    }

    @Override
    public void start() {
        pig.getNavigation().stop();
        target = pig.getTarget();
        ticks = 0;
        destination = null;
        pig.playSound(SoundEvents.GOAT_PREPARE_RAM);
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public boolean canContinueToUse() {
        return pig.canFight(target) && !pig.isCommanded() && ticks < GoatAi.RAM_PREPARE_TIME + RamTarget.TIME_OUT_DURATION
                && pig.getSensing().hasLineOfSight(target);
    }

    @Override
    public void tick() {
        if (!canContinueToUse()) return;
        if (destination == null) {
            pig.getLookControl().setLookAt(target, pig.getMaxHeadYRot(), pig.getMaxHeadXRot());
            if (++ticks < GoatAi.RAM_PREPARE_TIME) return;
            destination = target.position();
            direction = destination.subtract(pig.position()).multiply(1, 0, 1).normalize();
            double launchDistance = pig.distanceToSqr(target);
            if (launchDistance > Mth.square(GoatAi.RAM_MAX_DISTANCE)
                    || launchDistance < Mth.square(GoatAi.RAM_MIN_DISTANCE)
                    || !pig.getNavigation().moveTo(destination.x, destination.y, destination.z, 3.0)) {
                target = null;
                return;
            }
        }
        ++ticks;
        pig.getLookControl().setLookAt(destination.x, destination.y, destination.z);
        if (pig.getBoundingBox().inflate(0.15).intersects(target.getBoundingBox())) {
            float speed = Mth.clamp(pig.getSpeed() * RamTarget.RAM_SPEED_FORCE_FACTOR, 0.2F, 3.0F);
            if (pig.canFight(target)) {
                pig.doHurtTarget(target);
                float force = pig.isBaby() ? GoatAi.BABY_RAM_KNOCKBACK_FORCE : GoatAi.ADULT_RAM_KNOCKBACK_FORCE;
                target.knockback(speed * force, -direction.x, -direction.z);
                pig.playSound(SoundEvents.GOAT_RAM_IMPACT);
            }
            target = null;
        } else if (pig.horizontalCollision || pig.getNavigation().isDone()) {
            target = null;
        }
        if (target == null) pig.getNavigation().stop();
    }

    @Override
    public void stop() {
        pig.getNavigation().stop();
        pig.nextRam = pig.level().getGameTime() + pig.getRandom().nextIntBetweenInclusive(600, 6000);
        target = null;
        destination = null;
    }
}
