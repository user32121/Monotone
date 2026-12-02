package juniper.monotone.command;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import juniper.monotone.util.Tuple;

public enum RotationPlane {
    PITCH, YAW;

    public static class RotationPlaneArgument implements ArgumentType<RotationPlane> {
        private static final DynamicCommandExceptionType EXCEPTION_TYPE = new DynamicCommandExceptionType(target -> Component.literal("Unknown rotation: " + target));

        @Override
        public RotationPlane parse(StringReader reader) throws CommandSyntaxException {
            String s = reader.readUnquotedString();
            try {
                return Enum.valueOf(RotationPlane.class, s.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw EXCEPTION_TYPE.createWithContext(reader, s);
            }
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            return SharedSuggestionProvider.suggest(Arrays.stream(values()).map(Object::toString).map(String::toLowerCase), builder);
        }
    }

    public static final Map<RotationPlane, Tuple<Float, Float>> LIMITS = new HashMap<>();
    public static final RequiredArgumentBuilder<FabricClientCommandSource, RotationPlane> PLANE_ARG = ClientCommands.argument("plane", new RotationPlaneArgument());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Float> MIN_ARG = ClientCommands.argument("min", FloatArgumentType.floatArg());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Float> MAX_ARG = ClientCommands.argument("max", FloatArgumentType.floatArg());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Float> DEVIANCE_ARG = ClientCommands.argument("deviance", FloatArgumentType.floatArg());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Float> SOFTCAP_ARG = ClientCommands
            .argument("softcap_alpha", FloatArgumentType.floatArg());

    private static float softcap_alpha;

    public static int getLimit(CommandContext<FabricClientCommandSource> ctx) {
        RotationPlane plane = ctx.getArgument(PLANE_ARG.getName(), RotationPlane.class);
        Tuple<Float, Float> limit = RotationPlane.LIMITS.get(plane);
        if (limit == null) {
            ctx.getSource().sendFeedback(Component.literal(String.format("No limit for %s set", plane)));
        } else {
            ctx.getSource().sendFeedback(Component.literal(String.format("Limit for %s is [%s, %s]", plane, limit.getA(), limit.getB())));
        }
        return 1;
    }

    public static int clearLimit(CommandContext<FabricClientCommandSource> ctx) {
        RotationPlane plane = ctx.getArgument(PLANE_ARG.getName(), RotationPlane.class);
        RotationPlane.LIMITS.remove(plane);
        ctx.getSource().sendFeedback(Component.literal(String.format("Removed limit for %s", plane)));
        return 1;
    }

    public static int setDeviance(CommandContext<FabricClientCommandSource> ctx, RotationPlane plane, float min,
            float max, float deviance, float alpha) {
        RandomSource rng = RandomSource.create();
        min += (rng.nextFloat() * 2 - 1) * deviance;
        max += (rng.nextFloat() * 2 - 1) * deviance;
        LIMITS.put(plane, new Tuple<Float, Float>(min, max));
        RotationPlane.softcap_alpha = alpha;
        ctx.getSource().sendFeedback(Component.literal(String.format("Limit for %s set to [%s, %s]", plane, min, max)));
        return 1;
    }

    public static int setLimit(CommandContext<FabricClientCommandSource> ctx) {
        RotationPlane plane = ctx.getArgument(PLANE_ARG.getName(), RotationPlane.class);
        float min = FloatArgumentType.getFloat(ctx, MIN_ARG.getName());
        float max = FloatArgumentType.getFloat(ctx, MAX_ARG.getName());
        return setDeviance(ctx, plane, min, max, 0, 0);
    }

    public static int setLimitWithDeviance(CommandContext<FabricClientCommandSource> ctx) {
        RotationPlane plane = ctx.getArgument(PLANE_ARG.getName(), RotationPlane.class);
        float min = FloatArgumentType.getFloat(ctx, MIN_ARG.getName());
        float max = FloatArgumentType.getFloat(ctx, MAX_ARG.getName());
        float deviance = FloatArgumentType.getFloat(ctx, DEVIANCE_ARG.getName());
        return setDeviance(ctx, plane, min, max, deviance, 0);
    }

    public static int setLimitWithDevianceSoftcap(CommandContext<FabricClientCommandSource> ctx) {
        RotationPlane plane = ctx.getArgument(PLANE_ARG.getName(), RotationPlane.class);
        float min = FloatArgumentType.getFloat(ctx, MIN_ARG.getName());
        float max = FloatArgumentType.getFloat(ctx, MAX_ARG.getName());
        float deviance = FloatArgumentType.getFloat(ctx, DEVIANCE_ARG.getName());
        float softcap_alpha = FloatArgumentType.getFloat(ctx, SOFTCAP_ARG.getName());
        return setDeviance(ctx, plane, min, max, deviance, softcap_alpha);
    }

    public static float limitIfSet(RotationPlane plane, float value) {
        Tuple<Float, Float> limit = LIMITS.get(plane);
        if (limit == null) {
            return value;
        }
        float clamped = Mth.clamp(value, limit.getA(), limit.getB());
        return (1 - softcap_alpha) * clamped + softcap_alpha * value;
    }
}
