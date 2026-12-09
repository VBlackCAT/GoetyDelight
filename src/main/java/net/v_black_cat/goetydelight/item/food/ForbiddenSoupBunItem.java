package net.v_black_cat.goetydelight.item.food;

import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;

public class ForbiddenSoupBunItem extends ConsumableItem {
    public ForbiddenSoupBunItem(Properties pProperties) {
        super(pProperties);
    }

    boolean isEaten = false;

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            ItemStack rewardItem = getRandomReward(level);
            if (!player.getInventory().add(rewardItem)) {
                player.drop(rewardItem, false);
            }
            isEaten = true;
            if (player.getAbilities().instabuild) {
            }
        }
        isEaten = false;
    
    }

    private ItemStack getRandomReward(Level level) {
        if (level.random.nextDouble() < 0.1) {
            return new ItemStack(ModItems.FORBIDDEN_FRAGMENT.get());
        } else {
            return new ItemStack(ModItems.FORBIDDEN_PIECE.get());
        }
    }

}
