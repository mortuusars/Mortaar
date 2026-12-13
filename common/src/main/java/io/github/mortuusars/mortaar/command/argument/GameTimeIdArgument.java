package io.github.mortuusars.mortaar.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.DataResult;
import io.github.mortuusars.mortaar.util.GameTimeId;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class GameTimeIdArgument implements SerializableArgument<GameTimeId> {
    public static final GameTimeIdArgument INSTANCE = new GameTimeIdArgument();
    public static final Type<GameTimeIdArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    protected GameTimeIdArgument() {
    }

    public static GameTimeIdArgument id() {
        return INSTANCE;
    }

    public static GameTimeId getId(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, GameTimeId.class);
    }

    @Override
    public @NonNull Type<? extends SerializableArgument<GameTimeId>> type() {
        return TYPE;
    }

    @Override
    public GameTimeId parse(@NonNull StringReader reader, @NonNull ParseContext context) throws CommandSyntaxException {
        String string = reader.readString();
        DataResult<GameTimeId> parseResult = GameTimeId.parseFromHex(string);

        if (parseResult.isError()) {
            throw new SimpleCommandExceptionType(Component.literal(parseResult.error().orElseThrow().message())).create();
        }

        return parseResult.getOrThrow();
    }
}