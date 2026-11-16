package dev.zenithknight.mcmods.entitytoggles.mixins;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cushion.class)
public class CushionMixin {
    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    public void interactMixin(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.getItem() == Items.DEBUG_STICK) {
            Cushion cushion = (Cushion) (Object) this;
            double amount = player.isShiftKeyDown() ? -0.0625 : 0.0625;
            boolean sprintKey = player instanceof ServerPlayer ? ((ServerPlayer)player).getLastClientInput().sprint() : ((LocalPlayer)player).input.keyPresses.sprint();
            if (!sprintKey) {
                double height = cushion.getY();
                double newHeight = height + amount;
                cushion.setPos(cushion.getX(), newHeight, cushion.getZ());
                player.sendOverlayMessage(Component.literal("Set Height to " + newHeight));
            } else {
                cushion.setPos(player.getDirection().getUnitVec3().scale(amount).add(cushion.position()));
            }
            cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
        }
    }
    @Inject(method = "survives", at = @At("HEAD"), cancellable = true)
    protected void survivesMixin(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    @Inject(method = "destroyIfInFire", at = @At("HEAD"), cancellable = true)
    public void destroyIfInFire(ServerLevel level, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "thunderHit", at = @At("HEAD"), cancellable = true)
    public void thunderHit(ServerLevel level, LightningBolt lightningBolt, CallbackInfo ci) {
        ci.cancel();
    }

}
