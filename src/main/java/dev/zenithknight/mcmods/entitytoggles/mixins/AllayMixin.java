package dev.zenithknight.mcmods.entitytoggles.mixins;

import dev.zenithknight.mcmods.entitytoggles.DropCoordInterface;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Allay.class)
public class AllayMixin implements DropCoordInterface {
    private Optional<Vec3> drop_coords = Optional.empty();

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readAdditionalSaveDataMixin(ValueInput input, CallbackInfo ci){
        this.drop_coords = input.read("drop_coords", Vec3.CODEC);
    }
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    protected void addAdditionalSaveDataMixin(ValueOutput output, CallbackInfo ci) {
        if (this.drop_coords.isPresent()) {
            output.store("drop_coords", Vec3.CODEC, this.drop_coords.orElse(null));
        }
    }

    @Override
    public Optional<Vec3> getDropCoords() {
        return this.drop_coords;
    }
}
