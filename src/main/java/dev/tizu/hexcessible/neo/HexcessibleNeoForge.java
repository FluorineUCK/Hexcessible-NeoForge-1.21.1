package dev.tizu.hexcessible.neo;

import dev.tizu.hexcessible.Hexcessible;
import dev.tizu.hexcessible.HexcessibleConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import me.shedaniel.autoconfig.AutoConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Hexcessible.MOD_ID, dist = Dist.CLIENT)
public final class HexcessibleNeoForge {
    public HexcessibleNeoForge(ModContainer container) {
        Hexcessible.init();
        NeoForge.EVENT_BUS.addListener(HexcessibleNeoForge::onPlayerLoggingIn);
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (IConfigScreenFactory) (ignored, parent) ->
                        AutoConfig.getConfigScreen(HexcessibleConfig.class, parent).get()
        );
    }

    /** Mirrors the upstream experimental-build notice on the NeoForge client login event. */
    private static void onPlayerLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        var reportLink = new ClickEvent(ClickEvent.Action.OPEN_URL, "https://g.tizu.dev/hexcessible/@issues");
        var message = Component.empty()
                .append(Component.literal("[!] ").withStyle(ChatFormatting.RED))
                .append("This is an experimental build of ")
                .append(Component.literal("Hexcessible").withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(". Please report any issues you encounter ")
                .append(Component.literal("here").withStyle(style -> style
                        .withColor(ChatFormatting.BLUE)
                        .withUnderlined(true)
                        .withClickEvent(reportLink)))
                .append(Component.literal("."));
        event.getPlayer().displayClientMessage(message, false);
    }
}