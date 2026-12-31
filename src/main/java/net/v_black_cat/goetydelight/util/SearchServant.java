package net.v_black_cat.goetydelight.util;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.v_black_cat.goetydelight.GoetyDelight;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SearchServant {
    private static final Map<UUID, ServantData> PLAYER_SERVANT_CACHE = new ConcurrentHashMap<>();
    /** 兜底全量校验间隔（6 分钟）：事件路径覆盖不到的情况由它收尾。 */
    private static final int SCAN_INTERVAL_TICKS = 7200;
    /** dirty 触发的重扫最快也要间隔这么久，避免把事件驱动的重扫变成常态开销。 */
    private static final int MIN_RESCAN_INTERVAL_TICKS = 600;
    private static int globalTickCounter = 0;
    private static int lastScanTick = 0;
    private static volatile boolean scanDirty = false;

    private static volatile boolean isScanning = false;
    private static Iterator<ServerLevel> levelIterator = null;
    private static Iterator<LivingEntity> entityIterator = null;
    private static ServerLevel currentLevel = null;
    private static Map<UUID, Set<UUID>> scanningPlayerServants = new HashMap<>();


    public static class ServantData {
        public final UUID playerUUID;
        public final Set<UUID> servantUUIDs;
        public int maxServants;
        public int lastScanTick;

        public ServantData(UUID playerUUID) {
            this.playerUUID = playerUUID;
            this.servantUUIDs = new HashSet<>();
            this.maxServants = 512;
            this.lastScanTick = 0;
        }

        public void addServant(UUID servantUUID) {
            if (servantUUIDs.size() < maxServants) servantUUIDs.add(servantUUID);
        }

        public void removeServant(UUID servantUUID) {
            servantUUIDs.remove(servantUUID);
        }

        public boolean hasServant(UUID servantUUID) {
            return servantUUIDs.contains(servantUUID);
        }

        public int getServantCount() {
            return servantUUIDs.size();
        }

        public void clear() {
            servantUUIDs.clear();
        }
    }

    public static class ServantDetailData {
        public final UUID servantUUID;
        public String entityType;
        public EquipmentData equipment;
        public AttributeData attributes;
        public long lastUpdateTime;

        public ServantDetailData(UUID servantUUID) {
            this.servantUUID = servantUUID;
            this.equipment = new EquipmentData();
            this.attributes = new AttributeData();
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public void updateFromEntity(LivingEntity entity) {
            this.entityType = entity.getType().getDescriptionId();
            this.equipment.updateFromEntity(entity);
            this.attributes.updateFromEntity(entity);
            this.lastUpdateTime = System.currentTimeMillis();
        }

        public static class EquipmentData {
            public ItemStack helmet = ItemStack.EMPTY;
            public ItemStack chestplate = ItemStack.EMPTY;
            public ItemStack leggings = ItemStack.EMPTY;
            public ItemStack boots = ItemStack.EMPTY;
            public ItemStack mainHand = ItemStack.EMPTY;
            public ItemStack offHand = ItemStack.EMPTY;

            public void updateFromEntity(LivingEntity entity) {
                ItemStack newHelmet = entity.getItemBySlot(EquipmentSlot.HEAD);
                if (!ItemStack.matches(this.helmet, newHelmet)) {
                    this.helmet = newHelmet.copy();
                }

                ItemStack newChestplate = entity.getItemBySlot(EquipmentSlot.CHEST);
                if (!ItemStack.matches(this.chestplate, newChestplate)) {
                    this.chestplate = newChestplate.copy();
                }

                ItemStack newLeggings = entity.getItemBySlot(EquipmentSlot.LEGS);
                if (!ItemStack.matches(this.leggings, newLeggings)) {
                    this.leggings = newLeggings.copy();
                }

                ItemStack newBoots = entity.getItemBySlot(EquipmentSlot.FEET);
                if (!ItemStack.matches(this.boots, newBoots)) {
                    this.boots = newBoots.copy();
                }

                ItemStack newMainHand = entity.getMainHandItem();
                if (!ItemStack.matches(this.mainHand, newMainHand)) {
                    this.mainHand = newMainHand.copy();
                }

                ItemStack newOffHand = entity.getOffhandItem();
                if (!ItemStack.matches(this.offHand, newOffHand)) {
                    this.offHand = newOffHand.copy();
                }
            }

            public Map<String, Object> toMap() {
                Map<String, Object> map = new HashMap<>();
                map.put("helmet", serializeItemStack(helmet));
                map.put("chestplate", serializeItemStack(chestplate));
                map.put("leggings", serializeItemStack(leggings));
                map.put("boots", serializeItemStack(boots));
                map.put("mainHand", serializeItemStack(mainHand));
                map.put("offHand", serializeItemStack(offHand));
                return map;
            }

            private Map<String, Object> serializeItemStack(ItemStack stack) {
                if (stack.isEmpty()) {
                    return Map.of();
                }
                Map<String, Object> itemData = new HashMap<>();
                itemData.put("item", stack.getItem().toString());
                itemData.put("count", stack.getCount());
                itemData.put("damage", stack.getDamageValue());
                itemData.put("maxDamage", stack.getMaxDamage());
                return itemData;
            }
        }

        public static class AttributeData {
            public double maxHealth;
            public double currentHealth;
            public double attackDamage;
            public double armor;
            public double movementSpeed;
            public double knockbackResistance;

            public void updateFromEntity(LivingEntity entity) {
                this.currentHealth = entity.getHealth();

                // 直接获取属性值
                AttributeInstance maxHealthAttr = entity.getAttribute(Attributes.MAX_HEALTH);
                this.maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : 0.0;

                AttributeInstance attackDamageAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
                this.attackDamage = attackDamageAttr != null ? attackDamageAttr.getBaseValue() : 0.0;

                AttributeInstance armorAttr = entity.getAttribute(Attributes.ARMOR);
                this.armor = armorAttr != null ? armorAttr.getBaseValue() : 0.0;

                AttributeInstance movementSpeedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
                this.movementSpeed = movementSpeedAttr != null ? movementSpeedAttr.getBaseValue() : 0.0;

                AttributeInstance knockbackResistanceAttr = entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
                this.knockbackResistance = knockbackResistanceAttr != null ? knockbackResistanceAttr.getBaseValue() : 0.0;
            }

            public Map<String, Double> toMap() {
                Map<String, Double> map = new HashMap<>();
                map.put("maxHealth", maxHealth);
                map.put("currentHealth", currentHealth);
                map.put("attackDamage", attackDamage);
                map.put("armor", armor);
                map.put("movementSpeed", movementSpeed);
                map.put("knockbackResistance", knockbackResistance);
                return map;
            }
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("servantUUID", servantUUID.toString());
            map.put("entityType", entityType);
            map.put("equipment", equipment.toMap());
            map.put("attributes", attributes.toMap());
            map.put("lastUpdateTime", lastUpdateTime);
            return map;
        }
    }

    public static class EnhancedServantData {
        public final UUID playerUUID;
        public final Map<UUID, ServantDetailData> servantDetails;
        public int maxServants;
        public int lastScanTick;

        public EnhancedServantData(UUID playerUUID) {
            this.playerUUID = playerUUID;
            this.servantDetails = new ConcurrentHashMap<>();
            this.maxServants = 100;
            this.lastScanTick = 0;
        }

        public void addOrUpdateServant(LivingEntity entity) {
            if (servantDetails.size() >= maxServants && !servantDetails.containsKey(entity.getUUID())) return;
            ServantDetailData detail = servantDetails.computeIfAbsent(
                    entity.getUUID(),
                    uuid -> new ServantDetailData(uuid)
            );
            detail.updateFromEntity(entity);
        }

        public void removeServant(UUID servantUUID) {
            servantDetails.remove(servantUUID);
        }

        public Optional<ServantDetailData> getServantDetail(UUID servantUUID) {
            return Optional.ofNullable(servantDetails.get(servantUUID));
        }

        public Collection<ServantDetailData> getAllServantDetails() {
            return Collections.unmodifiableCollection(servantDetails.values());
        }

        public int getServantCount() {
            return servantDetails.size();
        }

        public void clear() {
            servantDetails.clear();
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("playerUUID", playerUUID.toString());
            map.put("maxServants", maxServants);
            map.put("lastScanTick", lastScanTick);

            List<Map<String, Object>> servantsList = new ArrayList<>();
            for (ServantDetailData detail : servantDetails.values()) {
                servantsList.add(detail.toMap());
            }
            map.put("servants", servantsList);

            return map;
        }
    }

    private static final Map<UUID, EnhancedServantData> ENHANCED_PLAYER_CACHE = new ConcurrentHashMap<>();

    public static Optional<EnhancedServantData> getEnhancedServantData(Player player) {
        return Optional.ofNullable(ENHANCED_PLAYER_CACHE.get(player.getUUID()));
    }

    public static Optional<ServantData> getServantData(Player player) {
        return Optional.ofNullable(PLAYER_SERVANT_CACHE.get(player.getUUID()));
    }

    public static void scanServantsForPlayer(MinecraftServer server, ServerPlayer player) {
        if (server.getPlayerList().getPlayer(player.getUUID()) != player) return;
        ServantData data = PLAYER_SERVANT_CACHE.computeIfAbsent(player.getUUID(), ServantData::new);
        EnhancedServantData enhancedData = ENHANCED_PLAYER_CACHE.computeIfAbsent(player.getUUID(), EnhancedServantData::new);

        Set<UUID> currentServants = new HashSet<>();

        for (ServerLevel level : server.getAllLevels()) {
            List<LivingEntity> entities = level.getEntitiesOfClass(
                    LivingEntity.class,
                    net.minecraft.world.phys.AABB.ofSize(player.position(), 100, 100, 100),
                    entity -> true
            );

            for (LivingEntity livingEntity : entities) {
                if (player.getUUID().equals(ownerId(livingEntity))) {
                    currentServants.add(livingEntity.getUUID());
                    data.addServant(livingEntity.getUUID());
                    enhancedData.addOrUpdateServant(livingEntity);
                }
            }
        }
        reconcile(data, enhancedData, currentServants);
    }

    private static UUID ownerId(LivingEntity servant) {
        if (servant instanceof OwnableEntity ownable) return ownable.getOwnerUUID();
        if (servant instanceof IOwned owned && owned.getTrueOwner() instanceof Player player) {
            return player.getUUID();
        }
        return null;
    }

    private static void reconcile(ServantData data, EnhancedServantData details, Set<UUID> current) {
        data.servantUUIDs.retainAll(current);
        details.servantDetails.keySet().retainAll(current);
        data.lastScanTick = globalTickCounter;
        details.lastScanTick = globalTickCounter;
    }

    public static void scanAllPlayersOptimized(MinecraftServer server) {
        if (isScanning) {
            scanDirty = true;
            return;
        }

        isScanning = true;
        List<ServerLevel> levels = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            levels.add(level);
        }
        levelIterator = levels.iterator();
        scanningPlayerServants = new HashMap<>();

        processNextFrame();
    }

    private static void processNextFrame() {
        if (currentLevel == null && (levelIterator == null || !levelIterator.hasNext())) {
            finishScanning();
            return;
        }

        if (currentLevel == null) {
            currentLevel = levelIterator.next();
            List<LivingEntity> entities = new ArrayList<>();

            currentLevel.getEntities().getAll().forEach(entity -> {
                if (entity instanceof LivingEntity livingEntity) {
                    entities.add(livingEntity);
                }
            });

            entityIterator = entities.iterator();
        }

        int processedCount = 0;
        int maxPerFrame = 500;

        while (entityIterator != null && entityIterator.hasNext() && processedCount < maxPerFrame) {
            LivingEntity livingEntity = entityIterator.next();
            processedCount++;

            if (livingEntity.isRemoved() || !livingEntity.isAlive()) continue;
            UUID owner = ownerId(livingEntity);
            if (owner != null) trackServant(owner, livingEntity);
        }

        if (entityIterator == null || !entityIterator.hasNext()) {
            currentLevel = null;
            entityIterator = null;
        }
    }

    private static void finishScanning() {
        // 主人最后一个仆从消失时，本轮没有对应条目，也必须清空旧快照。
        PLAYER_SERVANT_CACHE.forEach((owner, data) -> {
            EnhancedServantData details = ENHANCED_PLAYER_CACHE.get(owner);
            if (details != null) reconcile(data, details, scanningPlayerServants.getOrDefault(owner, Set.of()));
        });
        resetScan();
        lastScanTick = globalTickCounter;
    }

    private static void resetScan() {
        isScanning = false;
        levelIterator = null;
        currentLevel = null;
        entityIterator = null;
        scanningPlayerServants.clear();
    }


    public static void scanAllPlayers(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                scanServantsForPlayer(server, player);
            }
        }
    }

    public static void onServantJoin(Player player, LivingEntity servant) {
        trackServant(player.getUUID(), servant);
    }

    private static void trackServant(UUID owner, LivingEntity servant) {
        // 仅登录事件建立条目，扫描期间退出的玩家不会被重新加入。
        ServantData data = PLAYER_SERVANT_CACHE.get(owner);
        EnhancedServantData details = ENHANCED_PLAYER_CACHE.get(owner);
        if (data == null || details == null) return;
        if (isScanning) {
            scanningPlayerServants.computeIfAbsent(owner, k -> new HashSet<>()).add(servant.getUUID());
        }
        data.addServant(servant.getUUID());
        details.addOrUpdateServant(servant);
    }

    public static void onServantDeath(Player player, UUID servantUUID) {
        forgetServant(player.getUUID(), servantUUID);
    }

    private static void forgetServant(UUID owner, UUID servantUUID) {
        ServantData data = PLAYER_SERVANT_CACHE.get(owner);
        if (data != null) data.removeServant(servantUUID);
        EnhancedServantData details = ENHANCED_PLAYER_CACHE.get(owner);
        if (details != null) details.removeServant(servantUUID);
        Set<UUID> scanned = scanningPlayerServants.get(owner);
        if (scanned != null) scanned.remove(servantUUID);
    }

    public static void updateServantData(LivingEntity servant) {
        if (servant instanceof IOwned owned) {
            if (owned.getTrueOwner() instanceof Player ownerPlayer) {
                EnhancedServantData data = ENHANCED_PLAYER_CACHE.get(ownerPlayer.getUUID());
                if (data != null) {
                    data.addOrUpdateServant(servant);
                }
            }
        }
    }

    @EventBusSubscriber(modid = GoetyDelight.MODID)
    public static class EventHandler {

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Pre event) {
            globalTickCounter++;

            if (isScanning) {
                processNextFrame();
                return;
            }

            if (PLAYER_SERVANT_CACHE.isEmpty()) return;

            int sinceLast = globalTickCounter - lastScanTick;
            boolean dirtyDue = scanDirty && sinceLast >= MIN_RESCAN_INTERVAL_TICKS;
            boolean fallbackDue = sinceLast >= SCAN_INTERVAL_TICKS;
            if (!dirtyDue && !fallbackDue) {
                return;
            }

            scanDirty = false;
            scanAllPlayersOptimized(event.getServer());
        }

        @SubscribeEvent
        public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
                PLAYER_SERVANT_CACHE.computeIfAbsent(player.getUUID(), ServantData::new);
                ENHANCED_PLAYER_CACHE.computeIfAbsent(player.getUUID(), EnhancedServantData::new);
                scanAllPlayersOptimized(player.getServer());
            }
        }

        @SubscribeEvent
        public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity().level().isClientSide()) return;
            scanningPlayerServants.remove(event.getEntity().getUUID());
            PLAYER_SERVANT_CACHE.remove(event.getEntity().getUUID());
            ENHANCED_PLAYER_CACHE.remove(event.getEntity().getUUID());
        }

        @SubscribeEvent
        public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity livingEntity)) {
                return;
            }

            UUID owner = ownerId(livingEntity);
            if (owner != null) trackServant(owner, livingEntity);
        }

        @SubscribeEvent
        public static void onEntityLeave(EntityLeaveLevelEvent event) {
            if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity living)) return;
            UUID owner = ownerId(living);
            if (owner != null) forgetServant(owner, living.getUUID());
        }

        @SubscribeEvent
        public static void onServerStopped(ServerStoppedEvent event) {
            resetScan();
            PLAYER_SERVANT_CACHE.clear();
            ENHANCED_PLAYER_CACHE.clear();
            globalTickCounter = lastScanTick = 0;
            scanDirty = false;
        }
    }
}
