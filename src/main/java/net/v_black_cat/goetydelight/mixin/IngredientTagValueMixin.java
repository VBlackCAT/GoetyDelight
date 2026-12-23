package net.v_black_cat.goetydelight.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

/**
 * NeoForge converts an empty item tag ingredient into an "Empty Tag" barrier without logging.
 * Log the tag and call stack before that silent fallback happens.
 */
@Mixin(targets = "net.minecraft.world.item.crafting.Ingredient$TagValue")
public abstract class IngredientTagValueMixin {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Inject(method = "getItems", at = @At("HEAD"), require = 1)
    private void goetydelight$logEmptyIngredientTag(CallbackInfoReturnable<Collection<ItemStack>> cir) {
        Ingredient.TagValue value = (Ingredient.TagValue) (Object) this;
        TagKey<Item> tag = value.tag();
        if (!BuiltInRegistries.ITEM.getTagOrEmpty(tag).iterator().hasNext()) {
            LOGGER.error("Recipe ingredient resolved empty item tag {}. NeoForge would silently use an 'Empty Tag' barrier. Call stack:",
                    tag.location(), new Throwable("Empty item tag " + tag.location()));
        }
    }
}
