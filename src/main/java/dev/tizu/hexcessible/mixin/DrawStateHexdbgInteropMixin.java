package dev.tizu.hexcessible.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import dev.tizu.hexcessible.accessor.DrawStateMixinAccessor;
import dev.tizu.hexcessible.accessor.HexdbgDrawStateAccessor;
import dev.tizu.hexcessible.drawstate.DrawState;
import dev.tizu.hexcessible.interop.EmbeddedInputRouting;
import dev.tizu.hexcessible.interop.FocusedControlClassifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

@Pseudo
@Mixin(targets = "gay.object.hexdebug.gui.splicing.SplicingTableScreen", remap = false)
public abstract class DrawStateHexdbgInteropMixin implements HexdbgDrawStateAccessor {
    @Shadow(remap = false)
    public abstract GuiSpellcasting getGuiSpellcasting();

    @Shadow(remap = false)
    public abstract boolean getHasStaffItem();

    @Shadow(remap = false)
    public abstract int getStaffMinX();

    @Shadow(remap = false)
    public abstract int getStaffMinY();

    @Shadow(remap = false)
    public abstract int getStaffMaxX();

    @Shadow(remap = false)
    public abstract int getStaffMaxY();

    @Unique
    private DrawStateMixinAccessor hexcessible$getHexdbgCastingAccessor() {
        var castui = (DrawStateMixinAccessor) (Object) getGuiSpellcasting();
        castui.disallowTyping();
        castui.state().setDrawingViewport(getStaffMinX(), getStaffMinY(),
                getStaffMaxX(), getStaffMaxY());
        return castui;
    }

    @Unique
    private EmbeddedInputRouting.FocusOwner hexcessible$getFocusOwner() {
        var focused = ((Screen) (Object) this).getFocused();
        return FocusedControlClassifier.classify(focused);
    }

    @Override
    public DrawState hexcessible$getHexdbgDrawState() {
        return hexcessible$getHexdbgCastingAccessor().state();
    }

    @Override
    public boolean hexcessible$hasStaffItem() {
        return getHasStaffItem();
    }

    @Override
    public boolean hexcessible$hasFocusedWidget() {
        return hexcessible$getFocusOwner() == EmbeddedInputRouting.FocusOwner.KEYBOARD_CONTROL;
    }

    @Override
    public EmbeddedInputRouting.Decision hexcessible$getInputRouting() {
        var state = hexcessible$getHexdbgDrawState();
        return EmbeddedInputRouting.decide(getHasStaffItem(), state.capturesKeyboardInput(),
                hexcessible$getFocusOwner());
    }

    @Inject(at = @At("RETURN"), method = "render")
    private void hexcessible$renderInsideStaffGrid(GuiGraphics ctx, int mx, int my, float delta,
            CallbackInfo info) {
        if (!hexcessible$getInputRouting().render())
            return;
        ctx.enableScissor(getStaffMinX(), getStaffMinY(),
                getStaffMaxX(), getStaffMaxY());
        try {
            hexcessible$getHexdbgDrawState().onRender(ctx, mx, my);
        } finally {
            ctx.disableScissor();
        }
    }

    @Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
    private void hexcessible$routeActiveDrawingKeys(int keyCode, int scanCode, int modifiers,
            CallbackInfoReturnable<Boolean> info) {
        var routing = hexcessible$getInputRouting();
        var keyRoute = EmbeddedInputRouting.routeKey(routing, keyCode == GLFW.GLFW_KEY_ESCAPE);
        var state = hexcessible$getHexdbgDrawState();
        if (keyRoute.cancelState())
            state.requestExit();
        else if (keyRoute.routeToState())
            state.onKeyPress(keyCode, modifiers);
        if (keyRoute.consume())
            info.setReturnValue(true);
    }
}
