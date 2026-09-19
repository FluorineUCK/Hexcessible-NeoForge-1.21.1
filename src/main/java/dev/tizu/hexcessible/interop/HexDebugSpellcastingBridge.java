package dev.tizu.hexcessible.interop;

import java.util.function.BiConsumer;

import org.jetbrains.annotations.Nullable;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import net.neoforged.fml.ModList;

/** Optional, typed access to HexDebug's public splicing callback contract. */
public final class HexDebugSpellcastingBridge {
    private HexDebugSpellcastingBridge() {
    }

    public static @Nullable BiConsumer<HexPattern, Integer> findSubmitter(GuiSpellcasting castui) {
        if (!ModList.get().isLoaded("hexdebug"))
            return null;
        return HexDebugLoaded.findSubmitter(castui);
    }

    /** Loaded only after NeoForge confirms HexDebug is present. */
    private static final class HexDebugLoaded {
        private static @Nullable BiConsumer<HexPattern, Integer> findSubmitter(GuiSpellcasting castui) {
            if (!((Object) castui instanceof gay.object.hexdebug.gui.splicing.IMixinGuiSpellcasting hexdebug))
                return null;
            return hexdebug.getOnDrawSplicingTablePattern$hexdebug();
        }
    }
}

