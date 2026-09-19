package dev.tizu.hexcessible.mixin;

import dev.tizu.hexcessible.accessor.HexdbgDrawStateAccessor;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** SplicingTableScreen inherits charTyped rather than declaring a target method. */
@Mixin(ContainerEventHandler.class)
public interface DrawStateHexdbgInteropParentElemMixin {
    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void hexcessible$routeSplicingCharacters(char chr, int modifiers,
            CallbackInfoReturnable<Boolean> info) {
        if (!((Object) this instanceof HexdbgDrawStateAccessor accessor))
            return;
        var routing = accessor.hexcessible$getInputRouting();
        if (!routing.routeInput())
            return;
        accessor.hexcessible$getHexdbgDrawState().onCharType(chr);
        if (routing.consumeInput())
            info.setReturnValue(true);
    }
}
