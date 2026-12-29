package net.v_black_cat.goetydelight.block;

import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.items.FlameCaptureItem;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.SEHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import net.v_black_cat.goetydelight.init.ModServerConfig;
import net.v_black_cat.goetydelight.init.ModBlockEntities;
import net.v_black_cat.goetydelight.init.ModEntities;
import net.v_black_cat.goetydelight.entities.TargetDummyEntity;
import net.v_black_cat.goetydelight.screen.SoulCageMenu;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 闂傚倷娴囬褏鎹㈤幒妤€鏋佸┑鐘崇閸嬨倕鈹戦悩鎻掓殶闁崇粯娲熼幃妤呮晲鎼粹€斥拻闂佺鍑界紞渚€寮婚敓鐘茬＜婵犲﹤瀚▓灞解攽閻愮偣鈧妲愰弴銏犵劦妞ゆ巻鍋撴繝鈧柆宥呯；婵☆垵鍋愮粈濠囨倵閿濆骸鏋涙潻? * <p>
 * 闂傚倷绀侀幉锟犳偡椤栨稓顩叉繛鍡樺灦瀹曞弶鎱ㄥΟ璇差暢闁稿鎸搁埥澶娾枍閾忣偄鐏ラ柕鍡樺浮閹虫粓宕归鈩冨攭闂備胶鎳撻悺銊у垝鎼搭煈鏁傞弶鍫涘妿缁犻箖鏌涢垾宕囩濠⒀勭叀閺屸剝绗熼埀顒傜不閺嵮呮殾婵炲棙鎸婚崵鎺楁煏閸繃顥犻柡鍡欏█閺岋絾鎯旈敐鍡楁畬闂佸搫鐗滈崜鐔奉嚕閹惰姤鏅查柛顐犲灮閺夌顪冮妶鍡楀闁稿﹥娲栭锝嗐偅閸愨晝鍙嗗┑鐐村灦閻熝囧煡婢跺浜滈柨鏃囶潐濞呭懏銇勯鐘茬伈闁圭绻濇俊鍫曞幢濞嗘垵鐐婇梻鍌欑閹碱偆绮旈弶鎳ㄦ椽鏁冮埀顒勨€旈崘顔肩＜闁绘劘灏欓鍥ㄧ節閵忥絾纭鹃悗鍨浮瀹曞灚寰勯幇顔煎絼闂佹悶鍎村▔娑欑閻愮儤鐓曟繛鍡楃箰椤掋垺绻涢懝閭﹀殭閾伙綁鏌涘┑鍡楊仾闁哄绠栧铏规偘閳ュ厖澹曢梺鑽ゅТ濞诧箒銇愰崘銊愭帗绻濋崶銊у幘?闂佽瀛╅鏍窗濮樿泛绠犻柟鍓х帛閸庡秹鏌ｅΟ鑲╁笡闁稿顑夐弻宥夊传閸曢潧鍓崇紓浣插亾濠㈣埖鍔栭悡鏇㈡煙闁箑澧扮亸蹇旂箾鐎涙鐭嬮悽顖椻偓宕囨殾闁靛繈鍊栭崑鍕煠閸濄儲鏆╅悹鎰枛閺岋絾鎯旈敐鍡楁畬缂佸墽铏庨崢楣冨礆閹烘惟鐟滃繑绋夊鍡曠箚闁靛牆鎷嬮崕鎴犵磼閳? * 闂傚倷鑳堕幊鎾诲箹椤愇诲洭骞庨挊澶岀暰闂侀潧鐗嗛ˇ浼村磻鐎ｎ喗鐓冮柛婵嗗椤忣偆绱掗悩宸吋闁哄本绋栫粻娑氣偓锝庝簻婵倝姊洪幖鐐测偓鏍垝閹剧粯鍋?27 闂傚倷绀侀幖顐ょ矓閸洖鍌ㄧ憸鏃堝箖濞差亜惟闁宠桨鑳堕敍婊冾渻閵堝骸骞楅悽顖滃仱閻涱噣濮€閵堝棗鈧灚绻涢幋鐑嗕痪妞ゅ繐鐗嗙壕鑽も偓骞垮劚閹峰鎮￠妷鈺傜厓闁宠桨绀侀弳娆撴煟韫囨棏娈橀柍褜鍓欓悘姘熆濮椻偓楠炲﹪骞橀懜娈垮仺濡炪倖鎸堕崹鍦矆閸曨垱鐓ｉ煫鍥ㄦ礃閸も偓闂佹娊鏀遍悧鐘诲蓟濞戞ǚ鏀介柛娑卞灠婵¤棄鈹戦悩顐壕濡炪倖鎸鹃崑鎴﹀焵椤掍礁娴€规洏鍔戦、娑樜旀担瑙勭彈闂傚倷绀侀幖顐﹀疮閸愭祴鏋栨繛鎴炵懅椤╃兘鏌ｅΟ鐑樷枙婵為棿鍗抽弻鏇＄疀閺囩倫锛勭磼閹插鍒伴棁澶愭煥濠靛棙顥犻柣婊嗗吹缁辨帗娼忛妸褏鐣靛銈庡亖閸ㄤ粙寮幇鏉跨妞ゆ挾濮甸崯鎾⒒娴ｅ憡鎯堥柛濠佺矙閿濈偞寰勭仦缁㈡綗闂佽法鍠撴慨鏉懳涘Ο璁崇箚闁靛牆鍊告禍楣冩偡濠婂懎顣奸柣鎿勭節閻涱喗鎯旈妸锕€鐧勬繝銏ｆ硾閿曪箓骞冩總鍛娾拺? */
public class SoulCageBlockEntity extends BlockEntity implements MenuProvider, ContainerData {
    public static final int STORAGE_SLOTS = 27;
    public static final int SOUL_SLOT = 27;
    public static final int MOB_SLOT = 28;
    public static final int SLOT_COUNT = 29;

    public static final int DATA_COUNT = 13;
    private static final int MAX_STORED_RECORDS = 128;
    private static final int PREVIEW_DROP_LIMIT = 12;
    private static final int PREVIEW_ROLLS = 16;
    private static final GameProfile PREVIEW_PLAYER = new GameProfile(
            UUID.fromString("29d6719b-5ba5-4c33-a646-c73f999b6b93"), "SoulCagePreview");
    private static final int SHUA_ANIM_TICKS = 10;
    private static final int PAID_WORK_TICKS = 20;

