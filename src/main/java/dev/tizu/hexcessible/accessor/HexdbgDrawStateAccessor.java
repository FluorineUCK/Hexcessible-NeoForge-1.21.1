package dev.tizu.hexcessible.accessor;

import dev.tizu.hexcessible.drawstate.DrawState;
import dev.tizu.hexcessible.interop.EmbeddedInputRouting;

/** Provider-independent bridge implemented only on HexDebug's optional screen. */
public interface HexdbgDrawStateAccessor {
    DrawState hexcessible$getHexdbgDrawState();

    boolean hexcessible$hasStaffItem();

    boolean hexcessible$hasFocusedWidget();

    EmbeddedInputRouting.Decision hexcessible$getInputRouting();
}
