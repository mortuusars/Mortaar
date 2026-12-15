package io.github.mortuusars.mortaar.fabric;

import io.github.mortuusars.mortaar.Registrar;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.nio.file.Path;

@SuppressWarnings("unused")
public class PlatformImpl {
    public static boolean isInDevEnv() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    public static boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    /**
     * This method is here because on forge checking if mod is loaded at mixin apply time is different (LoadingModList vs ModList)
     * But on fabric we can use the same code.
     */
    public static boolean isModLoading(String modId) {
        return isModLoaded(modId);
    }

    public static Path getGameDirectory() {
        return FabricLoader.getInstance().getGameDir();
    }

    public static Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static @Nullable MinecraftServer getCurrentServer() {
        return MortaarFabric.server;
    }

    public static <D extends Registrar.MenuData<D>> void openMenu(ServerPlayer serverPlayer, MenuProvider menuProvider, D data) {
        HiddenFromScaryClassLoader.openMenu(serverPlayer, menuProvider, data);
    }

    /**
     * Hides the classes from being eaten by a class loader too early
     * <br>
     * (ScreenFactory mixins are failing when isModLoading gets called early)
     */
    private static class HiddenFromScaryClassLoader {
        public static <D extends Registrar.MenuData<D>> void openMenu(ServerPlayer serverPlayer, MenuProvider menuProvider, D data) {
            serverPlayer.openMenu(new ExtendedMenuProvider<>() {
                @Nullable
                @Override
                public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
                    return menuProvider.createMenu(id, inventory, player);
                }

                @Override
                public @NotNull Component getDisplayName() {
                    return menuProvider.getDisplayName();
                }

                @Override
                public D getScreenOpeningData(@NonNull ServerPlayer player) {
                    return data;
                }
            });
        }
    }
}
