package net.v_black_cat.goetydelight.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.network.payload.SkyCakeBoostPacket;
import net.v_black_cat.goetydelight.util.BuffUtil;

/**
 * 天空蛋糕鞘翅阶段：滑翔时按下空格 -> 发一次烟花推进请求。
 */
@EventBusSubscriber(modid = GoetyDelight.MODID, value = Dist.CLIENT)
public final class SkyCakeClient {
    private static boolean jumpWasDown;

    private SkyCakeClient() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            jumpWasDown = false;
            return;
        }
        boolean down = minecraft.screen == null && minecraft.options.keyJump.isDown();
        boolean pressed = down && !jumpWasDown;
        jumpWasDown = down;
        if (pressed && player.isFallFlying()
                && BuffUtil.hasBuff(player, ModBuffTypes.SKY_CAKE_ELYTRA)) {
            PacketDistributor.sendToServer(new SkyCakeBoostPacket());
        }
    }
}