    private static final String TAG_INVENTORY = "Inventory";
    private static final String TAG_PENDING = "PendingOutput";
    private static final String TAG_PREVIEW = "PreviewDrops";
    private static final String TAG_LAST_ATTACK = "LastAttack";
    private static final String TAG_ATTACK_HISTORY = "AttackHistory";
    private static final String TAG_SPAWN_DUMMY = "SpawnDummy";
    private static final String TAG_RUNNING = "Running";
    private static final String TAG_INTERVAL = "AttackInterval";
    private static final String TAG_COOLDOWN = "AttackCooldown";
    private static final String TAG_PAID_WORK_TICKS = "PaidWorkTicks";
    private static final String TAG_FAKE_TARGET_DATA = "FakeTarget";
    private static final String TAG_EXPERIENCE = "StoredExperience";
    private static final String TAG_DUMMY_UUID = "DummyUUID";
    private static final String TAG_SHUA_RAISED = "ShuaRaised";
    private static final String TAG_SHUA_ANIM_START = "ShuaAnimStart";

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            SoulCageBlockEntity.this.onInventoryChanged(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == SOUL_SLOT) {
                return isSoulSource(stack);
            }
            if (slot == MOB_SLOT) {
                return isMobCage(stack);
            }
            return slot < STORAGE_SLOTS;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == SOUL_SLOT || slot == MOB_SLOT ? 1 : 64;
        }
    };

    /** 闂傚倷鑳堕…鍫㈡崲鐎ｎ€㈠綊宕堕澶嬫櫓闂婎偄娲﹂幖鈺侇焽娴煎瓨鐓ユ繝闈涙椤忣偊鏌ｉ悢鍛婂磳闁哄矉绻濆畷鎺戔攽閹邦厾绉风紓鍌欑劍閸炶崵鎹㈠┑鍡╁殨妞ゆ巻鍋撻摶鏍归敐鍥┿€婇柡瀣懇濮婃椽宕ㄦ繝鍕櫗闂佺粯顨嗙划宀勫煝閹捐绠ｉ柨鏇楀亾闁活厽顨嗛妵鍕疀閹惧銈╅梺鎼炲€戦崹浠嬪箖濡も偓閳藉鈻嶉褌閭€规洘鍨甸濂稿炊閵娿儲鐎梻浣虹《閸撴繈銆冮崱娆戠焿闁割偁鍎查悡?*/
    private final IItemHandler storageHandler = new RangedWrapper(this.inventory, 0, STORAGE_SLOTS) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }
    };

    private final List<ItemStack> pendingOutput = new ArrayList<>();
    private final List<ItemStack> previewDrops = new ArrayList<>();
    private final List<AttackRecord> attackHistory = new ArrayList<>();
    private boolean previewDirty = true;
    private boolean lastAttackProvisional;

    @Nullable
    private AttackRecord lastAttack;

    private boolean spawnDummy;
    private boolean running;
    private float lastTargetHealth = -1.0F;
    private long lastTargetHealthDrop;
    private boolean fallbackDamage;
    private boolean targetDeathHandled;
    private int targetDeathTicks;
    private boolean fallbackLogged;
    private int attackCount;
    @Nullable
    private List<ItemEntity> capturedTargetDrops;
    private static final java.util.Map<Class<?>, java.lang.reflect.Field> REDUCED_DAMAGE_FIELDS = new java.util.HashMap<>();
    private static final java.util.Map<Class<?>, java.lang.reflect.Field> DAMAGE_BUCKET_FIELDS = new java.util.HashMap<>();
    private static final java.util.Map<Class<?>, java.lang.reflect.Method> DPS_CAP_METHODS = new java.util.HashMap<>();
    private int attackInterval = -1;
    private int attackCooldown;
    @Nullable
    private LivingEntity fakeTarget;
    @Nullable
    private CompoundTag fakeTargetData;
    private int storedExperience;

    @Nullable
    private AttackRecord replayRecord;
    @Nullable
    private LivingEntity replayAttacker;
    @Nullable
    private Entity replayDirect;
    @Nullable
    private DamageSource lastAttackSource;
    private int paidWorkTicks;

    private boolean shuaRaised;
    private long shuaAnimStart;

    @Nullable
    private UUID dummyUUID;

    private boolean loading;
    private boolean inserting;

    @Nullable
    private String cachedMobId;
    @Nullable
    private EntityType<?> cachedMobType;
    @Nullable
    private LivingEntity cachedProbe;

    @Nullable
    private FakePlayer fakePlayer;

    public SoulCageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOUL_CAGE_BE.get(), pos, state);
    }

    // ------------------------------------------------------------------
    // 闂備礁婀遍崢褔鎮洪妸鈺佺闁归棿鐒﹂崑銈夋煏婵犲繐顩柍缁樻楠炴牕菐椤掆偓閳ь剚娲熷畷銏ゅ箻椤旇В鎷?    // ------------------------------------------------------------------

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    public IItemHandler getStorageHandler() {
        return this.storageHandler;
    }

    public ItemStack getSoulStack() {
        return this.inventory.getStackInSlot(SOUL_SLOT);
    }

    public ItemStack getMobCage() {
        return this.inventory.getStackInSlot(MOB_SLOT);
    }

    public static boolean isSoulSource(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof ITotem || stack.is(ModItems.SOUL_TRANSFER.get()));
    }

    private static CompoundTag customTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static boolean isMobCage(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof FlameCaptureItem) {
            return FlameCaptureItem.hasEntity(stack);
        }
        return stack.getItem() instanceof net.minecraft.world.item.SpawnEggItem;
    }

    public int getSoulsStored() {
        ItemStack stack = this.getSoulStack();
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.getItem() instanceof ITotem) {
            return ITotem.currentSouls(stack);
        }
        if (stack.is(ModItems.SOUL_TRANSFER.get())) {
            Player owner = this.getSoulOwner();
            if (owner != null && SEHelper.getSEActive(owner)) {
                return SEHelper.getSESouls(owner);
            }
            return customTag(stack).getInt("Souls");
        }
        return 0;
    }

    @Nullable
    private Player getSoulOwner() {
        ItemStack stack = this.getSoulStack();
        if (!stack.is(ModItems.SOUL_TRANSFER.get()) || stack.get(DataComponents.CUSTOM_DATA) == null) {
            return null;
        }
        CompoundTag tag = customTag(stack);
        if (!tag.hasUUID("owner") || !(this.level instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.getPlayerByUUID(tag.getUUID("owner"));
    }

    private boolean consumeSouls(int amount) {
        if (amount <= 0) {
            return true;
        }
        ItemStack stack = this.getSoulStack();
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ITotem) {
            if (ITotem.currentSouls(stack) < amount) {
                return false;
            }
            ITotem.decreaseSouls(stack, amount);
            this.sync();
            return true;
        }
        if (stack.is(ModItems.SOUL_TRANSFER.get())) {
            Player owner = this.getSoulOwner();
            if (owner != null && SEHelper.getSEActive(owner)) {
                if (SEHelper.getSESouls(owner) < amount) {
                    return false;
                }
                SEHelper.decreaseSESouls(owner, amount);
                SEHelper.sendSEUpdatePacket(owner);
                this.sync();
                return true;
            }
            CompoundTag tag = customTag(stack);
            int current = tag.getInt("Souls");
            if (current < amount) {
                return false;
            }
            tag.putInt("Souls", current - amount);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            this.sync();
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // 闂傚倷鑳堕崕鐢稿疾閳哄懎绐楁俊銈呮噺閸嬪鏌ㄥ┑鍡╂Ч闁稿鍔戦弻锝夊棘閹稿孩鍎撻梺?    // ------------------------------------------------------------------

    @Nullable
    public String getMobId() {
        ItemStack cage = this.getMobCage();
        if (cage.isEmpty()) {
            return null;
        }
        if (cage.getItem() instanceof net.minecraft.world.item.SpawnEggItem spawnEgg) {
            EntityType<?> type = spawnEgg.getType(cage);
            if (type == null) {
                return null;
            }
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            return key == null ? null : key.toString();
        }
        if (cage.get(DataComponents.CUSTOM_DATA) == null) {
            return null;
        }
        String id = customTag(cage).getString("mob");
        return id.isEmpty() ? null : id;
    }

    @Nullable
    public EntityType<?> getMobType() {
        String id = this.getMobId();
        if (id == null) {
            this.cachedMobId = null;
            this.cachedMobType = null;
            this.cachedProbe = null;
            return null;
        }
        if (!id.equals(this.cachedMobId)) {
            this.cachedMobId = id;
            ResourceLocation key = ResourceLocation.tryParse(id);
            this.cachedMobType = key == null ? null : BuiltInRegistries.ENTITY_TYPE.get(key);
            this.cachedProbe = null;
        }
        return this.cachedMobType;
    }

    @Nullable
    private LivingEntity getMobProbe() {
        EntityType<?> type = this.getMobType();
        if (type == null || this.level == null || this.level.isClientSide) {
            return null;
        }
        if (this.cachedProbe == null || this.cachedProbe.getType() != type) {
            try {
                Entity entity = type.create(this.level);
                this.cachedProbe = entity instanceof LivingEntity living ? living : null;
                if (this.cachedProbe != null) {
                    this.cachedProbe.moveTo(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.0D, this.worldPosition.getZ() + 0.5D, 0.0F, 0.0F);
                }
            } catch (Exception exception) {
                this.cachedProbe = null;
            }
        }
        return this.cachedProbe;
    }

    private static double attributeValue(LivingEntity entity, Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance instance = entity.getAttribute(attribute);
        return instance == null ? 0.0D : instance.getValue();
    }

    public int getMobMaxHealth() {
        LivingEntity probe = this.getMobProbe();
        if (probe == null) {
            return 0;
        }
        double health = attributeValue(probe, Attributes.MAX_HEALTH);
        return Math.max(1, (int) Math.round(health));
    }

    public float getMobAttackDamage() {
        LivingEntity probe = this.getMobProbe();
        return probe == null ? 0.0F : (float) attributeValue(probe, Attributes.ATTACK_DAMAGE);
    }

    public float getMobArmor() {
        LivingEntity probe = this.getMobProbe();
        return probe == null ? 0.0F : (float) attributeValue(probe, Attributes.ARMOR);
    }

    public float getMobToughness() {
        LivingEntity probe = this.getMobProbe();
        return probe == null ? 0.0F : (float) attributeValue(probe, Attributes.ARMOR_TOUGHNESS);
    }

    public boolean isBossTarget() {
        LivingEntity probe = this.getMobProbe();
        if (probe == null) {
            return false;
        }
        if (probe instanceof EnderDragon || probe instanceof WitherBoss) {
            return true;
        }
        String className = probe.getClass().getName();
        if (className.contains(".entities.boss.") || className.toLowerCase(Locale.ROOT).contains("boss")) {
            return true;
        }
        return probe instanceof Monster && this.getMobMaxHealth() >= ModServerConfig.getSoulCageBossHealthThreshold();
    }

    // ------------------------------------------------------------------
    // 闂傚倷鑳剁划顖炩€﹂崼銉ユ槬闁哄稁鍘奸悞?    // ------------------------------------------------------------------

    public boolean isSpawnDummy() {
        return this.spawnDummy;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean running) {
        this.running = running;
        this.resetTargetTracking();
        if (running) {
            // 闁告凹鍨版慨鈺呭籍閼稿灚鏆柛銉у仱濠㈠繒鈧稒鍔曢悿鍕媴閹炬墎鍋?
        this.spawnDummy = false;
            this.despawnDummy();
        }
        this.sync();
    }

    public int getAttackInterval() {
        return this.getInterval();
    }

    private int getInterval() {
        if (this.attackInterval <= 0) {
            this.attackInterval = ModServerConfig.getSoulCageDefaultAttackInterval();
        }
        return this.attackInterval;
    }

    @Nullable
    public AttackRecord getLastAttack() {
        return this.lastAttack;
    }

    public List<AttackRecord> getAttackRecords() {
        List<AttackRecord> records = new ArrayList<>(this.attackHistory.size() + 1);
        if (this.lastAttack != null) {
            records.add(this.lastAttack);
            records.addAll(this.attackHistory);
        }
        return List.copyOf(records);
    }

    private boolean trimAttackHistory() {
        int limit = ModServerConfig.getSoulCageMaxRecords() - 1;
        if (this.attackHistory.size() > limit) {
            this.attackHistory.subList(limit, this.attackHistory.size()).clear();
            return true;
        }
        return false;
    }

    public List<ItemStack> getPreviewDrops() {
        return this.previewDrops;
    }

    public int getSoulCostPerSecond() {
        int base = ModServerConfig.getSoulCageSoulCostBase();
        int step = Math.max(1, ModServerConfig.getSoulCageSoulCostHealthStep());
        double cost = (long) base + this.getMobMaxHealth() / step;
        if (this.isBossTarget()) {
            cost = Math.ceil(cost * ModServerConfig.getSoulCageBossSoulMultiplier());
        }
        return (int) Math.max(1, cost);
    }

    public float getShuaProgress(float partialTick) {
        if (this.level == null) {
            return this.shuaRaised ? 1.0F : 0.0F;
        }
        double elapsed = this.level.getGameTime() + partialTick - this.shuaAnimStart;
        double t = Mth.clamp(elapsed / (double) SHUA_ANIM_TICKS, 0.0D, 1.0D);
        float eased = (float) (t * t * (3.0D - 2.0D * t));
        return this.shuaRaised ? eased : 1.0F - eased;
    }

    private boolean hasSoulPayment() {
        return isSoulSource(this.getSoulStack())
                && (this.paidWorkTicks > 0 || this.getSoulsStored() >= this.getSoulCostPerSecond());
    }

    public boolean canWork() {
        return this.running
                && !this.isBannedTarget()
                && this.hasSoulPayment()
                && this.getMobType() != null
                && this.lastAttack != null
                && this.pendingOutput.isEmpty()
                && this.hasStorageRoom();
    }

    private boolean hasStorageRoom() {
        for (int slot = 0; slot < STORAGE_SLOTS; slot++) {
            ItemStack stack = this.inventory.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getCount() < Math.min(this.inventory.getSlotLimit(slot), stack.getMaxStackSize())) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Tick
    // ------------------------------------------------------------------

    public void clientTick() {
    }

    public void serverTick() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        if (this.trimAttackHistory()) {
            this.sync();
        }
        boolean raised = isSoulSource(this.getSoulStack());
        if (raised != this.shuaRaised) {
            this.shuaRaised = raised;
            this.shuaAnimStart = this.level.getGameTime();
            this.sync();
        }
        if (this.getBlockState().getValue(SoulCageBlock.ACTIVE) != raised) {
            this.level.setBlock(this.worldPosition, this.getBlockState().setValue(SoulCageBlock.ACTIVE, raised), 3);
        }

        if (this.spawnDummy) {
            TargetDummyEntity dummy = this.findDummy();
            if (dummy == null || !dummy.blockPosition().equals(this.worldPosition.above())) {
                if (dummy != null) {
                    dummy.discard();
                }
                this.spawnDummy = false;
                this.dummyUUID = null;
                this.sync();
            }
        }

        if (!this.pendingOutput.isEmpty()) {
            this.flushPendingOutput();
        }

        if (this.getMobType() == null || this.lastAttack == null) {
            this.discardFakeTarget();
            return;
        }
        if (this.isBannedTarget()) {
            this.discardFakeTarget();
            return;
        }

        LivingEntity target = this.fakeTarget;
        if (target != null && (target.isDeadOrDying() || target.isRemoved())) {
            this.advanceTargetDeath(target);
            return;
        }
        if (!this.canWork()) {
            this.resetTargetTracking();
            return;
        }

        target = this.getOrSpawnTarget();
        if (target == null) {
            return;
        }
        if (this.paidWorkTicks == 0) {
            if (!this.consumeSouls(this.getSoulCostPerSecond())) {
                return;
            }
            this.paidWorkTicks = PAID_WORK_TICKS;
        }
        this.paidWorkTicks--;
        this.level.blockEntityChanged(this.worldPosition);

        LivingEntity activeTarget = target;
        this.captureTargetDrops(target, () -> this.tickDetachedTarget(activeTarget));
        if (!target.isAlive()) {
            return;
        }
        Vec3 targetPos = Vec3.atCenterOf(this.worldPosition).add(0.0D, 1.0D, 0.0D);
        target.setPos(targetPos.x, targetPos.y, targetPos.z);
        target.setDeltaMovement(Vec3.ZERO);
        this.updateTargetHealthTracking(target);

        if (--this.attackCooldown <= 0) {
            this.attackCooldown = Math.max(1, this.getInterval());
            this.captureTargetDrops(target, () -> this.performAttack(activeTarget));
        }
    }

    private void advanceTargetDeath(LivingEntity target) {
        if (!target.isRemoved()) {
            this.captureTargetDrops(target, () -> {
                if (!this.targetDeathHandled) {
                    this.targetDeathHandled = true;
                    if (target.deathTime == 0) {
                        target.deathTime = 1;
                    }
                    this.finishTargetDeath(target);
                }
                if (!target.isRemoved()) {
                    this.tickDetachedTarget(target);
                }
            });
            if (!target.isRemoved() && ++this.targetDeathTicks <= 220) {
                Vec3 deathPos = Vec3.atCenterOf(this.worldPosition).add(0.0D, 1.0D, 0.0D);
                target.setPos(deathPos.x, deathPos.y, deathPos.z);
                target.setDeltaMovement(Vec3.ZERO);
                return;
            }
        }
        this.discardFakeTarget();
        this.fakeTargetData = null;
        this.resetTargetTracking();
        this.sync();
    }

    private void updateTargetHealthTracking(LivingEntity target) {
        long now = this.level == null ? 0L : this.level.getGameTime();
        float health = target.getHealth();
        if (this.lastTargetHealth < 0.0F) {
            this.lastTargetHealth = health;
            this.lastTargetHealthDrop = now;
            this.fallbackDamage = false;
            return;
        }
        if (health < this.lastTargetHealth - 0.01F) {
            this.lastTargetHealth = health;
            this.lastTargetHealthDrop = now;
            this.fallbackDamage = false;
        } else if (now - this.lastTargetHealthDrop >= 300L) {
            // 15 缂佸甯楅惀鍛村嫉婢跺绔撮悶娑掑亾闁挎稒淇洪～瀣▔閾忕懓顥楁繛鍫濓攻濡倝寮畝瀣闁衡偓闁稖绀嬪ǎ鍥ㄧ箓缁ㄨ櫕瀵奸妶鍜佸敽婵☆垪鈧磭纭€闁?
        this.fallbackDamage = true;
            if (!this.fallbackLogged) {
                this.fallbackLogged = true;
            }
        }
        this.lastTargetHealth = health;
    }

    private void resetTargetTracking() {
        this.lastTargetHealth = -1.0F;
        this.lastTargetHealthDrop = this.level == null ? 0L : this.level.getGameTime();
        this.fallbackDamage = false;
    }

    public boolean isFallbackDamageActive() {
        return this.fallbackDamage;
    }

    public boolean isBannedTarget() {
        String id = this.getMobId();
        return id != null && ModServerConfig.getSoulCageBannedMobs().contains(id.toLowerCase(java.util.Locale.ROOT));
    }

    /** 婵?30 婵炲棌鍓濋弫楣冨礄婵犳碍顎栧ù?10% 婵炲矁宕甸弸鐔兼煂韫囥儳绀?00 婵炲棌鈧櫕鍊甸悗鐟拌嫰閸欏繒绮嬫担鐑樼亶闁?*/
    public float getHealMultiplier() {
        if (this.attackCount < 30) {
            return 1.0F;
        }
        int steps = this.attackCount / 30;
        return Math.max(0.0F, 1.0F - steps * 0.10F);
    }

    public int getAttackCount() {
        return this.attackCount;
    }

    /** 闁哄嫭鍎崇槐锛勬喆閿曗偓瑜?die闁挎稑濂旂换姘辨嫚?LivingDeathEvent/闁瑰搫顦抽幆銈夋焻閺勫繒甯嗛柨娑樼墕鐎垫﹢骞忛璺ㄧ殤濞寸姾鍩栭崸濠囧礉閻樺灚鐣遍柟鍝勵槼閹倝鏁嶆径瀣挃閻炴稑琚埀?*/
    private void finishTargetDeath(LivingEntity target) {
        if (!(this.level instanceof ServerLevel serverLevel) || target.isRemoved()) {
            return;
        }
        DamageSource source = this.lastAttackSource;
        if (source == null && this.lastAttack != null) {
            source = this.buildDamageSource(serverLevel, this.lastAttack, this.replayAttacker, this.replayDirect);
        }
        if (source == null) {
            source = serverLevel.damageSources().generic();
        }
        try {
            target.die(source);
        } catch (Exception exception) {
            net.v_black_cat.goetydelight.GoetyDelight.LOGGER.warn("[SoulCage] die failed: {}", exception.toString());
        }
    }

    /**
     * 闁归潧顑呮慨?tick 濞戞挸绉村﹢顏呯▔閺嶎偅娅曞☉鎿冨幘濞堟垿宕戦崶鈺傜獥闁哄秴娲㈤埀?     * <p>闂侇喓鍔岄崹?BOSS 闁?tick 闁革负鍔忛崝姘辩矉鐠佸磭鐟柣锝呮湰濡炲倹瀵煎顓烆潝鐎殿喖鍊搁悥鍫曟晬濞戞粎绠归梺鎻掑缁绘氨鎷犳担绋啃楅柟顑跨閸ｇ儤瀵奸妶鍫悁闁哄啳娉涘▍鎺楁晬閸︽槮taclysm 闁?     * reducedDamageTicks闁挎稑顦伴惁?tick 闁煎嘲鍟块惃顖炴焻閹烘垵娅?1闁挎稑鑻幆渚€宕氬▎蹇撴濞寸鍊撶槐鐗堢▔閳ь剟鎯勯弶鎴滅不闁革负鍔戦悵顔芥媴瀹ュ啠鍋?/p>
     */
    private void tickDetachedTarget(LivingEntity target) {
        if (target instanceof net.minecraft.world.entity.Mob mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        try {
            target.tick();
        } catch (Exception exception) {
            if (target.invulnerableTime > 0) {
                target.invulnerableTime--;
            }
        }
        if (target instanceof net.minecraft.world.entity.Mob mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        }
    }

    /**
     * 闁哄倹澹嗘晶妤呮倶閹冪秮 BOSS闁?.x闁挎稑顦遍弫?damageBucket 闁稿鑹炬慨鈺呭箑娴ｇ娅ゅù绗哄€х槐鐨宨ck 闁告劕鎳忕€?DpsCap/20 閻炴稒婢橀崳娲晬?     * 濞达絽妫旂划搴ㄥ捶?!isNoAi() 闁哄啳鍩栨晶鐣屾偘鐏炵儵鍋撻崒姘捣闁烩晩鍠楅悥锝堢疀閸涙番鈧繘寮?noAI闁挎稑鑻幆渚€宕氬▎搴ｇ獥濞戞棁绮剧粣鍥晬鐏炴儳顣插ù鐘劥缁绘牠鏌岀仦鎯ь杹闁告柣鍔屾禒娑㈠触鐏炲墽澹夐柣銊ュ閳ユ粓宕欒箛瀣у亾?     */
    private void decayDamageBucket(LivingEntity target) {
        try {
            java.lang.reflect.Field field = damageBucketField(target.getClass());
            if (field == null) {
                return;
            }
            float bucket = field.getFloat(target);
            if (bucket <= 0.0F) {
                return;
            }
            float dps = 1.0F;
            java.lang.reflect.Method method = dpsCapMethod(target.getClass());
            if (method != null) {
                Object value = method.invoke(target);
                if (value instanceof Float floatValue && Float.isFinite(floatValue)) {
                    dps = floatValue;
                }
            }
            dps = Math.min(dps, 1.0E6F);
            float next = bucket - Math.max(0.01F, dps / 20.0F);
            field.setFloat(target, Math.max(0.0F, next));
        } catch (Exception ignored) {
        }
    }

    @Nullable
    private static java.lang.reflect.Field damageBucketField(Class<?> type) {
        if (DAMAGE_BUCKET_FIELDS.containsKey(type)) {
            return DAMAGE_BUCKET_FIELDS.get(type);
        }
        java.lang.reflect.Field found = null;
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                found = current.getDeclaredField("damageBucket");
                found.setAccessible(true);
                break;
            } catch (NoSuchFieldException exception) {
                current = current.getSuperclass();
            } catch (Exception exception) {
                break;
            }
        }
        DAMAGE_BUCKET_FIELDS.put(type, found);
        return found;
    }

    @Nullable
    private static java.lang.reflect.Method dpsCapMethod(Class<?> type) {
        if (DPS_CAP_METHODS.containsKey(type)) {
            return DPS_CAP_METHODS.get(type);
        }
        java.lang.reflect.Method found = null;
        Class<?> current = type;
        while (current != null && current != Object.class && found == null) {
            for (java.lang.reflect.Method candidate : current.getDeclaredMethods()) {
                if (candidate.getParameterCount() == 0 && candidate.getReturnType() == float.class
                        && (candidate.getName().equals("DpsCap") || candidate.getName().toLowerCase(java.util.Locale.ROOT).contains("dpscap"))) {
                    candidate.setAccessible(true);
                    found = candidate;
                    break;
                }
            }
            current = current.getSuperclass();
        }
        DPS_CAP_METHODS.put(type, found);
        return found;
    }

    private int reducedDamageTicks(LivingEntity target) {
        try {
            java.lang.reflect.Field field = reducedDamageField(target.getClass());
            return field == null ? -1 : field.getInt(target);
        } catch (Exception exception) {
            return -1;
        }
    }

    private void setReducedDamageTicks(LivingEntity target, int value) {
        try {
            java.lang.reflect.Field field = reducedDamageField(target.getClass());
            if (field != null) {
                field.setInt(target, Math.max(0, value));
            }
        } catch (Exception ignored) {
        }
    }

    @Nullable
    private static java.lang.reflect.Field reducedDamageField(Class<?> type) {
        if (REDUCED_DAMAGE_FIELDS.containsKey(type)) {
            return REDUCED_DAMAGE_FIELDS.get(type);
        }
        java.lang.reflect.Field found = null;
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                found = current.getDeclaredField("reducedDamageTicks");
                found.setAccessible(true);
                break;
            } catch (NoSuchFieldException exception) {
                for (java.lang.reflect.Field candidate : current.getDeclaredFields()) {
                    String name = candidate.getName().toLowerCase(java.util.Locale.ROOT);
                    if (candidate.getType() == int.class && (name.contains("reduc") || name.contains("damagetime"))) {
                        candidate.setAccessible(true);
                        found = candidate;
                        break;
                    }
                }
                if (found != null) {
                    break;
                }
                current = current.getSuperclass();
            } catch (Exception exception) {
                break;
            }
        }
        REDUCED_DAMAGE_FIELDS.put(type, found);
        return found;
    }

    private void invokeTickDeath(LivingEntity target) {
        try {
            java.lang.reflect.Method method = null;
            Class<?> current = target.getClass();
            while (current != null && current != Object.class && method == null) {
                for (java.lang.reflect.Method candidate : current.getDeclaredMethods()) {
                    if (candidate.getParameterCount() == 0
                            && (candidate.getName().equals("tickDeath") || candidate.getName().equals("m_6153_"))) {
                        method = candidate;
                        break;
                    }
                }
                current = current.getSuperclass();
            }
            if (method != null) {
                method.setAccessible(true);
                method.invoke(target);
            }
        } catch (Exception ignored) {
        }
    }

    // Loose modded drops emitted through the simulated entity's spawnAtLocation.
    private void captureTargetDrops(LivingEntity target, Runnable operation) {
        List<ItemEntity> captured = new ArrayList<>();
        Collection<ItemEntity> previous = target.captureDrops(captured);
        this.capturedTargetDrops = captured;
        try {
            operation.run();
        } finally {
            target.captureDrops(previous);
            this.capturedTargetDrops = null;
            if (!captured.isEmpty()) {
                this.collectDropsFromDeath(captured);
            }
        }
    }

    public boolean ownsSimulatedTarget(LivingEntity target) {
        return this.fakeTarget == target && this.level == target.level();
    }

    public void resumeTargetDropCapture(LivingEntity target) {
        // LivingEntity clears its own capture list before posting LivingDropsEvent.
        if (this.capturedTargetDrops != null && target.captureDrops() == null) {
            target.captureDrops(this.capturedTargetDrops);
        }
    }

    /** 闁活潿鍔忛鍥亹閺囩姵鐣遍柡鈧拠鎻掓瘖闁烩晛鐡ㄧ敮?hurt 闁稿娲ㄥú浼村冀閸パ呮澖濞达絾鎼槐鍗烆潰鐠佹娊顎楀☉鎾冲鐢偓闁解偓閻ｅ本鏆犻悗鍦仒缂嶅鎳涢鍥叐缂備焦鎸鹃悾濠氬Υ?*/
    private void performAttack(LivingEntity target) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        AttackRecord record = this.lastAttack;
        if (record == null) {
            return;
        }
        if (this.replayRecord != record) {
            this.replayRecord = record;
            this.replayAttacker = this.recreateAttacker(serverLevel, record);
            this.replayDirect = this.recreateDirect(serverLevel, record, this.replayAttacker);
        }
        this.attackCount++;
        DamageSource source = this.buildDamageSource(serverLevel, record, this.replayAttacker, this.replayDirect);
        this.lastAttackSource = source;

        if (this.fallbackDamage) {
            // 閻犙呭濠€鏉课熼敍鍕煁闁?PreSetHealthEvent闁挎稒姘ㄥú鍐触椤掆偓濞呮帗瀵煎涔?1% 闁哄牃鍋撳鍫嗗懏鏅搁柛娑滄閳ь剟妫跨换姘償閺囨碍绺洪悗鍦仺閳?
        float before = target.getHealth();
            float result = Math.max(0.0F, before - target.getMaxHealth() * 0.01F);
            target.setHealth(result);
            if (result <= 0.0F) {
                target.die(source);
            }
            // 濞ｅ洦绻傜花铏閵堝拋鍞哄☉鏃傚枑鐎垫粓寮ㄧ拠鎻掓瘖闂傚倹鎸冲▓褔骞愭担铏规暰闁汇垻鍠愰弲銉╂晬濮橆剚鍊辨慨婵勫劥椤斿洩銇愰弴鐐靛敤闁告垵妫寸槐婵囩┍濠靛洤鐦?fallbackDamage 濞?true闁?
        this.lastTargetHealth = target.getHealth();
            this.lastTargetHealthDrop = serverLevel.getGameTime();
            return;
        }

        target.invulnerableTime = 0;
        target.hurt(source, record.damage);
    }

    @Nullable
    private LivingEntity getOrSpawnTarget() {
        // Return the old instance even if it is dead/dying; otherwise it gets replaced before death handling.
        if (this.fakeTarget != null && !this.fakeTarget.isRemoved()) {
            return this.fakeTarget;
        }
        LivingEntity restored = this.restoreTarget();
        if (restored != null) {
            this.fakeTarget = restored;
            return restored;
        }
        this.fakeTarget = this.spawnTarget();
        return this.fakeTarget;
    }

    /** 濠电偛顕慨瀛橆殽閹间焦鍋ら柕濞垮労濞?NBT 闂佸搫顦弲婊堟晪闁汇埄鍨奸崑鍕煝閹惧灈鍋撻敐搴″季闁衡偓閵娾晜鐓曢悗锝庝簼瀹告繃绻涢煫顓炲祮鐎殿喕绮欏畷鑸殿槹鎼达綆妲卞┑鐐村灦閹稿摜绮旈弶鎴€挎い蹇撴噽閳绘棃鏌″搴′簼婵炲懏娲栭埥澶愬箼閸愩劌浼庣紓浣介哺瀹€鍛婁繆?*/
    private static boolean hasSimulationAttributes(LivingEntity entity) {
        return entity.getAttribute(Attributes.MAX_HEALTH) != null
                && entity.getAttribute(Attributes.ARMOR) != null
                && entity.getAttribute(Attributes.ARMOR_TOUGHNESS) != null;
    }

    @Nullable
    private LivingEntity restoreTarget() {
        if (this.fakeTargetData == null) {
            return null;
        }
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return null;
        }
        try {
            Entity entity = EntityType.create(this.fakeTargetData, serverLevel).orElse(null);
            if (entity instanceof LivingEntity living && living.getType() == this.getMobType()
                    && living.isAlive() && hasSimulationAttributes(living)) {
                this.configureTarget(living);
                return living;
            }
        } catch (Exception ignored) {
        }
        this.fakeTargetData = null;
        return null;
    }

    /** 闂備礁鎲＄敮妤冪矙閹寸姷纾介柟鎹愵嚙閻忚櫕绻濇繛鎯т壕缂備焦顨呴ˇ闈涚暦閻戣棄惟闁靛牆娲ㄩ幊鎰版⒑娴兼瑧鍒板┑鍌涙閹虫瑩骞嬮敃鈧悘铏節闂堟稓澧涢柣锝変憾閺屾稓鈧綆浜濆婵囩箾闊厼宓嗙€殿喕绮欏畷鑸殿槹鎼达絿宕跺┑鐐村灦閹稿摜绮旂€涙ɑ鍙忛柣鎰惈缁€?Level闂備焦瀵х粙鎴炵附閺冨倸绶ら柣鎰靛墰閳瑰秵绻濋棃娑氬婵?level 闁诲孩顔栭崰妤€煤濠婂牆鏋侀柕鍫濐槹閺咁剟鎮橀悙璺轰汗闁宠甯掗湁?hurt/die 闂佽崵濮嶉崟顐濠电姭鍋撻柨娑樺閸嬫捇宕烽鐐扮捕閻熸粍婢橀悧濠勨偓闈涖偢婵″爼宕熼鐘冲枦婵犳鍠楃换鍡涱敊婵犲喚娈介柟闂寸劍閻掑鏌￠崟顐ょ閻㈩垰妫濋弻?*/
    @Nullable
    private LivingEntity spawnTarget() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return null;
        }
        EntityType<?> type = this.getMobType();
        if (type == null) {
            return null;
        }
        Entity entity;
        try {
            entity = type.create(serverLevel);
        } catch (Exception exception) {
            return null;
        }
        if (!(entity instanceof LivingEntity target)) {
            return null;
        }
        if (!hasSimulationAttributes(target)) {
            return null;
        }
        this.configureTarget(target);
        return target;
    }

    private void configureTarget(LivingEntity target) {
        Vec3 pos = Vec3.atCenterOf(this.worldPosition).add(0.0D, 1.0D, 0.0D);
        target.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        target.setSilent(true);
        target.setNoGravity(true);
        target.invulnerableTime = 0;
        this.targetDeathHandled = false;
        this.targetDeathTicks = 0;
        this.fallbackLogged = false;
        this.attackCount = 0;
        if (target instanceof net.minecraft.world.entity.Mob mob) {
            mob.setNoAi(false);
            mob.setPersistenceRequired();
            mob.setTarget(null);
            mob.getNavigation().stop();
            mob.setAggressive(false);
            mob.goalSelector.removeAllGoals(goal -> true);
            mob.targetSelector.removeAllGoals(goal -> true);
        }
        target.getPersistentData().putBoolean("SoulCageFakeTarget", true);
        target.getPersistentData().putLong("SoulCageCagePos", this.worldPosition.asLong());
    }

    @Nullable
    private CompoundTag saveTargetData() {
        if (this.fakeTarget != null && this.fakeTarget.isAlive()) {
            try {
                CompoundTag tag = this.fakeTarget.saveWithoutId(new CompoundTag());
                ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(this.fakeTarget.getType());
                if (id != null) {
                    tag.putString("id", id.toString());
                }
                return tag;
            } catch (Exception ignored) {
            }
        }
        return this.fakeTarget == null ? this.fakeTargetData : null;
    }

    public void discardFakeTarget() {
        if (this.fakeTarget != null) {
            this.fakeTarget.discard();
        }
        this.fakeTarget = null;
        this.targetDeathHandled = false;
        this.targetDeathTicks = 0;
    }

    /** 闂傚倷鑳堕…鍫ヮ敄閸涱劶娲Ω閵夊啰鍎ょ€靛ジ寮堕幋婵嗘暏闂備焦鎮堕崕娲偂閸儱绀夐柕澶堝剭閻熸壋鏀﹂柟顖嗗啠鎷ゆ繝纰夌磿閸嬫盯宕愰崸妤€绠?LivingDropsEvent 闂備浇宕垫慨鎾敄閸涙潙鐤ù鍏兼綑閺嬩線鏌曢崼婵愭Ч闁哄拋鍓氶幈銊ヮ潨閸℃绠归柟顖滃枛濮婃椽鎮烽悧鍫熷創濡炪倧闄勬繛濠囩嵁閸℃稑围濠㈣泛顑呴崜顕€鏌ｆ惔銏⑩姇闁挎艾顭跨捄铏剐ч柡宀嬬節閸┾偓妞ゆ帒瀚粻姘舵煙濞堝灝鏋ゆい鏃€甯￠弻锝嗘償閵忊懇濮囬梺鎸庡哺閺屾稓鈧綆浜炴晥婵?*/
    /** 闂備胶顭堥鍛洪妸銉冪儤瀵奸弶鎴濆敤闂佹悶鍎洪悡鍫ュ礉閵夈儍鐟扳攦閹冣拤濠碉紕鍋涢崐鍧楀箖?LivingExperienceDropEvent 闂佽崵濮撮鍛村疮娴兼潙鏋侀柕鍫濐槹閺咁剚鎱ㄥΟ澶稿惈闁汇儱鎳庤灃闁绘灏€氫即鏌涘Ο鑽ゃ€掗柍褜鍓氱粙鎺楁晪濠电姭鍋撴い蹇撶墕濡﹢鏌ｉ悢鍝勵暭闁稿鍎靛娲箵閹烘梻鍔圭紓浣介哺缁诲牓骞冮幎钘夌厸濞撴艾娲ら弲娆撴⒑閸涘﹦鎳愰柛銊﹀▕瀹曟垿鏁愭径濠勵唶婵犮垼鍩栭崝鏍焊閿曗偓铻為柡澶嬪椤ユ粎鎲搁弶鎸庡枠濠?*/
    public void collectExperience(int amount) {
        if (amount > 0) {
            long total = (long) this.storedExperience + amount;
            this.storedExperience = (int) Math.min(Integer.MAX_VALUE, total);
            this.sync();
        }
    }

    public int getStoredExperience() {
        return this.storedExperience;
    }

    public void collectDropsFromDeath(Collection<ItemEntity> drops) {
        boolean changed = false;
        for (ItemEntity drop : drops) {
            ItemStack stack = drop.getItem();
            if (!stack.isEmpty()) {
                this.pendingOutput.add(stack.copy());
                changed = true;
            }
        }
        if (changed) {
            this.flushPendingOutput();
            this.sync();
        }
    }

    private void flushPendingOutput() {
        if (this.pendingOutput.isEmpty() || this.level == null) {
            return;
        }
        this.inserting = true;
        for (int i = 0; i < this.pendingOutput.size(); ) {
            ItemStack stack = this.pendingOutput.get(i);
            for (int slot = 0; slot < STORAGE_SLOTS && !stack.isEmpty(); slot++) {
                stack = this.inventory.insertItem(slot, stack, false);
            }
            if (stack.isEmpty()) {
                this.pendingOutput.remove(i);
            } else {
                this.pendingOutput.set(i, stack);
                i++;
            }
        }
        this.inserting = false;
        this.setChanged();
    }

    @Nullable
    private LivingEntity recreateAttacker(ServerLevel serverLevel, AttackRecord record) {
        try {
            if (record.player) {
                FakePlayer player = new FakePlayer(serverLevel, new GameProfile(record.attackerUUID, record.attackerName));
                player.setItemInHand(InteractionHand.MAIN_HAND, record.weapon.copy());
                player.setPos(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.0D, this.worldPosition.getZ() + 0.5D);
                return player;
            }
            if (record.attackerTag == null) {
                return null;
            }
            Entity entity = EntityType.create(record.attackerTag, serverLevel).orElse(null);
            if (entity instanceof LivingEntity living) {
                living.setPos(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.0D, this.worldPosition.getZ() + 0.5D);
                return living;
            }
            return null;
        } catch (Exception exception) {
            return null;
        }
    }

    @Nullable
    private Entity recreateDirect(ServerLevel serverLevel, AttackRecord record, @Nullable LivingEntity attacker) {
        if (record.directTag == null) {
            return null;
        }
        try {
            Entity entity = EntityType.create(record.directTag, serverLevel).orElse(null);
            if (entity != null) {
                entity.setPos(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.0D, this.worldPosition.getZ() + 0.5D);
            }
            return entity;
        } catch (Exception exception) {
            return null;
        }
    }

    private static final int BYPASS_ARMOR = 1;
    private static final int BYPASS_SHIELD = 2;
    private static final int BYPASS_INVULNERABILITY = 4;
    private static final int BYPASS_COOLDOWN = 8;
    private static final int BYPASS_EFFECTS = 16;
    private static final int BYPASS_RESISTANCE = 32;
    private static final int BYPASS_ENCHANTMENTS = 64;

    private static int bypassBit(net.minecraft.tags.TagKey<DamageType> tag) {
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR) {
            return BYPASS_ARMOR;
        }
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD) {
            return BYPASS_SHIELD;
        }
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) {
            return BYPASS_INVULNERABILITY;
        }
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN) {
            return BYPASS_COOLDOWN;
        }
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_EFFECTS) {
            return BYPASS_EFFECTS;
        }
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE) {
            return BYPASS_RESISTANCE;
        }
        if (tag == net.minecraft.tags.DamageTypeTags.BYPASSES_ENCHANTMENTS) {
            return BYPASS_ENCHANTMENTS;
        }
        return 0;
    }

    private static int bypassMask(DamageSource source) {
        int mask = 0;
        for (net.minecraft.tags.TagKey<DamageType> tag : List.of(
                net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR,
                net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD,
                net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY,
                net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN,
                net.minecraft.tags.DamageTypeTags.BYPASSES_EFFECTS,
                net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE,
                net.minecraft.tags.DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
            if (source.is(tag)) {
                mask |= bypassBit(tag);
            }
        }
        return mask;
    }

    private DamageSource buildDamageSource(ServerLevel serverLevel, AttackRecord record, @Nullable LivingEntity attacker, @Nullable Entity direct) {
        try {
            ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, record.damageType);
            Holder<DamageType> holder = serverLevel.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key).orElse(null);
            if (holder != null) {
                DamageSource base = new DamageSource(holder, direct, attacker);
                if (record.bypassMask == 0) {
                    return base;
                }
                return new DamageSource(holder, direct, attacker) {
                    @Override
                    public boolean is(net.minecraft.tags.TagKey<DamageType> tag) {
                        int bit = bypassBit(tag);
                        return (bit != 0 && (record.bypassMask & bit) != 0) || super.is(tag);
                    }
                };
            }
        } catch (Exception ignored) {
        }
        return serverLevel.damageSources().generic();
    }

    // ------------------------------------------------------------------
    // 闂傚倷娴囬妴鈧柛瀣崌閹綊宕堕妸銉хシ濠殿噯绲介敃顏堝箖鐟欏嫭濯撮悷娆忓閸戯紕绱?    // ------------------------------------------------------------------

    public void recordAttack(@Nullable DamageSource source, float amount, Entity attacker) {
        if (!(attacker instanceof LivingEntity living) || this.level == null) {
            return;
        }
        long time = this.level.getGameTime();
        boolean sameInteraction = this.lastAttack != null && this.lastAttack.gameTime == time
                && this.lastAttack.attackerUUID.equals(living.getUUID());
        if (source == null && sameInteraction) {
            return;
        }
        if (this.lastAttack != null && !(sameInteraction && this.lastAttackProvisional)) {
            this.attackHistory.add(0, this.lastAttack.forHistory());
        }
        this.lastAttackProvisional = source == null;
        CompoundTag attackerTag;
        try {
            attackerTag = living.saveWithoutId(new CompoundTag());
            if (living instanceof Player) {
                attackerTag.remove("Inventory");
                attackerTag.remove("EnderItems");
                attackerTag.remove("RootVehicle");
                attackerTag.remove("recipeBook");
            }
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
            if (id != null) {
                attackerTag.putString("id", id.toString());
            }
        } catch (Exception exception) {
            attackerTag = null;
        }
        CompoundTag directTag = null;
        Entity direct = source == null ? null : source.getDirectEntity();
        if (direct != null && direct != living) {
            try {
                directTag = direct.saveWithoutId(new CompoundTag());
                ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType());
                if (id != null) {
                    directTag.putString("id", id.toString());
                }
            } catch (Exception ignored) {
            }
        }
        ResourceLocation damageType = ResourceLocation.fromNamespaceAndPath("minecraft", "generic");
        int bypassMask = 0;
        if (source != null) {
            try {
                var optional = source.typeHolder().unwrapKey();
                if (optional.isPresent()) {
                    damageType = optional.get().location();
                }
            } catch (Exception ignored) {
            }
            bypassMask = bypassMask(source);
        }

        List<String> effects = new ArrayList<>();
        for (MobEffectInstance effect : living.getActiveEffects()) {
            ResourceLocation effectId = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
            if (effectId != null) {
                effects.add(effectId + ":" + (effect.getAmplifier() + 1));
            }
        }

        this.lastAttack = new AttackRecord(
                living.getName().getString(),
                BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()),
                living instanceof Player,
                living.getUUID(),
                Math.max(0.1F, amount),
                time,
                effects,
                living.getMainHandItem().copy(),
                attackerTag,
                directTag,
                damageType,
                bypassMask
        );
        this.trimAttackHistory();
        this.sync();
    }

    /** 闂傚倷绀侀幉锟犳偡閿旂晫绠惧┑鐘叉搐閺嬩焦銇勯幘璺烘灁妞も晜鐓￠弻鏇㈠醇濠靛棭浼€闂傚倸顦粔鍓佹閹烘垟妲堟慨妤€妫欏暩缂傚倷鐒﹂〃鍛此囬幍顔剧焿鐎广儱鐗滃Σ楣冩⒑鏉炴壆鍔嶉柟姝屽吹閳ь剟娼ч妶鍛婁繆閸洖妞藉ù锝呮啞閺嗩垶姊绘担鍦菇闁告柨鐬奸埀顒佸嚬閸欏啫顕ｉ锝冨亝闁告劑鍔庨ˇ鈺傜箾閺夋垵鎮戦柣鐔濆懐鐜绘俊銈呮噺閻撶喐銇勯顐㈠濠碘€茬矙閺屸剝绗熼埀顒傜不閺嵮呮殾婵炲棙鎸搁崣濠囩叓閸パ嶅伐濞存粓绠栭弻娑樷槈閸楃偞鐏嶉梺鍝勬閸楁娊寮诲☉銏犵闁挎繂楠稿▓顓熺節濞堝灝鏋涚紒缁樺灴楠炲繘宕ㄩ褏鍙嗛梺閫炲苯澧伴柟宄扮秺閹垽鎮℃惔锝庢Н婵犵數濮撮敃銈夊疮閻楀牏鈹嶉柛婵嗗▕閸︻厾绠旈柛婵嗗閸嬫捇寮撮姀鈺傛櫓婵犵數濮寸€氼厽鍒婃總鍛婄厸濠㈣泛瀛╃涵鍓佺磼婢跺﹥鍋ラ柡?*/
    public void recordInteraction(LivingEntity attacker) {
        float fallback = Math.max(0.5F, (float) attributeValue(attacker, Attributes.ATTACK_DAMAGE));
        this.recordAttack(null, fallback, attacker);
    }

    public void clearRecords() {
        this.lastAttack = null;
        this.attackHistory.clear();
        this.sync();
    }

    // ------------------------------------------------------------------
    // 闂傚倸鍊搁崐鎼佹偋閹邦兘鏋栨繛鎴欏灪閸嬨倖绻涢崱妯虹亶闁稿鎹囧畷鐑筋敇閻愭壆閽电紓?    // ------------------------------------------------------------------

    public void setSpawnDummy(boolean value) {
        this.spawnDummy = value;
        if (value) {
            this.ensureDummy();
        } else {
            this.despawnDummy();
        }
        this.sync();
    }

    private void ensureDummy() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        TargetDummyEntity existing = this.findDummy();
        if (existing != null) {
            existing.setCagePos(this.worldPosition);
            this.dummyUUID = existing.getUUID();
            return;
        }
        TargetDummyEntity dummy = ModEntities.TARGET_DUMMY.get().create(serverLevel);
        if (dummy == null) {
            return;
        }
        Vec3 pos = Vec3.atBottomCenterOf(this.worldPosition.above());
        dummy.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        dummy.setCagePos(this.worldPosition);
        serverLevel.addFreshEntity(dummy);
        this.dummyUUID = dummy.getUUID();
    }

    public void despawnDummy() {
        TargetDummyEntity dummy = this.findDummy();
        if (dummy != null) {
            dummy.discard();
        }
        this.dummyUUID = null;
    }

    @Nullable
    private TargetDummyEntity findDummy() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return null;
        }
        if (this.dummyUUID != null) {
            Entity entity = serverLevel.getEntity(this.dummyUUID);
            if (entity instanceof TargetDummyEntity dummy && !dummy.isRemoved()) {
                return dummy;
            }
        }
        List<TargetDummyEntity> found = serverLevel.getEntitiesOfClass(TargetDummyEntity.class,
                new AABB(this.worldPosition).inflate(2.0D),
                dummy -> this.worldPosition.equals(dummy.getCagePos()));
        if (found.isEmpty()) {
            return null;
        }
        TargetDummyEntity dummy = found.get(0);
        this.dummyUUID = dummy.getUUID();
        return dummy;
    }

    // ------------------------------------------------------------------
    // GUI 闂傚倷鑳堕幊鎾绘倶濠靛牏鐭撶€规洖娲ㄧ粈?    // ------------------------------------------------------------------

    public void handleAction(Player player, int action, int value) {
        switch (action) {
            case 0 -> this.setSpawnDummy(!this.spawnDummy);
            case 1 -> {
                if (value != -5 && value != 5) {
                    return;
                }
                int min = ModServerConfig.getSoulCageMinAttackInterval();
                int max = Math.max(min, ModServerConfig.getSoulCageMaxAttackInterval());
                this.attackInterval = (int) Mth.clamp((long) this.getInterval() + value, min, max);
                this.sync();
            }
            case 2 -> this.clearRecords();
            case 3 -> {
                if (this.storedExperience > 0 && player != null) {
                    player.giveExperiencePoints(this.storedExperience);
                    this.storedExperience = 0;
                    this.sync();
                }
            }
            case 4 -> this.setRunning(!this.running);
            default -> {
            }
        }
    }

    private void onInventoryChanged(int slot) {
        if (this.loading || this.inserting) {
            return;
        }
        if (slot == SOUL_SLOT || slot == MOB_SLOT) {
            this.paidWorkTicks = 0;
        }
        if (slot == MOB_SLOT) {
            this.cachedMobId = null;
            this.cachedMobType = null;
            this.cachedProbe = null;
            this.discardFakeTarget();
            this.fakeTargetData = null;
            this.attackCooldown = 0;
            this.previewDirty = true;
            this.refreshPreviewDrops();
        }
        this.sync();
    }

    private void refreshPreviewDrops() {
        if (!(this.level instanceof ServerLevel serverLevel) || !this.previewDirty) {
            return;
        }
        this.previewDirty = false;
        this.previewDrops.clear();
        LivingEntity probe = this.getMobProbe();
        if (probe == null) {
            return;
        }
        LootTable table = serverLevel.getServer().reloadableRegistries().getLootTable(probe.getLootTable());
        if (table == LootTable.EMPTY) {
            return;
        }
        FakePlayer player = new FakePlayer(serverLevel, PREVIEW_PLAYER);
        player.setPos(probe.getX(), probe.getY(), probe.getZ());
        RandomSource random = RandomSource.create(31L * this.worldPosition.asLong()
                + probe.getType().hashCode());
        List<ItemStack> ordinaryDrops = this.samplePreviewDrops(table, probe,
                serverLevel.damageSources().generic(), null, random);
        List<ItemStack> playerDrops = this.samplePreviewDrops(table, probe,
                serverLevel.damageSources().playerAttack(player), player, random);
        // Alternate the two samples so player-kill drops are not crowded out.
        for (int i = 0; i < Math.max(ordinaryDrops.size(), playerDrops.size())
                && this.previewDrops.size() < PREVIEW_DROP_LIMIT; i++) {
            if (i < ordinaryDrops.size()) {
                addPreviewItem(this.previewDrops, ordinaryDrops.get(i));
            }
            if (i < playerDrops.size()) {
                addPreviewItem(this.previewDrops, playerDrops.get(i));
            }
        }
    }

    private List<ItemStack> samplePreviewDrops(LootTable table, LivingEntity probe, DamageSource source,
                                               @Nullable Player player, RandomSource random) {
        List<ItemStack> sample = new ArrayList<>();
        try {
            LootParams.Builder builder = new LootParams.Builder((ServerLevel) probe.level())
                    .withParameter(LootContextParams.THIS_ENTITY, probe)
                    .withParameter(LootContextParams.ORIGIN, probe.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity())
                    .withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);
            LootParams params = builder.create(LootContextParamSets.ENTITY);
            for (int i = 0; i < PREVIEW_ROLLS; i++) {
                for (ItemStack stack : table.getRandomItems(params, random)) {
                    addPreviewItem(sample, stack);
                }
            }
        } catch (Exception exception) {
            net.v_black_cat.goetydelight.GoetyDelight.LOGGER.debug(
                    "Could not sample Soul Cage loot for {}", probe.getType(), exception);
        }
        return sample;
    }

    private static void addPreviewItem(List<ItemStack> sample, ItemStack stack) {
        if (sample.size() < PREVIEW_DROP_LIMIT && !stack.isEmpty()
                && sample.stream().noneMatch(existing -> ItemStack.isSameItemSameComponents(existing, stack))) {
            sample.add(stack.copyWithCount(1));
        }
    }

    public void dropAllContents() {
        this.discardFakeTarget();
        this.fakeTargetData = null;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = this.inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D, stack);
                this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        for (ItemStack stack : this.pendingOutput) {
            Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D, stack);
        }
        this.pendingOutput.clear();
        // 方块被破坏时把笼内积攒的经验也吐出来，而不是跟着方块一起消失。
        this.dropStoredExperience();
    }

    private void dropStoredExperience() {
        if (this.storedExperience <= 0 || !(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        ExperienceOrb.award(serverLevel, Vec3.atCenterOf(this.worldPosition), this.storedExperience);
        this.storedExperience = 0;
    }

    // ------------------------------------------------------------------
    // 闂傚倷鑳堕崢褔鎮块崶顬盯宕熼浣稿伎?    // ------------------------------------------------------------------

    public AABB getRenderBoundingBox() {
        // 整个笼子改由 BER 绘制，盖子上浮后最高到 1.7 格，target 面板还会伸出方块外，
        // 用默认的 1x1x1 包围盒会在贴边时被视锥裁掉。
        return new AABB(this.worldPosition).inflate(2.0D).expandTowards(0.0D, 2.0D, 0.0D);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    // ------------------------------------------------------------------
    // 闂傚倷绀侀幉锟犳嚌妤ｅ啫瀚夋い鎺戝閺?/ NBT
    // ------------------------------------------------------------------

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public void syncToClient() {
        this.sync();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        this.writeData(tag, registries, false);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        this.loadAdditional(tag, registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        if (packet.getTag() != null) {
            this.loadAdditional(packet.getTag(), registries);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.writeData(tag, registries, true);
    }

    private void writeData(CompoundTag tag, HolderLookup.Provider registries, boolean full) {
        tag.put(TAG_INVENTORY, this.inventory.serializeNBT(registries));
        ListTag pending = new ListTag();
        for (ItemStack stack : this.pendingOutput) {
            pending.add(stack.save(registries));
        }
        tag.put(TAG_PENDING, pending);
        ListTag preview = new ListTag();
        for (ItemStack stack : this.previewDrops) {
            preview.add(stack.save(registries));
        }
        tag.put(TAG_PREVIEW, preview);
        if (this.lastAttack != null) {
            tag.put(TAG_LAST_ATTACK, full ? this.lastAttack.save(registries) : this.lastAttack.saveClient(registries));
        }
        ListTag history = new ListTag();
        for (AttackRecord record : this.attackHistory) {
            history.add(record.saveClient(registries));
        }
        tag.put(TAG_ATTACK_HISTORY, history);
        tag.putBoolean(TAG_SPAWN_DUMMY, this.spawnDummy);
        tag.putBoolean(TAG_RUNNING, this.running);
        tag.putInt(TAG_INTERVAL, this.getInterval());
        tag.putInt(TAG_COOLDOWN, this.attackCooldown);
        CompoundTag targetTag = full ? this.saveTargetData() : null;
        if (targetTag != null) {
            tag.put(TAG_FAKE_TARGET_DATA, targetTag);
        }
        tag.putInt(TAG_EXPERIENCE, this.storedExperience);
        tag.putInt(TAG_PAID_WORK_TICKS, this.paidWorkTicks);
        tag.putBoolean(TAG_SHUA_RAISED, this.shuaRaised);
        tag.putLong(TAG_SHUA_ANIM_START, this.shuaAnimStart);
        if (this.dummyUUID != null) {
            tag.putUUID(TAG_DUMMY_UUID, this.dummyUUID);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        this.loading = true;
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_INVENTORY)) {
            this.inventory.deserializeNBT(registries, tag.getCompound(TAG_INVENTORY));
        }
        this.pendingOutput.clear();
        ListTag pending = tag.getList(TAG_PENDING, Tag.TAG_COMPOUND);
        for (int i = 0; i < pending.size(); i++) {
            ItemStack.parse(registries, pending.getCompound(i)).ifPresent(this.pendingOutput::add);
        }
        this.lastAttack = tag.contains(TAG_LAST_ATTACK, Tag.TAG_COMPOUND)
                ? AttackRecord.load(tag.getCompound(TAG_LAST_ATTACK), registries)
                : null;
        this.attackHistory.clear();
        ListTag history = tag.getList(TAG_ATTACK_HISTORY, Tag.TAG_COMPOUND);
        for (int i = 0; this.lastAttack != null && i < Math.min(history.size(), MAX_STORED_RECORDS - 1); i++) {
            this.attackHistory.add(AttackRecord.load(history.getCompound(i), registries).forHistory());
        }
        this.lastAttackProvisional = false;
        this.previewDirty = true;
        this.previewDrops.clear();
        ListTag preview = tag.getList(TAG_PREVIEW, Tag.TAG_COMPOUND);
        for (int i = 0; i < preview.size(); i++) {
            ItemStack.parse(registries, preview.getCompound(i)).ifPresent(this.previewDrops::add);
        }
        this.spawnDummy = tag.getBoolean(TAG_SPAWN_DUMMY);
        this.running = tag.getBoolean(TAG_RUNNING);
        this.attackInterval = tag.contains(TAG_INTERVAL) ? tag.getInt(TAG_INTERVAL) : ModServerConfig.getSoulCageDefaultAttackInterval();
        this.attackCooldown = tag.getInt(TAG_COOLDOWN);
        this.fakeTargetData = tag.contains(TAG_FAKE_TARGET_DATA, Tag.TAG_COMPOUND)
                ? tag.getCompound(TAG_FAKE_TARGET_DATA).copy()
                : null;
        this.fakeTarget = null;
        this.storedExperience = tag.getInt(TAG_EXPERIENCE);
        this.paidWorkTicks = Mth.clamp(tag.getInt(TAG_PAID_WORK_TICKS), 0, PAID_WORK_TICKS - 1);
        this.shuaRaised = tag.getBoolean(TAG_SHUA_RAISED);
        this.shuaAnimStart = tag.getLong(TAG_SHUA_ANIM_START);
        this.dummyUUID = tag.hasUUID(TAG_DUMMY_UUID) ? tag.getUUID(TAG_DUMMY_UUID) : null;
        this.loading = false;
    }

    // ------------------------------------------------------------------
    // MenuProvider / ContainerData
    // ------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.goetydelight.soul_cage");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (this.previewDirty) {
            this.refreshPreviewDrops();
            this.sync();
        }
        return new SoulCageMenu(containerId, playerInventory, this);
    }

    @Override
    public int get(int index) {
        try {
            return switch (index) {
            case 0 -> this.canWork() ? 1 : 0;
            case 1 -> this.getSoulsStored();
            case 2 -> this.getInterval();
            case 3 -> this.fakeTarget != null && this.fakeTarget.isAlive()
                    ? Math.round(this.fakeTarget.getHealth())
                    : this.getMobMaxHealth();
            case 4 -> this.getMobMaxHealth();
            case 5 -> this.isBossTarget() ? 1 : 0;
            case 6 -> Math.round(this.getMobAttackDamage() * 10.0F);
            case 7 -> Math.round(this.getMobArmor());
            case 8 -> Math.round(this.getMobToughness() * 10.0F);
            case 9 -> this.getMobType() != null ? 1 : 0;
            case 10 -> this.spawnDummy ? 1 : 0;
            case 11 -> this.lastAttack != null ? 1 + this.attackHistory.size() : 0;
            case 12 -> this.hasSoulPayment() ? 1 : 0;
            default -> 0;
            };
        } catch (Exception ignored) {
            return 0;
        }
    }

    @Override
    public void set(int index, int value) {
    }

    @Override
    public int getCount() {
        return DATA_COUNT;
    }

    // ------------------------------------------------------------------
    // 闂傚倷娴囬妴鈧柛瀣崌閹綊宕堕妸銉хシ濠殿噯绲介敃顏堟偂椤愶箑鐐婇悹楦挎〃缁ㄤ粙姊?    // ------------------------------------------------------------------

    public static final class AttackRecord {
        public final String attackerName;
        public final ResourceLocation attackerType;
        public final boolean player;
        public final UUID attackerUUID;
        public final float damage;
        public final long gameTime;
        public final List<String> effects;
        public final ItemStack weapon;
        @Nullable
        public final CompoundTag attackerTag;
        @Nullable
        public final CompoundTag directTag;
        public final ResourceLocation damageType;
        public final int bypassMask;

        public AttackRecord(String attackerName, ResourceLocation attackerType, boolean player, UUID attackerUUID,
                            float damage, long gameTime, List<String> effects, ItemStack weapon,
                            @Nullable CompoundTag attackerTag, @Nullable CompoundTag directTag, ResourceLocation damageType,
                            int bypassMask) {
            this.attackerName = attackerName;
            this.attackerType = attackerType;
            this.player = player;
            this.attackerUUID = attackerUUID;
            this.damage = damage;
            this.gameTime = gameTime;
            this.effects = effects;
            this.weapon = weapon;
            this.attackerTag = attackerTag;
            this.directTag = directTag;
            this.damageType = damageType;
            this.bypassMask = bypassMask;
        }

        private AttackRecord forHistory() {
            return new AttackRecord(this.attackerName, this.attackerType, this.player, this.attackerUUID, this.damage,
                    this.gameTime, this.effects, this.weapon, null, null, this.damageType, this.bypassMask);
        }

        public CompoundTag save(HolderLookup.Provider registries) {
            return this.write(true, registries);
        }

        public CompoundTag saveClient(HolderLookup.Provider registries) {
            return this.write(false, registries);
        }

        private CompoundTag write(boolean full, HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.putString("Name", this.attackerName);
            tag.putString("Type", this.attackerType == null ? "minecraft:pig" : this.attackerType.toString());
            tag.putBoolean("Player", this.player);
            tag.putUUID("AttackerUUID", this.attackerUUID);
            tag.putFloat("Damage", this.damage);
            tag.putLong("Time", this.gameTime);
            tag.putString("DamageType", this.damageType.toString());
            tag.putInt("BypassMask", this.bypassMask);
            if (!this.weapon.isEmpty()) {
                tag.put("Weapon", this.weapon.save(registries));
            }
            ListTag effectList = new ListTag();
            for (String effect : this.effects) {
                CompoundTag effectTag = new CompoundTag();
                effectTag.putString("Id", effect);
                effectList.add(effectTag);
            }
            tag.put("Effects", effectList);
            if (full && this.attackerTag != null) {
                tag.put("AttackerTag", this.attackerTag);
            }
            if (full && this.directTag != null) {
                tag.put("DirectTag", this.directTag);
            }
            return tag;
        }

        public static AttackRecord load(CompoundTag tag, HolderLookup.Provider registries) {
            ResourceLocation type = ResourceLocation.tryParse(tag.getString("Type"));
            ResourceLocation damageType = ResourceLocation.tryParse(tag.getString("DamageType"));
            List<String> effects = new ArrayList<>();
            ListTag effectList = tag.getList("Effects", Tag.TAG_COMPOUND);
            for (int i = 0; i < effectList.size(); i++) {
                effects.add(effectList.getCompound(i).getString("Id"));
            }
            UUID uuid = tag.hasUUID("AttackerUUID") ? tag.getUUID("AttackerUUID") : UUID.randomUUID();
            return new AttackRecord(
                    tag.getString("Name"),
                    type == null ? ResourceLocation.fromNamespaceAndPath("minecraft", "pig") : type,
                    tag.getBoolean("Player"),
                    uuid,
                    tag.getFloat("Damage"),
                    tag.getLong("Time"),
                    effects,
                    tag.contains("Weapon", Tag.TAG_COMPOUND)
                            ? ItemStack.parse(registries, tag.getCompound("Weapon")).orElse(ItemStack.EMPTY)
                            : ItemStack.EMPTY,
                    tag.contains("AttackerTag", Tag.TAG_COMPOUND) ? tag.getCompound("AttackerTag") : null,
                    tag.contains("DirectTag", Tag.TAG_COMPOUND) ? tag.getCompound("DirectTag") : null,
                    damageType == null ? ResourceLocation.fromNamespaceAndPath("minecraft", "generic") : damageType,
                    tag.getInt("BypassMask")
            );
        }
    }
}
