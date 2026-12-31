package net.v_black_cat.goetydelight;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.v_black_cat.goetydelight.advancements.ModAdvancementsTrigger;
import net.v_black_cat.goetydelight.events.*;
import net.v_black_cat.goetydelight.init.*;
import net.v_black_cat.goetydelight.spell.LoveCloudTracker;
import net.v_black_cat.goetydelight.visual.GDVisualEffects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(GoetyDelight.MODID)
public class GoetyDelight {
    public static final String MODID = "goetydelight";
    public static final Logger LOGGER = LoggerFactory.getLogger(GoetyDelight.class);

    public GoetyDelight(IEventBus modEventBus, ModContainer modContainer) {
        // 注册所有内容
        registerAllDeferred(modEventBus);

        // 挂载所有联动（必须在注册事件前，且各自带模组存在性判断）
        net.v_black_cat.goetydelight.compat.CompatRegistry.register(modEventBus);

        // 注册所有事件监听器
        registerEvents(modEventBus);

        // 注册配置（拆分四类：客户端 / 通用 / 服务端 / 启动时）
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, net.v_black_cat.goetydelight.init.ModClientConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, net.v_black_cat.goetydelight.init.ModCommonConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, net.v_black_cat.goetydelight.init.ModServerConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.STARTUP, net.v_black_cat.goetydelight.init.ModStartupConfig.SPEC);
    }

    private static void registerAllDeferred(IEventBus modEventBus) {
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModAttributes.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEffects.register(modEventBus);
//        ModEnchantments.register(modEventBus);
        ModEntities.register(modEventBus);
        ModGameEvents.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModParticles.register(modEventBus);
        ModPotions.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        ModRecipeTypes.register(modEventBus);
        ModSounds.register(modEventBus);
        ModFluids.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModArmorMaterials.register(modEventBus);
        ModTrimMaterials.register(modEventBus);
        ModTrimPatterns.register(modEventBus);
        ModJukeboxSongs.register(modEventBus);
        ModBiomeModifiers.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModConfiguredFeatures.register(modEventBus);
        ModPlacedFeatures.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        net.v_black_cat.goetydelight.loot.RegHelper.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModBuffTypes.register(modEventBus);
        ModRituals.register(modEventBus);
        GDVisualEffects.register(modEventBus);
        ModAdvancementsTrigger.TRIGGERS.register(modEventBus);

        ModStructures.register(modEventBus);
        ModStructurePieceTypes.register(modEventBus);
        ModStructureProcessorTypes.register(modEventBus);
    }

    /**
     * 集中注册所有事件监听器
     */
    private void registerEvents(IEventBus modEventBus) {
        // Mod 总线事件
        modEventBus.addListener(CommonSetupHandler::onCommonSetup);
        modEventBus.addListener(EventPriority.LOWEST, AddCreativeHandler::onAddCreative);
        modEventBus.addListener(RegisterPayloadHandlersEventHandler::register);
        modEventBus.addListener(ModEntityAttributesHandler::onEntityAttributeCreation);
        modEventBus.addListener(EdibleMarbleHandler::onModifyDefaultComponents);
        modEventBus.addListener(net.v_black_cat.goetydelight.events.CapabilityEventHandler::registerCapabilities);
        modEventBus.addListener(ModCommonConfig::onLoad);
        // 万毒盛宴：配置变化（配置界面保存 / 文件重载）后丢弃效果缓存，下次使用时重建
        modEventBus.addListener(net.v_black_cat.goetydelight.item.food.TenThousandPoisonFeastItem::onConfigChanged);

        // 游戏总线事件
        NeoForge.EVENT_BUS.addListener(ServerStartingHandler::onServerStarting);
        // 万毒盛宴：进入存档 / 服务器启动时读取一次效果缓存，退出存档时丢弃
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.item.food.TenThousandPoisonFeastItem::onServerStarted);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.item.food.TenThousandPoisonFeastItem::onServerStopped);
        NeoForge.EVENT_BUS.addListener(LivingEntityUseItemEventHandler::onItemUseFinish);
        NeoForge.EVENT_BUS.addListener(EntityTickEventHandler::onEntityTick);
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEventHandler::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(AttackEntityEventHandler::onAttackEntity);
        NeoForge.EVENT_BUS.addListener(LivingDamageEventHandler::onLivingHurtPre);
        NeoForge.EVENT_BUS.addListener(LivingDamageEventHandler::onLivingHurtPost);
        NeoForge.EVENT_BUS.addListener(MobEffectEventHandler::onEffectApplicable);
        NeoForge.EVENT_BUS.addListener(MobEffectEventHandler::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(PlayerInteractEventHandler::onLeftClickEmpty);
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEventHandler::onLivingIncomingDamage);
        NeoForge.EVENT_BUS.addListener(LivingChangeTargetEventHandler::onLivingChangeTarget);
        // 爱与丰饶药云的存活管理（按时长回收 + 被 Goety 提前判废时补回）
        NeoForge.EVENT_BUS.addListener(LoveCloudTracker::onServerTick);
        NeoForge.EVENT_BUS.addListener(LoveCloudTracker::onServerStopped);
        NeoForge.EVENT_BUS.addListener(PlayerTickEventHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PlayerTickEventHandler::onBreakSpeed);
        NeoForge.EVENT_BUS.addListener(PlayerTickEventHandler::onPlayerDeath);
        NeoForge.EVENT_BUS.addListener(PlayerTickEventHandler::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(GhostFarmerBlockBreakHandler::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onAttackEntity);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onProjectileImpact);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onLivingHurt);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true,
                net.v_black_cat.goetydelight.events.SoulCageEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onLivingHeal);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onLivingExperienceDrop);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onExplosionStart);
        NeoForge.EVENT_BUS.addListener(net.v_black_cat.goetydelight.events.SoulCageEvents::onExplosionDetonate);

    }
}
