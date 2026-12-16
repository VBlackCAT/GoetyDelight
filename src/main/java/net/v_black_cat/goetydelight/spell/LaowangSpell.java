package net.v_black_cat.goetydelight.spell;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.v_black_cat.goetydelight.entities.pig.PigServant;
import net.v_black_cat.goetydelight.init.ModEntities;

import java.util.ArrayList;
import java.util.List;

public class LaowangSpell extends Spell {

    private static final String PIG_NAME = "laowang237";
    private static final int BASE_MIN = 3;      // 基础召唤下限
    private static final int BASE_MAX = 5;      // 基础召唤上限
    private static final int PER_LEVEL_MIN = 1; // 每级强效额外下限
    private static final int PER_LEVEL_MAX = 3; // 每级强效额外上限
    private static final int COOLDOWN_TICKS = 30 * 20; // 30 秒

    @Override
    public int defaultSoulCost() {
        return 100;
    }

    @Override
    public int defaultCastDuration() {
        return 0;
    }

    @Override
    public int defaultSpellCooldown() {
        return COOLDOWN_TICKS;
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NONE;
    }

    @Override
    public List<ResourceKey<Enchantment>> acceptedEnchantments() {
        List<ResourceKey<Enchantment>> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY);
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        ItemStack focus = WandUtil.findFocus(caster);
        // 直接从聚晶栈读取强效等级
        int potency = getEnchantLevel(focus, caster, ModEnchantments.POTENCY);

        // 【与光柱解耦】直接在施法时召唤，不再经由 RichSoilSpellEntity（光柱）延迟执行，
        // 避免受光柱实体那一套 EffectType 分发/延迟生命周期的牵连。
        performDeferredEffect(worldIn, caster, potency);
    }

    /** 实际召唤逻辑：由 {@link #SpellResult} 直接调用（光柱实体的 LAOWANG 分支也保留兼容） */
    public static boolean performDeferredEffect(ServerLevel worldIn, LivingEntity caster, int potency) {
        if (caster == null) {
            return false;
        }

        int count = randomBetween(worldIn, BASE_MIN, BASE_MAX);
        for (int level = 0; level < potency; ++level) {
            count += randomBetween(worldIn, PER_LEVEL_MIN, PER_LEVEL_MAX);
        }

        int summoned = 0;
        for (int i = 0; i < count; ++i) {
            if (summonPig(worldIn, caster)) {
                summoned++;
            }
        }

        if (summoned > 0) {
            worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(),
                    ModSounds.SUMMON_SPELL.get(), caster.getSoundSource(), 1.0F, 1.0F);
            return true;
        }
        return false;
    }

    /** 在施法者附近召唤一只名为 laowang237 的猪仆从，主人绑定施法玩家 */
    private static boolean summonPig(ServerLevel worldIn, LivingEntity caster) {
        PigServant pig = ModEntities.PIG_SERVANT.get().create(worldIn);
        if (pig == null) {
            return false;
        }
        pig.setBaby(false);

        BlockPos spawnPos = BlockFinder.SummonRadius(caster.blockPosition(), pig, worldIn);
        pig.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                worldIn.random.nextFloat() * 360.0F, 0.0F);
        MobUtil.moveDownToGround(pig);

        pig.setCustomName(Component.literal(PIG_NAME));
        pig.setCustomNameVisible(true);
        pig.setPersistenceRequired();
        if (caster instanceof Player player) {
            pig.setTrueOwner(player);
        }

        if (worldIn.addFreshEntity(pig)) {
            worldIn.sendParticles(ParticleTypes.LARGE_SMOKE,
                    pig.getX(), pig.getY() + pig.getBbHeight() * 0.5D, pig.getZ(),
                    8, 0.3D, 0.3D, 0.3D, 0.02D);
            return true;
        }
        return false;
    }

    private static int randomBetween(ServerLevel worldIn, int min, int max) {
        return min + worldIn.random.nextInt(max - min + 1);
    }

    /** 直接从物品栈读取附魔等级；注册表/物品缺失时返回 0（不抛异常） */
    private static int getEnchantLevel(ItemStack stack, LivingEntity caster, ResourceKey<Enchantment> enchantment) {
        if (stack.isEmpty()) {
            return 0;
        }
        return caster.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(enchantment)
                .map(stack::getEnchantmentLevel)
                .orElse(0);
    }
}
