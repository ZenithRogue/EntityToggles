package dev.zenithknight.mcmods.entitytoggles;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

public class ItemSearchGoal extends Goal {
    private final Mob mob;
    private static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> !e.hasPickUpDelay() && e.isAlive();

    public ItemSearchGoal(final Mob mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        if (!mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            return false;
        }

        if (mob.getTarget() != null || mob.getLastHurtByMob() != null) {
            return false;
        }

        if (mob.getRandom().nextInt(reducedTickDelay(10)) != 0) {
            return false;
        }

        List<ItemEntity> items = mob.level().getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(8.0, 8.0, 8.0), ALLOWED_ITEMS);
        return !items.isEmpty() && mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
    }

    @Override
    public void tick() {
        List<ItemEntity> items = mob.level().getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(8.0, 8.0, 8.0), ALLOWED_ITEMS);
        ItemStack itemStack = mob.getItemBySlot(EquipmentSlot.MAINHAND);
        if (itemStack.isEmpty() && !items.isEmpty()) {
            mob.getNavigation().moveTo(items.get(0), 1.2F);
        }
    }

    @Override
    public void start() {
        List<ItemEntity> items = mob.level().getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(8.0, 8.0, 8.0), ALLOWED_ITEMS);
        if (!items.isEmpty()) {
            mob.getNavigation().moveTo(items.get(0), 1.2F);
        }
    }
}
