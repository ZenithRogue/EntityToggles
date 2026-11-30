package dev.zenithknight.mcmods.entitytoggles.mixins;

import dev.zenithknight.mcmods.entitytoggles.CustomPanic;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.apache.logging.log4j.core.tools.picocli.CommandLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(LivingEntity.class)
public class LivingEntityMixin implements CustomPanic {
    private int panicTime;
    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    public void isPushable(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (entity.entityTags().contains("noCollide")) {
            cir.setReturnValue(false);
        }
    }
    @Inject(method = "tick", at = @At("HEAD"))
    private void tickMixin(CallbackInfo ci){
        LivingEntity entity = (LivingEntity) (Object) this;
        Set tags = entity.entityTags();
        if (tags.contains("sleeping")) {
            entity.setPose(Pose.SLEEPING);
        }
        if (tags.contains("crouching")) {
            entity.setPose(Pose.CROUCHING);
        }
        if (tags.contains("sitting")) {
            entity.setPose(Pose.SITTING);
        }
        if (tags.contains("standing")) {
            entity.setPose(Pose.STANDING);
        }
        if (tags.contains("swimming")) {
            entity.setPose(Pose.SWIMMING);
        }
        if (tags.contains("resetPose")) {
            entity.removeTag("sleeping");
            entity.removeTag("crouching");
            entity.removeTag("sitting");
            entity.removeTag("standing");
            entity.removeTag("swimming");
            entity.removeTag("resetPose");
            entity.setPose(Pose.STANDING);
        }
    }
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveDataMixin(ValueInput input, CallbackInfo ci){
        this.panicTime = ((LivingEntity)(Object)this).tickCount + input.getIntOr("panic_time", 0);
    }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    protected void addAdditionalSaveDataMixin(ValueOutput output, CallbackInfo ci) {
        output.putInt("panic_time", Math.max(this.panicTime - ((LivingEntity)(Object)this).tickCount, 0));
    }
    public int getPanicTime(){
        return this.panicTime;
    }
    @Inject(method = "canBeSeenAsEnemy", at = @At("HEAD"), cancellable = true)
    public void canBeSeenAsEnemy(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.entityTags().contains("targetable")) {
            cir.setReturnValue(true);
        }
    }
}
