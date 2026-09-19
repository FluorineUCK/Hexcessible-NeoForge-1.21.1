package dev.tizu.hexcessible.drawstate;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import dev.tizu.hexcessible.Hexcessible;
import dev.tizu.hexcessible.Utils;
import dev.tizu.hexcessible.accessor.CastRef;
import dev.tizu.hexcessible.accessor.CastingInterfaceAccessor.State;

public final class MouseDrawing extends DrawState {

    public MouseDrawing(CastRef castref) {
        super(castref);
    }

    @Override
    public void onRender(GuiGraphics ctx, int mx, int my) {
        var internals = castref.internals();
        if (internals.getState() != State.DRAWING)
            return;
        var sig = Utils.angles(internals.getPattern());
        var size = (int) castref.hexSize() * 2;
        KeyboardDrawing.render(ctx, mx + size, my, sig, false,
                Hexcessible.cfg().mouseDraw.tooltip, 0);
    }

    @Override
    public void requestExit() {
        super.requestExit();
        castref.closeUI();
    }

    @Override
    public Map<String, String> getHints() {
        var keys = new HashMap<String, String>();

        keys.put("lmb", "cast");

        return keys;
    }
}