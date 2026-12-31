package net.v_black_cat.goetydelight.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.event.SkyCakeEvents;
import net.v_black_cat.goetydelight.event.SkyCakePlacementData;
import net.v_black_cat.goetydelight.init.ModAttachments;
import net.v_black_cat.goetydelight.init.ModEffects;
import net.v_black_cat.goetydelight.tick.TickRateManager;
import net.v_black_cat.goetydelight.util.SearchServant;
import net.v_black_cat.goetydelight.visual.ActiveEntityVisualEffect;
import net.v_black_cat.goetydelight.visual.EntityVisualEffectSystem;
import net.v_black_cat.goetydelight.visual.EntityVisualEffects;
import net.v_black_cat.goetydelight.visual.GDVisualEffects;

import java.util.UUID;

@GameTestHolder(GoetyDelight.MODID)
@PrefixGameTestTemplate(false)
public final class RetentionGameTests {
    private static final String EMPTY_ROOM = "gametest/empty";

    @GameTest(template = EMPTY_ROOM)
    public static void wardenListenerLifetime(GameTestHelper test) {
        var expiring = test.spawn(EntityType.COW, 1, 1, 1);
        var cured = test.spawn(EntityType.COW, 2, 1, 1);
        var removed = test.spawn(EntityType.COW, 3, 1, 1);
        expiring.addEffect(new MobEffectInstance(ModEffects.WARDEN, 5));
        cured.addEffect(new MobEffectInstance(ModEffects.WARDEN, 100));
        removed.addEffect(new MobEffectInstance(ModEffects.WARDEN, 100));
        test.runAfterDelay(2, () -> {
            test.assertTrue(expiring.hasData(ModAttachments.WARDEN_VIBRATIONS), "Missing listener");
            test.assertTrue(cured.hasData(ModAttachments.WARDEN_VIBRATIONS), "Missing listener before cure");
            cured.removeEffectsCuredBy(EffectCures.MILK);
            removed.removeEffect(ModEffects.WARDEN);
            test.assertTrue(!cured.hasData(ModAttachments.WARDEN_VIBRATIONS), "Milk retained listener");
            test.assertTrue(!removed.hasData(ModAttachments.WARDEN_VIBRATIONS), "Remove retained listener");
        });
        test.runAfterDelay(8, () -> {
            test.assertTrue(!expiring.hasData(ModAttachments.WARDEN_VIBRATIONS), "Expiry retained listener");
            test.succeed();
        });
    }

    @GameTest(template = EMPTY_ROOM)
    public static void visualTimerLifetime(GameTestHelper test) {
        var mob = test.spawn(EntityType.COW, 1, 1, 1);
        var timers = test.getLevel().getData(ModAttachments.VISUAL_TIMERS);
        int before = timers.size();
        var trail = GDVisualEffects.HELIX_TRAIL_KEY;
        for (int i = 0; i < 100; i++) EntityVisualEffectSystem.addEffect(mob, trail, 36000 + i);
        test.assertTrue(timers.size() == before + 1, "Refresh left duplicate timers");
        EntityVisualEffectSystem.clearEffects(mob);
        test.assertTrue(timers.size() == before, "Clear retained timer");
        EntityVisualEffectSystem.addEffect(mob, trail, 2);
        EntityVisualEffectSystem.addEffect(mob, trail, -1);
        test.assertTrue(timers.size() == before, "Infinite effect has a timer");
        EntityVisualEffectSystem.addEffect(mob, trail, 40);
        EntityVisualEffectSystem.addEffect(mob, GDVisualEffects.SOFT_TRAIL_KEY, 3);
        test.runAfterDelay(6, () -> {
            test.assertTrue(!EntityVisualEffectSystem.hasEffect(mob, GDVisualEffects.SOFT_TRAIL_KEY.location()), "Missed expiry");
            test.assertTrue(EntityVisualEffectSystem.hasEffect(mob, trail.location()), "Removed later effect");
            int pending = timers.size();
            mob.discard();
            test.assertTrue(timers.size() == pending - 1, "Discard retained timer");
            test.succeed();
        });
    }

    @GameTest(template = EMPTY_ROOM)
    public static void servantCacheLifetime(GameTestHelper test) {
        var level = test.getLevel();
        var player = new ServerPlayer(level.getServer(), level,
                new GameProfile(UUID.randomUUID(), "test-owner"), ClientInformation.createDefault());
        var cat = test.spawn(EntityType.CAT, 1, 1, 1);
        cat.setOwnerUUID(player.getUUID());
        cat.setTame(true, true);
        SearchServant.EventHandler.onPlayerLoggedIn(new PlayerEvent.PlayerLoggedInEvent(player));
        SearchServant.onServantJoin(player, cat);
        var details = SearchServant.getEnhancedServantData(player).orElseThrow();
        test.assertTrue(details.getServantCount() == 1, "Missing servant snapshot");
        cat.discard();
        test.assertTrue(details.getServantCount() == 0, "Discard retained snapshot");
        var other = test.spawn(EntityType.CAT, 2, 1, 1);
        other.setOwnerUUID(player.getUUID());
        other.setTame(true, true);
        SearchServant.EventHandler.onPlayerLoggedOut(new PlayerEvent.PlayerLoggedOutEvent(player));
        test.runAfterDelay(8, () -> SearchServant.scanAllPlayersOptimized(level.getServer()));
        test.runAfterDelay(16, () -> {
            test.assertTrue(SearchServant.getServantData(player).isEmpty(), "Scan recreated offline owner");
            test.assertTrue(SearchServant.getEnhancedServantData(player).isEmpty(), "Scan recreated offline snapshots");
            test.succeed();
        });
    }

