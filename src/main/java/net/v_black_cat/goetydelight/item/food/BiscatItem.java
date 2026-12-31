package net.v_black_cat.goetydelight.item.food;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModAttachments;
import net.v_black_cat.goetydelight.init.ModItems;
import net.v_black_cat.goetydelight.util.FoodState;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import vectorwing.farmersdelight.common.item.ConsumableItem;

@EventBusSubscriber(modid = GoetyDelight.MODID)
public class BiscatItem extends ConsumableItem {

    private static final int EFFECT_DURATION_TICKS = 20 * 60 * 5;

    public BiscatItem(Properties properties) {
        super(properties);
    }

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            FoodState state = player.getData(ModAttachments.FOOD_STATE);
            state.setBiscatEffectEndTime(level.getGameTime() + EFFECT_DURATION_TICKS);
            markAffectedMobs(player, state.getBiscatEffectEndTime());
        }
    }

    private void markAffectedMobs(Player player, long effectEndTime) {
        List<Creeper> creepers = player.level().getEntitiesOfClass(Creeper.class,
                player.getBoundingBox().inflate(50), entity -> true);
        for (Creeper creeper : creepers) {
            Map<String, Long> affectedPlayers = creeper.getData(ModAttachments.FOOD_STATE)
                    .getBiscatAffectedPlayers();
            affectedPlayers.put(player.getStringUUID(), effectEndTime);
            updateAvoidance(creeper);
        }
        // 幻翼只读取玩家身上的结束时间，无需在每只幻翼上重复记录玩家。
    }

    // 使用 LivingChangeTargetEvent 拦截目标变更
    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        // 仅处理怪物主动选择目标
        if (event.getTargetType() != LivingChangeTargetEvent.LivingTargetType.MOB_TARGET) {
            return;
        }

        if (!(event.getEntity() instanceof Creeper) && !(event.getEntity() instanceof Phantom)) {
            return;
        }

        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        if (!(newTarget instanceof Player player)) {
            return;
        }

        FoodState playerState = player.getExistingDataOrNull(ModAttachments.FOOD_STATE);
        if (playerState == null) return;
        long effectEndTime = playerState.getBiscatEffectEndTime();
        long currentTime = player.level().getGameTime();
        if (effectEndTime > 0 && currentTime < effectEndTime) {
            // 取消目标设定
            event.setNewAboutToBeSetTarget(null);
            event.setCanceled(true);
        }
    }

    private static final class BiscatAvoidGoal extends AvoidEntityGoal<Player> {
        BiscatAvoidGoal(Creeper creeper, Map<String, Long> players) {
            super(creeper, Player.class, 8.0F, 1.5D, 1.5D,
                    entity -> entity != null && entity.isAlive()
                            && players.getOrDefault(entity.getStringUUID(), 0L) > creeper.level().getGameTime());
        }
    }

    private static void updateAvoidance(Entity entity) {
        if (!(entity instanceof Creeper creeper)) return;
        FoodState state = creeper.getExistingDataOrNull(ModAttachments.FOOD_STATE);
        if (state == null) return;
        Map<String, Long> players = state.getBiscatAffectedPlayers();
        long now = creeper.level().getGameTime();
        players.values().removeIf(end -> end <= now);
        var goal = creeper.goalSelector.getAvailableGoals().stream()
                .map(wrapped -> wrapped.getGoal()).filter(BiscatAvoidGoal.class::isInstance).findFirst();
        if (players.isEmpty()) {
            goal.ifPresent(creeper.goalSelector::removeGoal);
            return;
        }
        if (goal.isEmpty()) creeper.goalSelector.addGoal(1, new BiscatAvoidGoal(creeper, players));
        long next = Collections.min(players.values());
        creeper.level().getData(ModAttachments.BISCAT_TIMERS).schedule(creeper.getId(), next);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel)) return;
        Entity entity = event.getEntity();
        if (entity instanceof Phantom) {
            FoodState state = entity.getExistingDataOrNull(ModAttachments.FOOD_STATE);
            if (state != null) state.getBiscatAffectedPlayers().clear();
        } else if (entity instanceof Creeper) {
            updateAvoidance(entity);
        }
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof Creeper && event.getLevel() instanceof ServerLevel level) {
            var timers = level.getExistingDataOrNull(ModAttachments.BISCAT_TIMERS);
            if (timers != null) timers.cancel(event.getEntity().getId());
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var timers = level.getExistingDataOrNull(ModAttachments.BISCAT_TIMERS);
        if (timers != null) timers.tick(level, level.getGameTime(), BiscatItem::updateAvoidance);
    }

    @SubscribeEvent
    public static void onRightClickCat(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Cat cat && cat.isTame()) {
            Player player = event.getEntity();
            ItemStack heldItem = player.getItemInHand(event.getHand());
            if (heldItem.is(Items.ORANGE_TULIP)) {
                if (!player.level().isClientSide) {
                    cat.level().addParticle(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.5, cat.getZ(), 0, 0, 0);
                    if (!player.getAbilities().instabuild) {
                        heldItem.shrink(1);
                    }
                    ItemStack biscatStack = new ItemStack(ModItems.BISCAT.get()); // 确保注册名
                    if (!player.getInventory().add(biscatStack)) {
                        player.drop(biscatStack, false);
                    }
                    event.setCanceled(true);
                }
            }
        }
    }
}