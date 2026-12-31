package net.v_black_cat.goetydelight.gametest;

import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.v_black_cat.goetydelight.GoetyDelight;
import net.v_black_cat.goetydelight.buff.ActiveBuffs;
import net.v_black_cat.goetydelight.buff.BuffEventHandler;
import net.v_black_cat.goetydelight.buff.effect.impl.MinionBoostBuffEffect;
import net.v_black_cat.goetydelight.init.ModAttachments;
import net.v_black_cat.goetydelight.init.ModItems;
import net.v_black_cat.goetydelight.item.food.AncientEnchantedGoldenAppleItem;
import net.v_black_cat.goetydelight.util.BuffUtil;

import java.util.UUID;

import static net.v_black_cat.goetydelight.init.ModBuffTypes.*;

@GameTestHolder(GoetyDelight.MODID)
@PrefixGameTestTemplate(false)
public final class BuffGameTests {
    private static final String EMPTY_ROOM = "gametest/empty";

    // 模拟玩家没有加入世界，手动触发一次实体 tick 后的 Buff 更新。
    private static void tick(Player player) {
        BuffEventHandler.onEntityTick(new EntityTickEvent.Post(player));
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffStackTiming(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        test.assertTrue(!BuffUtil.hasBuff(player, VIGOR), "Unexpected vigor");
        BuffUtil.removeBuff(player, VIGOR);
        test.assertTrue(!player.hasData(ModAttachments.ACTIVE_BUFFS), "Read created an empty attachment");
        player.setHealth(5);
        BuffUtil.applyBuff(player, VIGOR, 1, 2);
        BuffUtil.applyBuff(player, VIGOR, 2, 3);
        tick(player);
        test.assertTrue(player.getHealth() == 6.75F, "Final tick of the first layer was skipped");
        test.assertTrue(BuffUtil.getTotalAmplifier(player, VIGOR) == 3, "Expired layer still counted");
        tick(player);
        test.assertTrue(player.getHealth() == 8, "Second layer did not run exactly twice");
        test.assertTrue(!player.hasData(ModAttachments.ACTIVE_BUFFS), "Empty attachment retained");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffDamageReentry(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        BuffUtil.applyBuff(player, BURNING, 1, 1);
        BuffUtil.applyBuff(player, SUGAR_SCEPTER_IMMUNITY, 400, 0);
        BuffUtil.applyBuff(player, FREEZE_IMMUNITY, 20, 0);
        tick(player);
        test.assertTrue(!BuffUtil.hasBuff(player, SUGAR_SCEPTER_IMMUNITY), "Shield was not consumed");
        test.assertTrue(BuffUtil.getRemainingTicks(player, FREEZE_IMMUNITY.getId()) == 19, "Skipped a later buff");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffRestoreAndRefresh(GameTestHelper test) {
        Player source = test.makeMockPlayer(GameType.SURVIVAL);
        BuffUtil.applyBuff(source, BONE_LORD_ASH_RICE, 2, 0);
        BuffUtil.applyBuff(source, BONE_LORD_ASH_RICE, 3, 0);
        source.remove(Entity.RemovalReason.CHANGED_DIMENSION);
        test.assertTrue(BuffUtil.hasBuff(source, BONE_LORD_ASH_RICE), "Dimension change cleared buff");
        Player copy = test.makeMockPlayer(GameType.SURVIVAL);
        copy.copyAttachmentsFrom(source, true);
        tick(copy);
        test.assertTrue(copy.getAttributeValue(Attributes.ARMOR) == 15, "Missing restored armor");
        test.assertTrue(copy.getAttributeValue(Attributes.ARMOR_TOUGHNESS) == 10, "Missing restored toughness");
        tick(copy);
        tick(copy);
        test.assertTrue(copy.getAttributeValue(Attributes.ARMOR) == 0, "Armor leaked past expiry");
        test.assertTrue(copy.getAttributeValue(Attributes.ARMOR_TOUGHNESS) == 0, "Toughness leaked past expiry");
        test.assertTrue(BuffUtil.getRemainingTicks(source, BONE_LORD_ASH_RICE.getId()) == 3, "Copy shared timer");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffAttachmentReplacement(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        BuffUtil.applyBuff(player, VIGOR, 20, 1);
        test.assertTrue(BuffUtil.hasBuff(player, VIGOR), "Missing original buff");
        player.setData(ModAttachments.ACTIVE_BUFFS, new ActiveBuffs());
        test.assertTrue(!BuffUtil.hasBuff(player, VIGOR), "Reading stale attachment");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffNaturalExpiry(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        BuffUtil.applyBuff(player, APOGEE, 5, 0);
        BuffUtil.applyBuff(player, APOGEE, 2, 0);
        tick(player);
        test.assertTrue(!BuffUtil.hasBuff(player, CYBERPSYCHOSIS), "Refresh triggered expiry");
        tick(player);
        test.assertTrue(BuffUtil.getRemainingTicks(player, CYBERPSYCHOSIS.getId()) == 600, "Follow-up lost a tick");
        BuffUtil.removeBuff(player, CYBERPSYCHOSIS);
        BuffUtil.applyBuff(player, APOGEE, 1, 0);
        BuffUtil.removeBuff(player, APOGEE);
        tick(player);
        test.assertTrue(!BuffUtil.hasBuff(player, CYBERPSYCHOSIS), "Explicit removal triggered expiry");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffMinionLayers(GameTestHelper test) {
        Player owner = test.makeMockPlayer(GameType.SURVIVAL);
        owner.setPos(test.absolutePos(new BlockPos(1, 1, 1)).getCenter());
        class Minion extends Zombie implements IOwned {
            Minion() { super(test.getLevel()); }
            public Player getTrueOwner() { return owner; }
            public UUID getOwnerId() { return owner.getUUID(); }
            public void setOwnerId(UUID id) {}
            public void setHostile(boolean hostile) {}
            public boolean isHostile() { return false; }
        }
        Minion minion = new Minion();
        minion.setPos(owner.position());
        test.getLevel().addFreshEntity(minion);
        float base = minion.getMaxHealth();
        BuffUtil.applyBuff(owner, MINION_BOOST, 1, 2);
        BuffUtil.applyBuff(owner, MINION_BOOST, 2, 3);
        test.assertTrue(minion.getMaxHealth() == base * 1.5F, "Missing stacked bonus");
        tick(owner);
        test.assertTrue(minion.getMaxHealth() == base * 1.3F, "Expired layer still applied");
        owner.setPos(owner.position().add(100, 0, 0));
        tick(owner);
        MinionBoostBuffEffect.reconcile(minion, minion);
        test.assertTrue(minion.getMaxHealth() == base, "Distant minion kept expired bonus");
        minion.discard();
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffStormCompletion(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(test.absolutePos(new BlockPos(1, 1, 1)).getCenter());
        player.setInvulnerable(true);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        var sharpness = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.SHARPNESS);
        sword.enchant(sharpness, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        BuffUtil.applyBuff(player, SKY_CAKE_STORM_LIFT, 100, 0);
        BuffUtil.applyBuff(player, SKY_CAKE_STORM_LIFT, 100, 0);
        BuffUtil.removeBuff(player, SKY_CAKE_STORM_LIFT);
        test.assertTrue(sword.getEnchantments().getLevel(sharpness) == 1, "Early enchantment reward");

        BuffUtil.applyBuff(player, SKY_CAKE_STORM_LIFT, 100, 0);
        var area = player.getBoundingBox().inflate(1);
        int before = test.getLevel().getEntitiesOfClass(LightningBolt.class, area).size();
        for (int i = 0; i < 99; i++) tick(player);
        test.assertTrue(sword.getEnchantments().getLevel(sharpness) == 1, "Reward before final strike");
        tick(player);
        int after = test.getLevel().getEntitiesOfClass(LightningBolt.class, area).size();
        test.assertTrue(after - before == 50, "Expected 50 strikes, got " + (after - before));
        test.assertTrue(sword.getEnchantments().getLevel(sharpness) == 2, "Missing enchantment reward");
        test.succeed();
    }

    @GameTest(template = EMPTY_ROOM)
    public static void buffAppleDamage(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        var apple = (AncientEnchantedGoldenAppleItem) ModItems.ANCIENT_ENCHANTED_GOLDEN_APPLE.get();
        apple.affectConsumer(apple.getDefaultInstance(), player.level(), player);
        var damage = new DamageContainer(player.damageSources().generic(), 10);
        var event = new LivingDamageEvent.Pre(player, damage);
        damage.setNewDamage(0);
        AncientEnchantedGoldenAppleItem.onLivingDamage(event);
        test.assertTrue(BuffUtil.getTotalAmplifier(player, ANCIENT_ENCHANTED_GOLDEN_APPLE) == 60, "Wrong charges");
        for (int i = 0; i < 60; i++) {
            damage.setNewDamage(3);
            AncientEnchantedGoldenAppleItem.onLivingDamage(event);
            test.assertTrue(Math.abs(event.getNewDamage() - 2.4F) < 0.0001F, "Overwrote prior damage reduction");
        }
        test.assertTrue(!BuffUtil.hasBuff(player, ANCIENT_ENCHANTED_GOLDEN_APPLE), "Exhausted buff persisted");
        test.succeed();
    }
}
