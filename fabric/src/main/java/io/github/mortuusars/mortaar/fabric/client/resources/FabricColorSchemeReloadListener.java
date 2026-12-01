package io.github.mortuusars.mortaar.fabric.client.resources;

import io.github.mortuusars.mortaar.Mortaar;
import io.github.mortuusars.mortaar.client.resource.ColorSchemeReloadListener;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;

public class FabricColorSchemeReloadListener extends ColorSchemeReloadListener implements IdentifiableResourceReloadListener {
    public static final ResourceLocation ID = Mortaar.resource("color_scheme");
    @Override
    public ResourceLocation getFabricId() {
        return ID;
    }
}
