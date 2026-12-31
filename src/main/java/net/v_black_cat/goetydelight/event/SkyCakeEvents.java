package net.v_black_cat.goetydelight.event;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.block.SkyCakeBlock;
import net.v_black_cat.goetydelight.init.ModBlocks;
import net.v_black_cat.goetydelight.init.ModBuffTypes;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.List;
import java.util.UUID;

/**
 * 天空蛋糕的获取与雷电机制：
 * <ul>
 *   <li>在任意维度 y≥255 放置原版蛋糕：记录放置者，10 秒（200 tick）后首次判定；
 *       判定对象是放置蛋糕的玩家（需已取得「进入末地」进度）；
 *       30% 变天空蛋糕（两种模型随机）、30% 不变（再等 3600 tick 判定）、40% 消失；</li>
 *   <li>天空蛋糕在晴天被雷劈（由 {@code LightningBoltMixin} 在闪电 tick 时回调）→ 标记 charged；</li>
 *   <li>上浮用的原版飘浮效果结束时（{@code MobEffectEvent.Expired}）接 1 分钟鞘翅 buff。</li>
 * </ul>
 */
@EventBusSubscriber(modid = GoetyDelight.MODID)
public final class SkyCakeEvents {
    public static final String LIFT_TAG = "SkyCakeLift";
    private static final int FIRST_CHECK_DELAY = 200;
    private static final int RETRY_DELAY = 3600;
    private static final ResourceLocation END_ADVANCEMENT = ResourceLocation.withDefaultNamespace("end/root");

    private SkyCakeEvents() {
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!event.isNewChunk() && event.getLevel() instanceof ServerLevel level) {
            SkyCakePlacementData.pruneLoadedChunk(level, event.getChunk());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || event.getPos().getY() < 255
                || !event.getPlacedBlock().is(Blocks.CAKE)
                || !(event.getEntity() instanceof Player player)) {
            return;
        }
        SkyCakePlacementData.get(level).put(event.getPos(), player.getUUID());
        level.scheduleTick(event.getPos(), Blocks.CAKE, FIRST_CHECK_DELAY);
    }

    /**
     * 由 LightningBoltMixin 在闪电 tick（life == 2）时调用。
     */
    public static void onLightningStrike(LightningBolt bolt) {
        net.minecraft.world.level.Level level = bolt.level();
        if (level.isClientSide()) {
            return;
        }
        // 只有晴天被雷劈才会蓄电
        if (level.isRaining() || level.isThundering()) {
            return;
        }
        BlockPos strikePos = BlockPos.containing(bolt.getX(), bolt.getY() - 1.0E-6D, bolt.getZ());
        for (BlockPos pos : List.of(strikePos, strikePos.above(), strikePos.below())) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof SkyCakeBlock && !state.getValue(SkyCakeBlock.CHARGED)) {
                level.setBlock(pos, state.setValue(SkyCakeBlock.CHARGED, true), 3);
                level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.0F, 1.0F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                            20, 0.4D, 0.3D, 0.4D, 0.05D);
                }
            }
        }
    }

    /**
     * 上浮用的飘浮效果结束时，接 1 分钟鞘翅效果。
     */
    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null || instance.getEffect().value() != MobEffects.LEVITATION.value()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (!player.getPersistentData().getBoolean(LIFT_TAG)) {
            return;
        }
        player.getPersistentData().remove(LIFT_TAG);
        if (player.isAlive()) {
            BuffUtil.applyBuff(player, ModBuffTypes.SKY_CAKE_ELYTRA, 20 * 60, 0);
        }
    }

    /**
     * 原版蛋糕被计划 tick 时调用（由 CakeBlockMixin 注入）。
     */
    public static void onCakeTick(ServerLevel level, BlockPos pos, RandomSource random) {
        SkyCakePlacementData data = SkyCakePlacementData.get(level);
        UUID placer = data.get(pos);
        if (placer == null) {
            return;
        }
        if (!level.getBlockState(pos).is(Blocks.CAKE)) {
            data.remove(pos);
            return;
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(placer);
        if (player == null) {
            // 放置者不在线：不再判定
            data.remove(pos);
            return;
        }
        AdvancementHolder advancement = level.getServer().getAdvancements().get(END_ADVANCEMENT);
        if (advancement == null || !player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            data.remove(pos);
            return;
        }
        float roll = random.nextFloat();
        if (roll < 0.30F) {
            Block variant = random.nextBoolean() ? ModBlocks.SKY_CAKE.get() : ModBlocks.SKY_CAKE_B.get();
            level.setBlock(pos, variant.defaultBlockState().setValue(SkyCakeBlock.SERVINGS, 4), 3);
            level.sendParticles(ParticleTypes.FIREWORK,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    24, 0.4D, 0.4D, 0.4D, 0.05D);
            level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 1.0F, 1.0F);
            data.remove(pos);
        } else if (roll < 0.60F) {
            // 不变：180 秒后再判定
            level.scheduleTick(pos, Blocks.CAKE, RETRY_DELAY);
        } else {
            level.removeBlock(pos, false);
            data.remove(pos);
            level.sendParticles(ParticleTypes.CLOUD,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    16, 0.35D, 0.35D, 0.35D, 0.02D);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}
