package net.v_black_cat.goetydelight.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.network.DashPacket;
import net.v_black_cat.goetydelight.network.NetworkHandler;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * 大卫·马丁内斯的客户端表现：
 * <ul>
 *   <li>远地点期间双击空格 -> 发冲刺包；</li>
 *   <li>赛博精神病期间：画面粉紫色故障色块 + 附近生物临时描边（"看谁都是敌对生物"）。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DavidMartinesClient {
    private static final int DOUBLE_TAP_TICKS = 7;
    private static final double HOSTILE_RADIUS = 32.0D;
    private static final Random RANDOM = new Random();
    private static final Set<UUID> MARKED = new HashSet<>();

    private static boolean jumpWasDown;
    private static int lastJumpPress = -1000;

    private DavidMartinesClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            jumpWasDown = false;
            lastJumpPress = -1000;
            return;
        }

        // 远地点：把本地玩家的 tick 速率设成 1.5，由 ClientLevelTickRateMixin 真的多跑 tick
        if (event.phase == TickEvent.Phase.START) {
            if (BuffUtil.hasBuff(player, ModBuffTypes.APOGEE.getId())) {
                TickRateManager.setRate(player, 1.5F, 4);
            } else if (Math.abs(TickRateManager.getRate(player) - 1.0F) > 1.0E-3F) {
                TickRateManager.clear(player);
            }
            return;
        }
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        // 双击空格冲刺
        boolean down = minecraft.screen == null && minecraft.options.keyJump.isDown();
        if (down && !jumpWasDown) {
            if (player.tickCount - lastJumpPress <= DOUBLE_TAP_TICKS
                    && BuffUtil.hasBuff(player, ModBuffTypes.APOGEE.getId())) {
                NetworkHandler.INSTANCE.sendToServer(new DashPacket());
                lastJumpPress = -1000;
            } else {
                lastJumpPress = player.tickCount;
            }
        }
        jumpWasDown = down;

        // 赛博精神病：附近生物描边
        if (BuffUtil.hasBuff(player, ModBuffTypes.CYBERPSYCHOSIS.getId())) {
            for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(HOSTILE_RADIUS))) {
                if (entity instanceof LivingEntity living && living != player) {
                    living.setGlowingTag(true);
                    MARKED.add(living.getUUID());
                }
            }
        } else if (!MARKED.isEmpty()) {
            for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(HOSTILE_RADIUS))) {
                if (MARKED.remove(entity.getUUID())) {
                    entity.setGlowingTag(false);
                }
            }
            MARKED.clear();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !BuffUtil.hasBuff(player, ModBuffTypes.CYBERPSYCHOSIS.getId())) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();

        // 粉紫色故障色块
        int bands = 3 + RANDOM.nextInt(4);
        for (int i = 0; i < bands; i++) {
            int y = RANDOM.nextInt(Math.max(1, height));
            int h = 1 + RANDOM.nextInt(Math.max(1, height / 24));
            int color = (0x60 + RANDOM.nextInt(0x60)) << 24
                    | (0xFF - RANDOM.nextInt(0x60)) << 16
                    | (0x30 + RANDOM.nextInt(0x50)) << 8
                    | (0xC0 + RANDOM.nextInt(0x3F));
            graphics.fill(0, y, width, y + h, color);
        }
        // 偶尔整屏偏紫
        if (RANDOM.nextInt(14) == 0) {
            graphics.fill(0, 0, width, height, 0x22C060FF);
        }
    }
}
