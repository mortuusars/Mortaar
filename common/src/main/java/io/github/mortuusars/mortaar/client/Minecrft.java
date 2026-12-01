package io.github.mortuusars.mortaar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.RegistryAccess;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public abstract class Minecrft {
    public static Minecraft get() {
        return Minecraft.getInstance();
    }

    public static @Nullable LocalPlayer player() {
        return get().player;
    }

    /**
     * @since 1.7.7
     */
    public static LocalPlayer playerOrThrow() {
        return Objects.requireNonNull(get().player, "Player is not available.");
    }

    public static @Nullable ClientLevel level() {
        return get().level;
    }

    /**
     * @since 1.7.7
     */
    public static ClientLevel levelOrThrow() {
        return Objects.requireNonNull(get().level, "Level is not available.");
    }

    public static @Nullable MultiPlayerGameMode gameMode() {
        return get().gameMode;
    }

    /**
     * @since 1.7.7
     */
    public static MultiPlayerGameMode gameModeOrThrow() {
        return Objects.requireNonNull(get().gameMode, "GameMode is not available.");
    }

    /**
     * @since 1.7.7
     */
    public static GameRenderer gameRenderer() {
        return get().gameRenderer;
    }

    public static Options options() {
        return get().options;
    }

    public static RegistryAccess registryAccess() {
        return levelOrThrow().registryAccess();
    }

    public static void execute(Runnable runnable) {
        get().execute(runnable);
    }

    public static void releaseUseButton() {
        options().keyUse.setDown(false);
    }

    /**
     * @since 1.7.7
     */
    public static void stopPlayerMovement() {
        // Stop player moving if movement key is held
        if (player() != null) {
            player().xxa = 0;
            player().yya = 0;
            player().zza = 0;
            player().setJumping(false);
        }
        options().keyUp.setDown(false);
        options().keyDown.setDown(false);
        options().keyLeft.setDown(false);
        options().keyRight.setDown(false);
        options().keyJump.setDown(false);
    }
}
