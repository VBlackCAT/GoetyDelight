package net.v_black_cat.goetydelight.item.food;

import com.Polarice3.Goety.common.blocks.entities.RitualBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.v_black_cat.goetydelight.init.ModItems;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

import static com.Polarice3.Goety.api.ritual.RitualType.getRitualType;
import static net.v_black_cat.goetydelight.GoetyDelight.MODID;
import static net.v_black_cat.goetydelight.init.ModServerConfig.*;
import static net.v_black_cat.goetydelight.util.RitualUtil.getItemsOnPedestals;
import vectorwing.farmersdelight.common.item.ConsumableItem;

public class MetamorphicScentGrassItem extends ConsumableItem {
    private static final String TAG_STORED_ID = "StoredId";
    private static final String TAG_STORED_COUNT = "StoredCount";

    public MetamorphicScentGrassItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ItemStack stored = getMetamorphicItem(stack, RegistryAccess.EMPTY);
        return stored.isEmpty() ? super.getName(stack) : stored.getHoverName();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        ItemStack stored = getMetamorphicItem(stack, context.registries());
        if (stored.isEmpty()) {
            return;
        }

        tooltip.add(Component.translatable("item.goetydelight.metamorphic_scent_grass.metamorphic_item")
                .append(": ")
                .append(stored.getHoverName())
                .withStyle(ChatFormatting.GRAY));

        // 显示「按倍率换算后」的真实效果，而不是被幻化食物的原始效果。
        // 若这里直接复用被幻化食物的 FoodProperties，FD 的 tooltip 会显示原始时长/等级，
        // 与实际吃下去的效果不一致。
        FoodProperties storedFood = stored.getFoodProperties(null);
        if (storedFood == null || storedFood.effects().isEmpty()) {
            return;
        }

        double durationMul = getMetamorphicScentGrassDurationMultiplier();
        double amplifierMul = getMetamorphicScentGrassAmplifierMultiplier();
        float tickRate = context.tickRate();

