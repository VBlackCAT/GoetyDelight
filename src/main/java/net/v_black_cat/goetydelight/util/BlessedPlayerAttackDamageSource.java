package net.v_black_cat.goetydelight.util;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

import java.util.Set;

/**
 * 只对单次伤害生效的“穿透”DamageSource。
 *
 * <p>与直接修改 {@code Holder.Reference#bindTags} 不同，这里只覆盖
 * {@link DamageSource#is(TagKey)}，不会污染全局 DamageType 的标签，
 * 因此不会让玩家之后受到的同类伤害也带上穿透标签。</p>
 */
public class BlessedPlayerAttackDamageSource extends DamageSource {

    private static final Set<TagKey<DamageType>> EXTRA_TAGS = Set.of(
            DamageTypeTags.BYPASSES_COOLDOWN,
            DamageTypeTags.BYPASSES_EFFECTS,
            DamageTypeTags.BYPASSES_ARMOR,
            DamageTypeTags.BYPASSES_ENCHANTMENTS,
            DamageTypeTags.BYPASSES_RESISTANCE,
            DamageTypeTags.BYPASSES_SHIELD
    );

    public BlessedPlayerAttackDamageSource(DamageSource original) {
        super(
                original.typeHolder(),
                original.getDirectEntity(),
                original.getEntity(),
                original.getSourcePosition()
        );
    }

    @Override
    public boolean is(TagKey<DamageType> tag) {
        return EXTRA_TAGS.contains(tag) || super.is(tag);
    }
}
