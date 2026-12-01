package io.github.mortuusars.mortaar.neoforge.event;

import io.github.mortuusars.mortaar.Mortaar;
import io.github.mortuusars.mortaar.Platform;
import io.github.mortuusars.mortaar.client.resource.ColorSchemeReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = Mortaar.ID, value = Dist.CLIENT)
public class NeoForgeClientEvents {
    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        Platform.Client.CUSTOM_MODELS.forEach(event::register);
    }

    @SubscribeEvent
    public static void registerResourceReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new ColorSchemeReloadListener());
    }
}