        for (FoodProperties.PossibleEffect possible : storedFood.effects()) {
            MobEffectInstance original = possible.effect();
            if (original == null) {
                continue;
            }
            MobEffectInstance scaled = scaleEffect(original, durationMul, amplifierMul);
            if (scaled == null) {
                continue;
            }
            MutableComponent name;
            if (scaled.getAmplifier() > 0) {
                name = Component.translatable("potion.withAmplifier",
                        Component.translatable(scaled.getDescriptionId()),
                        Component.translatable("enchantment.level." + (scaled.getAmplifier() + 1)));
            } else {
                name = Component.translatable(scaled.getDescriptionId());
            }
            tooltip.add(name.append(" ")
                    .append(MobEffectUtil.formatDuration(scaled, 1.0F, tickRate))
                    .withStyle(ChatFormatting.BLUE));
        }
    }

    /**
     * 按幻味草的配置倍率缩放一个效果。
     * 时长 {@code orig * durationMul}，等级 {@code max(0, (origAmp + 1) * ampMul - 1)}。
     *
     * @return 缩放后时长 <= 0 时返回 null（该效果不会生效）
     */
    public static @Nullable MobEffectInstance scaleEffect(MobEffectInstance original,
                                                        double durationMul, double amplifierMul) {
        int newDuration = (int) (original.getDuration() * durationMul);
        if (newDuration <= 0) {
            return null;
        }
        int newAmplifier = Math.max(0, (int) ((original.getAmplifier() + 1) * amplifierMul) - 1);
        return new MobEffectInstance(original.getEffect(), newDuration, newAmplifier);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasMetamorphicItem(stack) || super.isFoil(stack);
    }

    /**
     * 幻味草的食用逻辑。
     *
     * <p>必须自己接管，不能只写 {@code affectConsumer}：
     * <ul>
     *   <li>吃掉的是「草」，不是被幻化的食物 —— 不能让 FD 基类按被幻化食物去消耗/返还；</li>
     *   <li>营养取自幻味草<b>自身</b>的食物属性，效果才来自被幻化食物（并按倍率缩放）；</li>
     *   <li>顺序与 1.20.1 一致：先结算营养，再施加效果。</li>
     * </ul>
     */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        // 1) 营养：用幻味草自身的属性（super.getFoodProperties 会绕过本类，直接取物品自身的 food）
        FoodProperties grassFood = super.getFoodProperties(stack, livingEntity);
        if (grassFood != null) {
            livingEntity.eat(level, stack, grassFood);
        } else {
            stack.shrink(1);
        }

        // 2) 效果：复制被幻化食物的效果并按倍率缩放
        if (!level.isClientSide && !stack.isEmpty()) {
            ItemStack stored = getMetamorphicItem(stack, level.registryAccess());
            if (!stored.isEmpty()) {
                FoodProperties food = stored.getFoodProperties(livingEntity);
                if (food != null) {
                    double durationMul = getMetamorphicScentGrassDurationMultiplier();
                    double amplifierMul = getMetamorphicScentGrassAmplifierMultiplier();
                    if (durationMul > 0.0D && amplifierMul > 0.0D) {
                        for (FoodProperties.PossibleEffect possible : food.effects()) {
                            MobEffectInstance original = possible.effect();
                            if (original == null || level.random.nextFloat() >= possible.probability()) {
                                continue;
                            }
                            MobEffectInstance scaled = scaleEffect(original, durationMul, amplifierMul);
                            if (scaled != null) {
                                livingEntity.addEffect(scaled);
                            }
                        }
                    }
                }
            }
        }

        return stack;
    }

    //存储/读取
    public static ItemStack getMetamorphicItem(ItemStack grassStack, HolderLookup.Provider provider) {
        if (grassStack.getItem() instanceof MetamorphicScentGrassItem) {
            CustomData data = grassStack.get(DataComponents.CUSTOM_DATA);
            if (data != null) {
                CompoundTag tag = data.getUnsafe();
                if (tag.contains(TAG_STORED_ID)) {
                    String id = tag.getString(TAG_STORED_ID);
                    int count = tag.getInt(TAG_STORED_COUNT);
                    ResourceLocation loc = ResourceLocation.parse(id);
                    Item item = BuiltInRegistries.ITEM.getOptional(loc).orElse(null);
                    if (item != null && count > 0) {
                        return new ItemStack(item, count);
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Deprecated
    public static ItemStack getMetamorphicItem(ItemStack grassStack) {
        return getMetamorphicItem(grassStack, RegistryAccess.EMPTY);
    }

    public static void setMetamorphicItem(ItemStack grassStack, ItemStack itemToStore, HolderLookup.Provider provider) {
        if (grassStack.getItem() instanceof MetamorphicScentGrassItem) {
            if (itemToStore.isEmpty()) {
                grassStack.remove(DataComponents.CUSTOM_DATA);
            } else {
                CompoundTag tag = new CompoundTag();
                ResourceLocation regName = BuiltInRegistries.ITEM.getKey(itemToStore.getItem());
                tag.putString(TAG_STORED_ID, regName.toString());
                tag.putInt(TAG_STORED_COUNT, itemToStore.getCount());
                grassStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
        }
    }

    @Deprecated
    public static void setMetamorphicItem(ItemStack grassStack, ItemStack itemToStore) {
        setMetamorphicItem(grassStack, itemToStore, RegistryAccess.EMPTY);
    }

    public static boolean hasMetamorphicItem(ItemStack grassStack) {
        if (grassStack.getItem() instanceof MetamorphicScentGrassItem) {
            CustomData data = grassStack.get(DataComponents.CUSTOM_DATA);
            return data != null && data.getUnsafe().contains(TAG_STORED_ID);
        }
        return false;
    }

    public static void clearMetamorphicItem(ItemStack grassStack) {
        if (grassStack.getItem() instanceof MetamorphicScentGrassItem) {
            grassStack.remove(DataComponents.CUSTOM_DATA);
        }
    }

    public static ItemStack MetamorphicScentGrassRenderItem(ItemStack grassStack) {
        if (grassStack.getItem() instanceof MetamorphicScentGrassItem) {
            ItemStack stored = getMetamorphicItem(grassStack);
            if (!stored.isEmpty()) return stored;
        }
        return grassStack;
    }

    //仪式配方
    public static RitualRecipe metamorphicScentGrassAndFruitReciper(Level world, BlockPos pos,
                                                                    Player player,
                                                                    ItemStack activationItem,
                                                                    RitualRecipe ritualRecipe) {
        if (ritualRecipe != null) return ritualRecipe;
        if (activationItem.getFoodProperties(player) == null) return null;

        List<ItemStack> itemsOnPedestals = getItemsOnPedestals(world, pos);
        if (itemsOnPedestals.size() != 12) return null;

        boolean isGrassRecipe = itemsOnPedestals.stream()
                .allMatch(itemStack -> itemStack.getItem() instanceof MetamorphicScentGrassItem);
        boolean isFruitRecipe = !isGrassRecipe && itemsOnPedestals.stream()
                .allMatch(itemStack -> itemStack.getItem().equals(ModItems.METAMORPHIC_SCENT_FRUIT.get()));

        if (!isGrassRecipe && !isFruitRecipe) return null;

        String craftType = "culinary";
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof RitualBlockEntity ritualBE)) return null;
        if (!getRitualType(craftType).getRequirement(ritualBE, player, pos, world)) return null;

        ResourceLocation recipeId = ResourceLocation.parse("goetydelight:metamorphic_scent_grass_ritual");
        NonNullList<Ingredient> ingredients = NonNullList.create();
        for (int i = 0; i < 12; i++) {
            ingredients.add(Ingredient.of(itemsOnPedestals.get(i)));
        }
        Ingredient activItem = Ingredient.of(new ItemStack(activationItem.getItem()));

        ItemStack resultStack;
        if (isGrassRecipe) {
            Set<Item> blacklist = getMetamorphicScentGrassCopyBlacklist();
            if (blacklist.contains(activationItem.getItem())) return null;
            int count = Math.max(1, getMetamorphicScentGrassCopyCount());
            resultStack = new ItemStack(ModItems.METAMORPHIC_SCENT_GRASS.get(), count);
            setMetamorphicItem(resultStack, activationItem.copyWithCount(1), world.registryAccess());
        } else {
            Set<Item> blacklist = getMetamorphicScentFruitCopyBlacklist();
            if (blacklist.contains(activationItem.getItem())) return null;
            resultStack = activationItem.copyWithCount(getMetamorphicScentFruitCopyCount());
        }

        int soulCost = 0;
        FoodProperties food = activationItem.getFoodProperties(player);
        if (food != null) {
            soulCost = 2 * (food.nutrition() + (int) (food.saturation() * food.nutrition()));
        }

        return new RitualRecipe(
                recipeId,
                "goetydelight",
                craftType,
                ResourceLocation.parse("goety:craft"),
                resultStack,
                null, null,
                activItem,
                ingredients,
                3, -1, soulCost,
                null, "", null, "", null, "", null,
                0,
                "floral"
        );
    }
}
