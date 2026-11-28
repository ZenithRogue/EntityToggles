package dev.zenithknight.mcmods.entitytoggles.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Witch.class)
public class WitchMixin {
    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void performRangedAttackMixin(LivingEntity target, float power, CallbackInfo ci){
        Witch witch = (Witch) (Object) this;
        if (witch.entityTags().contains("docile")) {
           ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Witch;isAlive()Z"))
    public boolean aiStepMixin(boolean original) {
        Witch witch = (Witch) (Object) this;
        if (witch.entityTags().contains("sober")) {
            return false;
        } else {
            return original;
        }
    }
}