    @GameTest(template = EMPTY_ROOM)
    public static void restoredBiscatTimers(GameTestHelper test) {
        var level = test.getLevel();
        var creeper = EntityType.CREEPER.create(level);
        creeper.moveTo(test.absolutePos(new BlockPos(1, 1, 1)), 0, 0);
        creeper.setNoAi(true);
        var players = creeper.getData(ModAttachments.FOOD_STATE).getBiscatAffectedPlayers();
        long now = level.getGameTime();
        players.put("already-expired", now);
        players.put("first", now + 4);
        players.put("second", now + 10);
        level.addFreshEntity(creeper);
        test.assertTrue(!players.containsKey("already-expired"), "Loaded expired marks");
        test.runAfterDelay(6, () -> {
            test.assertTrue(players.size() == 1 && players.containsKey("second"), "Wrong player expired");
        });
        test.runAfterDelay(13, () -> {
            test.assertTrue(players.isEmpty(), "Missing second expiry");
            test.succeed();
        });
    }

    @GameTest(template = EMPTY_ROOM)
    public static void visualAttachmentReload(GameTestHelper test) {
        var level = test.getLevel();
        var mob = EntityType.COW.create(level);
        mob.moveTo(test.absolutePos(new BlockPos(1, 1, 1)), 0, 0);
        CompoundTag data = new CompoundTag();
        data.putLong(ActiveEntityVisualEffect.START_GAME_TIME, level.getGameTime());
        data.putLong("StartServerTick", 999999);
        var saved = new EntityVisualEffects();
        saved.add(GDVisualEffects.HELIX_TRAIL_KEY.location(), 5, data);
        saved.add(GDVisualEffects.SOFT_TRAIL_KEY.location(), -1, data);
        var loaded = new EntityVisualEffects();
        loaded.deserializeNBT(saved.serializeNBT());
        mob.setData(ModAttachments.VISUAL_EFFECTS, loaded);
        level.addFreshEntity(mob);
        test.assertTrue(loaded.has(GDVisualEffects.HELIX_TRAIL_KEY.location()), "Lost finite effect on load");
        test.runAfterDelay(8, () -> {
            test.assertTrue(!loaded.has(GDVisualEffects.HELIX_TRAIL_KEY.location()), "Restored effect never expired");
            test.assertTrue(loaded.has(GDVisualEffects.SOFT_TRAIL_KEY.location()), "Lost infinite effect");
            test.succeed();
        });
    }

    @GameTest(template = EMPTY_ROOM)
    public static void trailLifetime(GameTestHelper test) {
        var effect = new ActiveEntityVisualEffect(GDVisualEffects.SOFT_TRAIL_KEY.location(), -1, new CompoundTag());
        for (int i = 0; i < 100; i++) effect.recordTrail(new Vec3(i, 0, 0), 0.018, 22);
        test.assertTrue(effect.recordTrail(Vec3.ZERO, 0.018, 22).size() == 22, "Unbounded trail");
        effect.clearTrail();
        test.assertTrue(effect.recordTrail(Vec3.ZERO, 0.018, 22).size() == 1, "Trail retained old positions");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void tickRateExpiry(GameTestHelper test) {
        var mob = test.spawn(EntityType.COW, 1, 1, 1);
        TickRateManager.setRate(mob, 0.5F, 3);
        test.assertTrue(TickRateManager.getRate(mob) == 0.5F, "Missing temporary rate");
        test.runAfterDelay(6, () -> {
            test.assertTrue(TickRateManager.getRate(mob) == 1.0F, "Rate did not reset");
            test.succeed();
        });
    }

    @GameTest(template = EMPTY_ROOM)
    public static void skyCakeReplacement(GameTestHelper test) {
        var level = test.getLevel();
        BlockPos pos = test.absolutePos(new BlockPos(1, 1, 1)).atY(256);
        var data = SkyCakePlacementData.get(level);
        var owner = UUID.randomUUID();
        level.setBlock(pos, Blocks.CAKE.defaultBlockState(), 2);
        data.put(pos, owner);
        level.setBlock(pos, Blocks.CAKE.defaultBlockState().setValue(CakeBlock.BITES, 1), 2);
        test.assertTrue(owner.equals(data.get(pos)), "Eating one slice removed owner");
        level.removeBlock(pos, false);
        test.assertTrue(data.get(pos) == null, "Cake placement survived replacement");
        data.put(pos, owner);
        SkyCakeEvents.onChunkLoad(new ChunkEvent.Load(level.getChunkAt(pos), false));
        test.assertTrue(data.get(pos) == null, "Stale placement survived chunk load");
        test.succeed();
    }
}
