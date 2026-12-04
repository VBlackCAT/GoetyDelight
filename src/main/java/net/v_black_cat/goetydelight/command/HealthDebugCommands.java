package net.v_black_cat.goetydelight.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.api.event.HealthModifyEvents;

import javax.annotation.Nullable;
import java.util.Collection;

/**
 * 血量事件调试命令。
 *
 * <pre>
 * /goetydelight health before &lt;targets&gt; &lt;health&gt; [damageType] [attacker]
 * /goetydelight health synced &lt;targets&gt; &lt;health&gt; [damageType] [attacker]
 * </pre>
 *
 * <p>两条命令都刻意不调用 {@code hurt}，因此不会触发 LivingAttackEvent /
 * LivingHurtEvent / LivingDamageEvent；它们直接在 {@code setHealth} 之前触发对应的
 * PreSetHealthEvent / SynchedHealthEvent 阶段，然后写入血量。如果写入后血量归零，会调用
 * {@code die(damageSource)}，让 LivingDeathEvent 拿到这里指定的伤害类型和击杀源实体。</p>
 *
 * <p>未显式指定 {@code attacker} 时，DamageSource 不带实体
 * （{@code getEntity() == null}），不会把命令执行者当成击杀源；只有写了
 * {@code attacker} 才会作为击杀源，并同步 lastHurtByMob / lastHurtByPlayer。</p>
 *
 * <p>{@code before} 只手动触发 PreSetHealthEvent，随后 {@code setHealth} 会自然地
 * 触发 SynchedHealthEvent；{@code synced} 手动触发 SynchedHealthEvent，并在写回时抑制再次触发。</p>
 */
@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HealthDebugCommands {

    private HealthDebugCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("goetydelight")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("health")
                                .then(Commands.literal("before")
                                        .then(Commands.argument("targets", EntityArgument.entities())
                                                .then(Commands.argument("value", FloatArgumentType.floatArg(0.0F))
                                                        .executes(ctx -> run(ctx, true, null, null))
                                                        .then(Commands.argument("damageType",
                                                                        ResourceArgument.resource(event.getBuildContext(), Registries.DAMAGE_TYPE))
                                                                .executes(ctx -> run(ctx, true,
                                                                        ResourceArgument.getResource(ctx, "damageType", Registries.DAMAGE_TYPE),
                                                                        null))
                                                                .then(Commands.argument("attacker", EntityArgument.entity())
                                                                        .executes(ctx -> run(ctx, true,
                                                                                ResourceArgument.getResource(ctx, "damageType", Registries.DAMAGE_TYPE),
                                                                                EntityArgument.getEntity(ctx, "attacker")))
                                                                )
                                                        )
                                                )
                                        )
                                )
                                .then(Commands.literal("synced")
                                        .then(Commands.argument("targets", EntityArgument.entities())
                                                .then(Commands.argument("value", FloatArgumentType.floatArg(0.0F))
                                                        .executes(ctx -> run(ctx, false, null, null))
                                                        .then(Commands.argument("damageType",
                                                                        ResourceArgument.resource(event.getBuildContext(), Registries.DAMAGE_TYPE))
                                                                .executes(ctx -> run(ctx, false,
                                                                        ResourceArgument.getResource(ctx, "damageType", Registries.DAMAGE_TYPE),
                                                                        null))
                                                                .then(Commands.argument("attacker", EntityArgument.entity())
                                                                        .executes(ctx -> run(ctx, false,
                                                                                ResourceArgument.getResource(ctx, "damageType", Registries.DAMAGE_TYPE),
                                                                                EntityArgument.getEntity(ctx, "attacker")))
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
        );
    }

    private static int run(CommandContext<CommandSourceStack> ctx,
                           boolean beforeSetHealth,
                           @Nullable Holder<DamageType> damageType,
                           @Nullable Entity attacker) throws CommandSyntaxException {
        Collection<? extends Entity> targets = EntityArgument.getEntities(ctx, "targets");
        float input = FloatArgumentType.getFloat(ctx, "value");
        int affected = 0;

        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }

            DamageSource source = createDamageSource(ctx, damageType, attacker);
            float result;

            if (beforeSetHealth) {
                result = HealthModifyEvents.firePreSetHealth(living, source, input);
                living.setHealth(result);
            } else {
                result = HealthModifyEvents.fireSynchedHealth(living, input);
                float applied = result;
                HealthModifyEvents.runWithSynchedHealthSuppressed(() -> living.setHealth(applied));
            }

            // 不经过 hurt，因此这里手动补上死亡事件；source/type/击杀源会传给 LivingDeathEvent。
            if (living.getHealth() <= 0.0F && !living.isRemoved()) {
                Entity killCredit = source.getEntity();
                applyKillCredit(living, killCredit);
                living.die(source);
            }

            Entity sourceEntity = source.getEntity();
            String sourceName = sourceEntity != null ? sourceEntity.getName().getString() : "none";
            String stage = beforeSetHealth ? "PreSetHealthEvent" : "SynchedHealthEvent";
            String message = "[GoetyDelight] " + stage
                    + " entity=" + living.getName().getString()
                    + " input=" + input
                    + " eventResult=" + result
                    + " health=" + living.getHealth()
                    + " attacker=" + sourceName;
            ctx.getSource().sendSuccess(() -> Component.literal(message), false);
            affected++;
        }

        if (affected == 0) {
            ctx.getSource().sendFailure(Component.literal("[GoetyDelight] 没有找到可用的 LivingEntity 目标"));
        }
        return affected;
    }

    private static DamageSource createDamageSource(CommandContext<CommandSourceStack> ctx,
                                                   @Nullable Holder<DamageType> damageType,
                                                   @Nullable Entity attacker) {
        Holder<DamageType> type = damageType != null
                ? damageType
                : ctx.getSource().registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.GENERIC);

        // 未显式指定 attacker 时，DamageSource 不带实体（getEntity() == null）。
        return attacker != null ? new DamageSource(type, attacker) : new DamageSource(type);
    }

    /**
     * die() 的击杀判定（getKillCredit）看的是 lastHurtByMob / lastHurtByPlayer，
     * 这里同步一份，保证击杀了也能正确记到指定实体头上。
     */
    private static void applyKillCredit(LivingEntity target, @Nullable Entity attacker) {
        if (attacker == null) {
            // 未指定 attacker：连旧的击杀记录也清掉，保证 getKillCredit() 为空。
            target.setLastHurtByMob(null);
            target.setLastHurtByPlayer(null);
            return;
        }
        if (attacker == target) {
            return;
        }
        if (attacker instanceof LivingEntity livingAttacker) {
            target.setLastHurtByMob(livingAttacker);
            if (livingAttacker instanceof Player player) {
                target.setLastHurtByPlayer(player);
            }
        }
    }
}
