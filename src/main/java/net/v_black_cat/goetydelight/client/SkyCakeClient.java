package net.v_black_cat.goetydelight.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.network.NetworkHandler;
import net.v_black_cat.goetydelight.network.SkyCakeBoostPacket;
import net.v_black_cat.goetydelight.util.BuffUtil;

/**
 * 天空蛋糕鞘翅阶段：滑翔时按下空格 -> 发一次烟花推进请求。
 */
@Mod.EventBusSubscriber(modid = GoetyDelight.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SkyCakeClient {
    private static boolean jumpWasDown;

    private SkyCakeClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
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
                && BuffUtil.hasBuff(player, ModBuffTypes.SKY_CAKE_ELYTRA.getId())) {
            NetworkHandler.INSTANCE.sendToServer(new SkyCakeBoostPacket());
        }
    }
}
