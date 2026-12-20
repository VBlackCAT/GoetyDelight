package net.v_black_cat.goetydelight.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.network.payload.DashPayload;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 大卫·马丁内斯的客户端表现：
 * <ul>
 *   <li>远地点期间双击空格 -> 发冲刺包；</li>
 *   <li>赛博精神病期间：画面粉紫色故障色块 + 附近生物临时描边（"看谁都是敌对生物"）。</li>
 * </ul>
 * 描边扫描每 {@value #GLOW_SCAN_INTERVAL} tick 一次、单次最多 {@value #MAX_GLOW_TARGETS} 个目标，
 * 并且只记录由本效果点亮的实体，结束时只恢复这些实体。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID, value = Dist.CLIENT)
public final class DavidMartinesClient {
    private static final int DOUBLE_TAP_TICKS = 7;
    private static final double HOSTILE_RADIUS = 32.0D;
    private static final int GLOW_SCAN_INTERVAL = 10;
    private static final int MAX_GLOW_TARGETS = 64;
    private static final Random RANDOM = new Random();
    private static final Map<UUID, LivingEntity> MARKED = new HashMap<>();

    private static LocalPlayer lastPlayer;
    private static boolean jumpWasDown;
    private static int lastJumpPress = -1000;

    private DavidMartinesClient() {
    }

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            if (lastPlayer != null) {
                TickRateManager.clear(lastPlayer);
                lastPlayer = null;
                clearGlow();
            }
            jumpWasDown = false;
            lastJumpPress = -1000;
            return;
        }
        if (lastPlayer != null && lastPlayer != player) {
            TickRateManager.clear(lastPlayer);
            clearGlow();
        }
        lastPlayer = player;

        // 远地点：把本地玩家的 tick 速率设成 1.5，由 ClientLevelTickRateMixin 真的多跑 tick
        if (BuffUtil.hasBuff(player, ModBuffTypes.APOGEE.getId())) {
            TickRateManager.setRate(player, 1.5F, 4);
        } else if (Math.abs(TickRateManager.getRate(player) - 1.0F) > 1.0E-3F) {
            TickRateManager.clear(player);
        }
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            jumpWasDown = false;
            lastJumpPress = -1000;
            return;
        }

        // 双击空格冲刺
        boolean down = minecraft.screen == null && minecraft.options.keyJump.isDown();
        if (down && !jumpWasDown) {
            if (player.tickCount - lastJumpPress <= DOUBLE_TAP_TICKS
                    && BuffUtil.hasBuff(player, ModBuffTypes.APOGEE.getId())) {
                PacketDistributor.sendToServer(new DashPayload());
                lastJumpPress = -1000;
            } else {
                lastJumpPress = player.tickCount;
            }
        }
        jumpWasDown = down;

        // 赛博精神病：附近生物描边（降频 + 限流，buff 结束后一次性恢复）
        if (BuffUtil.hasBuff(player, ModBuffTypes.CYBERPSYCHOSIS.getId())) {
            if (player.tickCount % GLOW_SCAN_INTERVAL == 0) {
                updateGlow(player);
            }
        } else if (!MARKED.isEmpty()) {
            clearGlow();
        }
    }

    private static void updateGlow(LocalPlayer player) {
        Map<UUID, LivingEntity> next = new HashMap<>();
        for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(HOSTILE_RADIUS))) {
            if (!(entity instanceof LivingEntity living) || living == player || living.isRemoved()) {
                continue;
            }
            UUID id = living.getUUID();
            if (MARKED.containsKey(id)) {
                next.put(id, living);
                continue;
            }
            if (next.size() >= MAX_GLOW_TARGETS) {
                break;
            }
            // 已经是发光状态的实体（例如药水效果）不抢管，避免结束时误清除别人的发光。
            if (!living.hasGlowingTag()) {
                living.setGlowingTag(true);
                next.put(id, living);
            }
        }
        for (Map.Entry<UUID, LivingEntity> entry : MARKED.entrySet()) {
            if (!next.containsKey(entry.getKey())) {
                LivingEntity living = entry.getValue();
                if (living != null && !living.isRemoved()) {
                    living.setGlowingTag(false);
                }
            }
        }
        MARKED.clear();
        MARKED.putAll(next);
    }

    private static void clearGlow() {
        for (LivingEntity living : MARKED.values()) {
            if (living != null && !living.isRemoved()) {
                living.setGlowingTag(false);
            }
        }
        MARKED.clear();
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
