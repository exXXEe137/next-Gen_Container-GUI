package com.exxxee.containergui.mixin;

import com.exxxee.containergui.api.HostCursor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin implements HostCursor {

    @Unique private Player containergui$cursorPlayer;

    @Override public void bindHostPlayer(Player player) {
        this.containergui$cursorPlayer = player;
    }

    @Unique private AbstractContainerMenu containergui$host() {
        Player player = this.containergui$cursorPlayer;
        if (player == null) return null;
        AbstractContainerMenu host = player.containerMenu;
        if (host == null || (Object) this == host) return null;
        return host;
    }

    @Inject(method = "getCarried", at = @At("HEAD"), cancellable = true)
    private void containergui$getCarried(CallbackInfoReturnable<ItemStack> cir) {
        AbstractContainerMenu host = this.containergui$host();
        if (host == null) return;
        cir.setReturnValue(((AbstractContainerMenuAccessor) host).getRawCarried());
    }

    @Inject(method = "setCarried", at = @At("HEAD"), cancellable = true)
    private void containergui$setCarried(ItemStack carried, CallbackInfo ci) {
        AbstractContainerMenu host = this.containergui$host();
        if (host == null) return;
        ((AbstractContainerMenuAccessor) host).setRawCarried(carried);
        ci.cancel();
    }

}
