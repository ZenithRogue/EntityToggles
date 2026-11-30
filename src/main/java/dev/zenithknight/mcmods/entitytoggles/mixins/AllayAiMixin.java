package dev.zenithknight.mcmods.entitytoggles.mixins;

import dev.zenithknight.mcmods.entitytoggles.DropCoordInterface;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.animal.allay.AllayAi;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(AllayAi.class)
public class AllayAiMixin {
    @Inject(method = "getItemDepositPosition", at = @At("HEAD"), cancellable = true)
    private static void getItemDepositPosition(LivingEntity allay, CallbackInfoReturnable<Optional<PositionTracker>> cir) {
        Optional<Vec3> destination = ((DropCoordInterface)allay).getDropCoords();
        destination.ifPresent(vec3 -> cir.setReturnValue(Optional.of(new BlockPosTracker(vec3))));
    }
}
