package net.v_black_cat.goetydelight.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.util.DamageTagRepair;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 修复旧版神灵金属冰棒祝福造成的全局 DamageType 标签污染。
 *
 * <pre>
 * /goetydelight repairDamageTags
 * </pre>
 *
 * <p>服务器启动时会自动尝试修复一次；命令用于在当前运行中的服务器上手动修复。</p>
 */
@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DamageTagRepairCommand {

    private DamageTagRepairCommand() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("goetydelight")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("repairDamageTags")
                                .executes(ctx -> repair(ctx.getSource())))
        );
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        Registry<DamageType> registry = event.getServer().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        List<ResourceLocation> repaired = DamageTagRepair.repair(registry);
        if (!repaired.isEmpty()) {
            GoetyDelight.LOGGER.warn("[DamageTagRepair] repaired {} globally polluted damage types: {}",
                    repaired.size(), repaired);
        }
    }

    private static int repair(CommandSourceStack source) {
        Registry<DamageType> registry = source.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        List<ResourceLocation> repaired = DamageTagRepair.repair(registry);

        if (repaired.isEmpty()) {
            source.sendSuccess(() -> Component.literal("[GoetyDelight] 没有发现被全局污染的伤害类型"), false);
        } else {
            String names = repaired.stream()
                    .map(ResourceLocation::toString)
                    .collect(Collectors.joining(", "));
            source.sendSuccess(() -> Component.literal(
                    "[GoetyDelight] 已修复 " + repaired.size() + " 个伤害类型: " + names
            ), true);
        }
        return repaired.size();
    }
}
