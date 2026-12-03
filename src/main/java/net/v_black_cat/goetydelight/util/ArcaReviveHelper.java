package net.v_black_cat.goetydelight.util;

import com.Polarice3.Goety.common.capabilities.soulenergy.ISoulEnergy;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 灵魂方舟（Arca）的死亡保护。
 *
 * <p>Goety 原本把这段判断放在 {@code SoulEnergyEvents#onLivingDeathEvent} 里，
 * 只有真正触发 {@code die()} / {@code LivingDeathEvent} 时才会执行。
 * 但有些死亡途径（其它模组直接 {@code setHealth(0)}、命令或脚本击杀等）
 * 不会走到死亡事件，方舟就不会生效。</p>
 *
 * <p>因此这里把“是否复活”的判断复刻到 {@code LivingEntity#setHealth} 的尾部，
 * 由 {@code LivingEntityArcaReviveMixin} 在血量落到 0 时调用。
 * 只处理原本会“复活成功”的分支；原本不复活的分支仍然交给 Goety 的
 * {@code LivingDeathEvent} 处理，避免改变巫妖死亡等原有行为。</p>
 */
public final class ArcaReviveHelper {

    /**
     * 防止 {@link #tryRevive(Player)} 内部再次调用 {@code setHealth(1.0F)} 时重入。
     * 服务端是单线程的，一个静态标记即可。
     */
    private static boolean reviving = false;

    /**
     * 记录“刚刚在 setHealth 里被方舟救活”的玩家及其游戏刻。
     *
     * <p>有些代码（包括本模组的玛瑙剑）会先 {@code setHealth(0)} 再手动调用
     * {@code die()}。此时方舟已经在 setHealth 尾部复活过，但紧接着的 die()
     * 仍会走一遍死亡流程：灵魂已被扣光，Goety 的 LivingDeathEvent 不会再救一次，
     * 玩家就会“复活到方舟旁边然后立刻死亡”。在 ServerPlayer#die 头部拦掉这一次
     * die() 调用即可。</p>
     *
     * <p>只在同一游戏刻内有效：下一次血量归零会先清掉旧记录，因此不会误挡
     * 之后真正的新死亡。</p>
     */
    private static final Map<Player, Long> PENDING_DIE_GUARD = new WeakHashMap<>();

    private ArcaReviveHelper() {
    }

    /**
     * 尝试在血量归零时触发方舟复活。只在服务端调用。
     *
     * @return 是否成功复活（调用方据此决定是否阻止后续死亡流程）
     */
    public static boolean tryRevive(Player player) {
        // 新的血量归零事件：上一次复活留下的 die() 保护已经过期。
        PENDING_DIE_GUARD.remove(player);

        if (reviving || player.isRemoved() || player.deathTime > 0 || player.tickCount <= 0) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel)) {
            return false;
        }

        ISoulEnergy soulEnergy = SEHelper.getCapability(player);
        if (soulEnergy == null || !soulEnergy.getSEActive()) {
            return false;
        }
        if (soulEnergy.getArcaBlock() == null) {
            return false;
        }

        boolean lich = LichdomHelper.isLich(player);
        // 与 Goety 原判断一致：普通玩家只看 ArcaUndying，巫妖额外看 ArcaLichUndying。
        if (!MainConfig.ArcaUndying.get()
                && !(MainConfig.ArcaLichUndying.get() && lich)) {
            return false;
        }

        if (lich) {
            if (MainConfig.LichNoSERemove.get()) {
                // 灵魂不足时不复活；让原版死亡事件继续处理“巫妖陨落”的音效与粒子。
                if (soulEnergy.getSoulEnergy() < MainConfig.MaxSouls.get()) {
                    return false;
                }
                return markRevived(player, reviveLich(player));
            }
            // LichNoSERemove 关闭时，巫妖只要方舟还在就必定复活，灵魂不足则附加灵魂饥饿。
            return markRevived(player, reviveLichWithoutSoulRequirement(player, soulEnergy));
        }

        if (soulEnergy.getSoulEnergy() < MainConfig.MaxSouls.get()) {
            return false;
        }
        return markRevived(player, reviveNormal(player));
    }

    /**
     * 供 {@code ServerPlayer#die} 的 Mixin 调用：如果该玩家刚刚被方舟救活，
     * 且 die() 发生在同一游戏刻，则拦截这一次死亡。
     */
    public static boolean consumeImmediateDieGuard(Player player) {
        Long revivedTick = PENDING_DIE_GUARD.remove(player);
        return revivedTick != null && revivedTick == player.level().getGameTime();
    }

    private static boolean markRevived(Player player, boolean revived) {
        if (revived) {
            PENDING_DIE_GUARD.put(player, player.level().getGameTime());
        }
        return revived;
    }

    /**
     * 普通玩家（以及 {@code LichNoSERemove = false} 的巫妖）的复活表现。
     */
    private static boolean reviveNormal(Player player) {
        reviving = true;
        try {
            SEHelper.teleportToArca(player);
            player.setHealth(1.0F);
            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            playReviveSound(player);
            consumeSouls(player);
            return true;
        } finally {
            reviving = false;
        }
    }

    /**
     * 巫妖在 {@code LichNoSERemove = true} 且灵魂充足时的复活表现。
     */
    private static boolean reviveLich(Player player) {
        reviving = true;
        try {
            SEHelper.teleportToArca(player);
            player.setHealth(1.0F);
            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            playReviveSound(player);
            consumeSouls(player);
            return true;
        } finally {
            reviving = false;
        }
    }

    /**
     * 巫妖在 {@code LichNoSERemove = false} 时的复活：无论灵魂是否充足都会复活，
     * 灵魂不足则施加灵魂饥饿。
     */
    private static boolean reviveLichWithoutSoulRequirement(Player player, ISoulEnergy soulEnergy) {
        reviving = true;
        try {
            SEHelper.teleportToArca(player);
            player.setHealth(1.0F);
            player.removeAllEffects();
            if (soulEnergy.getSoulEnergy() >= MainConfig.MaxSouls.get()) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            } else {
                player.addEffect(new MobEffectInstance(
                        GoetyEffects.SOUL_HUNGER.get(),
                        MathHelper.minutesToTicks(2),
                        4,
                        false,
                        false
                ));
            }
            playReviveSound(player);
            consumeSouls(player);
            return true;
        } finally {
            reviving = false;
        }
    }

    private static void playReviveSound(Player player) {
        // Goety 方舟复活使用的是凋灵死亡音效（不是不死图腾音效）。
        player.playSound(SoundEvents.WITHER_DEATH, 1.0F, 1.0F);
        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.WITHER_DEATH, 1.0F, 1.0F));
    }

    private static void consumeSouls(Player player) {
        SEHelper.decreaseSESouls(player, MainConfig.MaxSouls.get());
        SEHelper.sendSEUpdatePacket(player);
    }
}
