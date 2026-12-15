package io.github.mortuusars.mortaar.neoforge;

import io.github.mortuusars.mortaar.Registrar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.nio.file.Path;

@SuppressWarnings("unused")
public class PlatformImpl {
    public static boolean isInDevEnv() {
        return !FMLEnvironment.isProduction();
    }

    public static boolean isClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static boolean isModLoading(String modId) {
        return FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
    }

    public static Path getGameDirectory() {
        return FMLPaths.GAMEDIR.get();
    }

    public static Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static @Nullable MinecraftServer getCurrentServer() {
        return ServerLifecycleHooks.getCurrentServer();
    }

    public static <D extends Registrar.MenuData<D>> void openMenu(ServerPlayer serverPlayer, MenuProvider menuProvider, D data) {
        var provider = new MenuProvider() {
            @Override
            public @Nullable AbstractContainerMenu createMenu(int var1, @NonNull Inventory var2, @NonNull Player var3) {
                return menuProvider.createMenu(var1, var2, var3);
            }

            @Override
            public @NonNull Component getDisplayName() {
                return menuProvider.getDisplayName();
            }

            @Override
            public void writeClientSideData(@NonNull ServerPlayer player, @NonNull AbstractContainerMenu menu, @NonNull RegistryFriendlyByteBuf buffer) {
                data.streamCodec().encode(buffer, data);
            }
        };

        serverPlayer.openMenu(provider);
    }
}
