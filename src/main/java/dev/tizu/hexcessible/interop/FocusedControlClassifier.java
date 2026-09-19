package dev.tizu.hexcessible.interop;

import dev.tizu.hexcessible.interop.EmbeddedInputRouting.FocusOwner;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;

/**
 * Maps the screen's actual focused child to embedded-casting keyboard ownership.
 *
 * <p>Unknown widgets are passive by default. A widget blocks casting only when it
 * is a known text/key input control; being a non-button is not evidence that it
 * owns the keyboard.</p>
 */
public final class FocusedControlClassifier {
    private FocusedControlClassifier() {
    }

    public static FocusOwner classify(GuiEventListener focused) {
        if (focused == null)
            return FocusOwner.NONE;
        if (focused instanceof AbstractButton)
            return FocusOwner.NORMAL_BUTTON;
        if (focused instanceof EditBox
                || focused instanceof MultiLineEditBox
                || focused instanceof AbstractSliderButton)
            return FocusOwner.KEYBOARD_CONTROL;
        return FocusOwner.PASSIVE_CONTROL;
    }
}