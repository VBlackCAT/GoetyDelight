package net.v_black_cat.goetydelight.init;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.mojang.serialization.Codec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.buff.ActiveBuffs;
import net.v_black_cat.goetydelight.buff.BuffInstance;
import net.v_black_cat.goetydelight.effect.WardenEffect;
import net.v_black_cat.goetydelight.util.EntityTimers;
import net.v_black_cat.goetydelight.util.FoodState;
import net.v_black_cat.goetydelight.visual.EntityVisualEffects;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/** 统一管理所有附件类型的注册。 附件用于为实体等对象附加临时或持久化数据。 */
public class ModAttachments {

    private static final StreamCodec<
            ByteBuf,
            ActiveBuffs> ACTIVE_BUFFS_STREAM_CODEC = BuffInstance.STREAM_CODEC.apply(ByteBufCodecs.list())
            .map(ActiveBuffs::fromNetwork, ModAttachments::toInstanceList);

    private static final StreamCodec<
            ByteBuf,
            EntityVisualEffects> VISUAL_EFFECTS_STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG.map(
            tag -> {
                EntityVisualEffects effects = new EntityVisualEffects();
                effects.deserializeNBT(tag);
                return effects;
            },
            EntityVisualEffects::serializeNBTForSync
    );

    private static List<BuffInstance> toInstanceList(ActiveBuffs buffs) {
        List<BuffInstance> all = new ArrayList<>();
        for (ResourceLocation typeId : buffs.getActiveTypes()) {
            all.addAll(buffs.getInstances(typeId));
        }
        return all;
    }

    public static final DeferredRegister<
            AttachmentType<
                    ?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, GoetyDelight.MODID);

    public static final Supplier<
            AttachmentType<ActiveBuffs>> ACTIVE_BUFFS = ATTACHMENT_TYPES.register("active_buffs",
            () -> AttachmentType.serializable(ActiveBuffs::new)
                    .copyOnDeath()
                    .sync(ACTIVE_BUFFS_STREAM_CODEC)
                    .build()
    );

    public static final Supplier<
            AttachmentType<
                    EntityVisualEffects>> VISUAL_EFFECTS = ATTACHMENT_TYPES.register("visual_effects",
            () -> AttachmentType.builder(EntityVisualEffects::new)
                    .serialize(new VisualEffectsSerializer()) // 提取为独立类或 lambda
                    .copyOnDeath()
                    .sync(VISUAL_EFFECTS_STREAM_CODEC)
                    .build()
    );

    public static final Supplier<
            AttachmentType<
                    FoodState>> FOOD_STATE = ATTACHMENT_TYPES.register("food_state",
            () -> AttachmentType.builder(FoodState::new)
                    .serialize(new FoodStateSerializer())
                    .copyOnDeath()
                    .build()
    );

    // 运行时状态不序列化，不随死亡复制。
    public static final Supplier<AttachmentType<WardenEffect.VibrationState>> WARDEN_VIBRATIONS =
            ATTACHMENT_TYPES.register("warden_vibrations", () -> AttachmentType.builder(
                    holder -> new WardenEffect.VibrationState((LivingEntity) holder)).build());

    public static final Supplier<AttachmentType<EntityTimers>> VISUAL_TIMERS =
            ATTACHMENT_TYPES.register("visual_timers", () -> AttachmentType.builder(EntityTimers::new).build());
    public static final Supplier<AttachmentType<EntityTimers>> BISCAT_TIMERS =
            ATTACHMENT_TYPES.register("biscat_timers", () -> AttachmentType.builder(EntityTimers::new).build());
    public static final Supplier<AttachmentType<Long>> DASH_COOLDOWN =
            ATTACHMENT_TYPES.register("dash_cooldown", () -> AttachmentType.builder(() -> 0L).build());

    // 次数由受击实体持有，离线玩家不会被长期存活的目标引用。
    public static final Supplier<AttachmentType<Map<Player, Integer>>> SOUL_DRAIN_COUNTS =
            ATTACHMENT_TYPES.register("soul_drain_counts",
                    () -> AttachmentType.<Map<Player, Integer>>builder(() -> new WeakHashMap<>()).build());

    // ==================== MinionBoost 层数附件（循环注册） ====================

    /** 使用枚举或循环注册多个类似的整数附件，避免重复代码。 */
    private enum MinionBoostType {
        STEW("minion_stew_boost_count"),
        SOUP("minion_soup_boost_count");

        final String path;

        MinionBoostType(String path) {
            this.path = path;
        }
    }

    public static final Supplier<
            AttachmentType<
                    Integer>> MINION_STEW_BOOST_COUNT = registerIntAttachment(MinionBoostType.STEW);
    public static final Supplier<
            AttachmentType<
                    Integer>> MINION_SOUP_BOOST_COUNT = registerIntAttachment(MinionBoostType.SOUP);

    private static Supplier<AttachmentType<Integer>> registerIntAttachment(MinionBoostType type) {
        return ATTACHMENT_TYPES.register(type.path,
                () -> AttachmentType.builder(() -> 0)
                        .serialize(Codec.INT)
                        .copyOnDeath()
                        .build()
        );
    }

    // ==================== 虚妄箴言背部模型 ====================

    /**
     * 虚妄箴言「背在背上」时所在的主背包槽位（0-35）；-1 表示没有背在背上。
     *
     * <p>由 {@code FalseProverbsItem#refreshBackSlot} 写入，触发时机是「背包真的变了」：
     * 玩家容器菜单上原版的槽位监听器（只在 {@code ItemStack.matches} 为假时回调）、
     * 快捷栏切格的 {@code ServerGamePacketListenerImplMixin}，以及登录 / 重生 / 换维度。
     * <b>不是每 tick 轮询</b>。{@code Entity#setData} 会自动同步给附近玩家（含玩家本人），
     * 新玩家开始追踪实体 / 玩家登录时 NeoForge 也会补发一次初始值。
     */
    public static final Supplier<
            AttachmentType<
                    Integer>> FALSE_PROVERBS_BACK_SLOT = ATTACHMENT_TYPES.register("false_proverbs_back_slot",
            () -> AttachmentType.builder(() -> -1)
                    .serialize(Codec.INT)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build()
    );

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    private static final class FoodStateSerializer
            implements IAttachmentSerializer<CompoundTag, FoodState> {

        @Override
        public FoodState read(IAttachmentHolder holder, CompoundTag tag,
                HolderLookup.Provider provider) {
            FoodState state = new FoodState();
            state.fromTag(tag);
            return state;
        }

        @Override
        public CompoundTag write(FoodState attachment, HolderLookup.Provider provider) {
            return attachment.toTag();
        }
    }

    private static final class VisualEffectsSerializer
            implements IAttachmentSerializer<CompoundTag, EntityVisualEffects> {

        @Override
        public EntityVisualEffects read(IAttachmentHolder holder, CompoundTag tag,
                HolderLookup.Provider provider) {
            EntityVisualEffects effects = new EntityVisualEffects();
            effects.deserializeNBT(tag);
            return effects;
        }

        @Override
        public CompoundTag write(EntityVisualEffects attachment, HolderLookup.Provider provider) {
            return attachment.serializeNBT();
        }
    }
}
