package io.github.mortuusars.mortaar.client.resource;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.Reader;
import java.util.Map;

public class ColorSchemeReloadListener extends SimplePreparableReloadListener<Map<String, Integer>> {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    protected @NotNull Map<String, Integer> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        ImmutableMap.Builder<String, Integer> colors = ImmutableMap.builder();

        for (String namespace : resourceManager.getNamespaces()) {
            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(namespace, "color_scheme.json");

            for (Resource resource : resourceManager.getResourceStack(location)) {
                try (Reader reader = resource.openAsReader()) {
                    JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

                    for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                        try {
                            String value = entry.getValue().getAsString().replace("#", "");
                            int color = (int) Long.parseLong(value, 16);

                            // Default alpha to fully opaque for RGB values.
                            if (value.length() == 6) {
                                color |= 0xFF000000;
                            }

                            colors.put(entry.getKey(), color);
                        } catch (Exception e) {
                            LOGGER.warn("Invalid color '{}' for key '{}' in {}", entry.getValue(), entry.getKey(), location);
                        }
                    }
                } catch (Exception e) {
                    LOGGER.error("Failed to load color scheme from {}", location, e);
                }
            }
        }

        return colors.buildKeepingLast();
    }

    @Override
    protected void apply(Map<String, Integer> colors, ResourceManager resourceManager, ProfilerFiller profiler) {
        ColorScheme.set(colors);
    }
}
