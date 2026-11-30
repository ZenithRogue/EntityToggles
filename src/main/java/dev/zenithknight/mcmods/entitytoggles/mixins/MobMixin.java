package dev.zenithknight.mcmods.entitytoggles.mixins;

import dev.zenithknight.mcmods.entitytoggles.PathfindInterface;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumSet;
import java.util.Optional;

@Mixin(Mob.class)
public class MobMixin implements PathfindInterface {
    private Optional<Vec3> pathfind = Optional.empty();
    private double nav_speed = 1.2;
    private NbtCoordGoal nbtCoordGoal;

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveDataMixin(ValueInput input, CallbackInfo ci){
        this.pathfind = input.read("pathfind", Vec3.CODEC);
        this.nav_speed = input.getDoubleOr("nav_speed", 1.2);
    }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    protected void addAdditionalSaveDataMixin(ValueOutput output, CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        output.putDouble("nav_speed", this.nav_speed);
        if (this.pathfind.isPresent()) {
            output.store("pathfind", Vec3.CODEC, this.pathfind.orElse(null));
            nbtCoordGoal = new NbtCoordGoal(mob);
            mob.getGoalSelector().removeGoal(nbtCoordGoal);
            mob.getGoalSelector().addGoal(0, nbtCoordGoal);
        } else {
            mob.getGoalSelector().removeGoal(nbtCoordGoal);
        }
    }

    @Override
    public Optional<Vec3> getPathfind() {
        return this.pathfind;
    }

    @Override
    public double getNavSpeed() {
        return this.nav_speed;
    }

    private static class NbtCoordGoal extends Goal {
        private final Mob mob;
        public NbtCoordGoal(Mob mob) {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            return ((PathfindInterface) mob).getPathfind().isPresent();
        }

        @Override
        public void tick() {
            Vec3 destination = ((PathfindInterface)mob).getPathfind().get();
            mob.getNavigation().moveTo(destination.x, destination.y, destination.z,((PathfindInterface)mob).getNavSpeed());
        }

        @Override
        public void start() {
            Vec3 destination = ((PathfindInterface)mob).getPathfind().get();
            mob.getNavigation().moveTo(destination.x, destination.y, destination.z,((PathfindInterface)mob).getNavSpeed());
        }
    }
}
