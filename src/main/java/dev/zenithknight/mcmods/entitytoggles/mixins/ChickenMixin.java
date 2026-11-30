package dev.zenithknight.mcmods.entitytoggles.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.chicken.Chicken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BiConsumer;

import static dev.zenithknight.mcmods.entitytoggles.EntityToggles.CHICKENS_LAY_EGGS;

@Mixin(Chicken.class)
public class ChickenMixin {
//    @Inject(method = "registerGoals",at = @At("HEAD"))
//    private void registerGoalsMixin(CallbackInfo ci) {
//        ((Chicken) (Object) this).getGoalSelector().addGoal(0, new ItemSearchGoal((Chicken) (Object) this));
//    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/chicken/Chicken;dropFromGiftLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/BiConsumer;)Z"))
    public boolean layEgg(Chicken chicken, ServerLevel serverLevel, ResourceKey resourceKey, BiConsumer biConsumer, Operation<Boolean> original){
        if ((serverLevel.getGameRules().get(CHICKENS_LAY_EGGS) || chicken.entityTags().contains("layEggs")) && !chicken.entityTags().contains("noEggs")) {
            return original.call(chicken, serverLevel, resourceKey, biConsumer);
        } else {
            return false;
        }
    }
}
