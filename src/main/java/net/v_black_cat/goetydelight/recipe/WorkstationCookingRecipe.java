package net.v_black_cat.goetydelight.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.init.ModRecipeSerializers;
import net.v_black_cat.goetydelight.init.ModRecipeTypes;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 带工作方块限制的农夫乐事锅配方。
 * <p>
 * 普通农夫乐事锅配方没有“必须由哪个锅烹饪”的概念；这里通过自定义配方类型承载
 * {@code workstation} 字段，让诅咒金属锅/亡灵注入锅在匹配配方时自行校验方块。
 */
public class WorkstationCookingRecipe extends CookingPotRecipe {

    public static final String WORKSTATION = "workstation";
    public static final String SOUL_COST = "soulCost";

    public static final ResourceLocation CURSED_INGOT_POT =
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "cursed_ingot_pot");
    public static final ResourceLocation APOCALYPTIUM_COOKING_POT =
            ResourceLocation.fromNamespaceAndPath(GoetyDelight.MODID, "apocalyptium_cooking_pot");

    private final ResourceLocation workstation;
    private final int soulCost;
    /** 原始产物栈，仅用于编解码；避免依赖需要 HolderLookup.Provider 的 getResultItem。 */
    private final ItemStack resultStack;

    public WorkstationCookingRecipe(String group, @Nullable CookingPotRecipeBookTab tab,
                                    NonNullList<Ingredient> inputItems,
                                    ItemStack output, ItemStack container,
                                    float experience, int cookTime,
                                    ResourceLocation workstation, int soulCost) {
        super(group, tab == null ? CookingPotRecipeBookTab.MISC : tab, inputItems, output,
                container == null ? ItemStack.EMPTY : container, experience, cookTime);
        this.workstation = workstation;
        this.soulCost = soulCost;
        this.resultStack = output;
    }

    public ResourceLocation getWorkstation() {
        return workstation;
    }

    public int getSoulCost() {
        return soulCost;
    }

    public ItemStack getResultStack() {
        return resultStack;
    }

    public boolean isCursedIngotPot() {
        return CURSED_INGOT_POT.equals(workstation);
    }

    public boolean isApocalyptiumPot() {
        return APOCALYPTIUM_COOKING_POT.equals(workstation);
    }

    public boolean matchesWorkstation(Block block) {
        return workstation.equals(BuiltInRegistries.BLOCK.getKey(block));
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.WORKSTATION_COOKING.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipeTypes.WORKSTATION_COOKING.get();
    }

    private static WorkstationCookingRecipe fromCodec(String group, CookingPotRecipeBookTab tab,
                                                     List<Ingredient> ingredients, ItemStack result,
                                                     ItemStack container, float experience, int cookTime,
                                                     ResourceLocation workstation, int soulCost) {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(ingredients);
        return new WorkstationCookingRecipe(group, tab, list, result, container,
                experience, cookTime, workstation, soulCost);
    }

    public static class Serializer implements RecipeSerializer<WorkstationCookingRecipe> {

        public static final MapCodec<WorkstationCookingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Codec.STRING.optionalFieldOf("group", "").forGetter(CookingPotRecipe::getGroup),
                        CookingPotRecipeBookTab.CODEC.optionalFieldOf("recipe_book_tab", CookingPotRecipeBookTab.MISC)
                                .forGetter(CookingPotRecipe::getRecipeBookTab),
                        Ingredient.LIST_CODEC_NONEMPTY.fieldOf("ingredients").forGetter(CookingPotRecipe::getIngredients),
                        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(WorkstationCookingRecipe::getResultStack),
                        ItemStack.STRICT_CODEC.optionalFieldOf("container", ItemStack.EMPTY)
                                .forGetter(recipe -> recipe.getOutputContainer() == null
                                        ? ItemStack.EMPTY : recipe.getOutputContainer()),
                        Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(CookingPotRecipe::getExperience),
                        Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(CookingPotRecipe::getCookTime),
                        ResourceLocation.CODEC.fieldOf(WORKSTATION).forGetter(WorkstationCookingRecipe::getWorkstation),
                        Codec.INT.optionalFieldOf(SOUL_COST, 0).forGetter(WorkstationCookingRecipe::getSoulCost)
                ).apply(instance, WorkstationCookingRecipe::fromCodec)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, WorkstationCookingRecipe> STREAM_CODEC =
                StreamCodec.of(
                        (buf, recipe) -> {
                            buf.writeUtf(recipe.getGroup());
                            buf.writeUtf(recipe.getRecipeBookTab() == null
                                    ? CookingPotRecipeBookTab.MISC.getSerializedName()
                                    : recipe.getRecipeBookTab().getSerializedName());
                            buf.writeCollection(recipe.getIngredients(),
                                    (b, ingredient) -> Ingredient.CONTENTS_STREAM_CODEC.encode(
                                            (RegistryFriendlyByteBuf) b, ingredient));
                            ItemStack.STREAM_CODEC.encode(buf, recipe.resultStack);
                            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf,
                                    recipe.getOutputContainer() == null ? ItemStack.EMPTY : recipe.getOutputContainer());
                            buf.writeFloat(recipe.getExperience());
                            buf.writeVarInt(recipe.getCookTime());
                            buf.writeResourceLocation(recipe.workstation);
                            buf.writeVarInt(recipe.soulCost);
                        },
                        buf -> {
                            String group = buf.readUtf();
                            CookingPotRecipeBookTab tab = CookingPotRecipeBookTab.findByName(buf.readUtf());
                            List<Ingredient> ingredients = buf.readCollection(java.util.ArrayList::new,
                                    b -> Ingredient.CONTENTS_STREAM_CODEC.decode((RegistryFriendlyByteBuf) b));
                            ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
                            ItemStack container = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                            float experience = buf.readFloat();
                            int cookTime = buf.readVarInt();
                            ResourceLocation workstation = buf.readResourceLocation();
                            int soulCost = buf.readVarInt();
                            return fromCodec(group, tab, ingredients, result, container, experience,
                                    cookTime, workstation, soulCost);
                        }
                );

        @Override
        public MapCodec<WorkstationCookingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, WorkstationCookingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
