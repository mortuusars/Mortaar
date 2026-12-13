package io.github.mortuusars.mortaar.fabric;

import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;
import io.github.mortuusars.mortaar.Mortaar;
import io.github.mortuusars.mortaar.MortaarClient;
import net.fabricmc.api.ClientModInitializer;

public class MortaarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MortaarClient.init();
        ConfigScreenFactoryRegistry.INSTANCE.register(Mortaar.ID, ConfigurationScreen::new);
    }
}
