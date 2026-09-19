package dev.tizu.hexcessible.interop;

/** Provider-neutral input/render ownership decisions for an embedded casting UI. */
public final class EmbeddedInputRouting {
    private EmbeddedInputRouting() {
    }

    public enum FocusOwner {
        NONE,
        NORMAL_BUTTON,
        PASSIVE_CONTROL,
        KEYBOARD_CONTROL
    }

    public record Decision(boolean routeInput, boolean consumeInput, boolean render) {
    }

    public record KeyRoute(boolean routeToState, boolean cancelState, boolean consume) {
    }

    public static Decision decide(boolean hasStaff, boolean activeState, FocusOwner focusOwner) {
        var available = hasStaff && focusOwner != FocusOwner.KEYBOARD_CONTROL;
        return new Decision(available, available && activeState, available);
    }

    public static KeyRoute routeKey(Decision decision, boolean escape) {
        if (!decision.routeInput())
            return new KeyRoute(false, false, false);
        if (decision.consumeInput() && escape)
            return new KeyRoute(false, true, true);
        return new KeyRoute(true, false, decision.consumeInput());
    }
}