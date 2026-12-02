package juniper.monotone.command;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import juniper.monotone.Monotone;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

public enum VisibilitySetting {
    CAN_FEED, BRIGHT_VISION;

    public static class HighlightTargetArgument implements ArgumentType<VisibilitySetting> {
        private static final DynamicCommandExceptionType EXCEPTION_TYPE = new DynamicCommandExceptionType(target -> Component.literal("Unknown target: " + target));

        @Override
        public VisibilitySetting parse(StringReader reader) throws CommandSyntaxException {
            String s = reader.readUnquotedString();
            try {
                return Enum.valueOf(VisibilitySetting.class, s.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw EXCEPTION_TYPE.createWithContext(reader, s);
            }
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            return SharedSuggestionProvider.suggest(Arrays.stream(values()).map(Object::toString).map(String::toLowerCase), builder);
        }
    }

    public static final RequiredArgumentBuilder<FabricClientCommandSource, VisibilitySetting> SETTING_ARG = ClientCommands.argument("setting", new HighlightTargetArgument());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Boolean> VALUE_ARG = ClientCommands.argument("value", BoolArgumentType.bool());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, ?> ENTITY_TYPE_ARG = ClientCommands.argument("entity_type",
            ResourceArgument.resource(Commands.createValidationContext(VanillaRegistries.createWorldLookup()), Registries.ENTITY_TYPE));

    public static int getHighlight(CommandContext<FabricClientCommandSource> ctx) {
        VisibilitySetting target = ctx.getArgument(SETTING_ARG.getName(), VisibilitySetting.class);
        boolean b = Monotone.CONFIG.highlight.getOrDefault(target, false);
        ctx.getSource().sendFeedback(Component.literal(String.format("Highlight for %s is %s", target, b)));
        return 1;
    }

    public static int setHighlight(CommandContext<FabricClientCommandSource> ctx) {
        VisibilitySetting target = ctx.getArgument(SETTING_ARG.getName(), VisibilitySetting.class);
        boolean b = BoolArgumentType.getBool(ctx, VALUE_ARG.getName());
        Monotone.CONFIG.highlight.put(target, b);
        ctx.getSource().sendFeedback(Component.literal(String.format("Highlight for %s set to %s", target, b)));
        return 1;
    }

    public static int getHighlightEntity(CommandContext<FabricClientCommandSource> ctx) {
        @SuppressWarnings("unchecked")
        Holder.Reference<EntityType<?>> reference = ctx.getArgument(ENTITY_TYPE_ARG.getName(), Holder.Reference.class);
        EntityType<?> et = reference.value();
        boolean b = Monotone.CONFIG.highlightEntity.getOrDefault(et, false);
        ctx.getSource().sendFeedback(Component.literal(String.format("Highlight for %s is %s", et, b)));
        return 1;
    }

    public static int setHighlightEntity(CommandContext<FabricClientCommandSource> ctx) {
        @SuppressWarnings("unchecked")
        Holder.Reference<EntityType<?>> reference = ctx.getArgument(ENTITY_TYPE_ARG.getName(), Holder.Reference.class);
        EntityType<?> et = reference.value();
        boolean b = BoolArgumentType.getBool(ctx, VALUE_ARG.getName());
        Monotone.CONFIG.highlightEntity.put(et.toShortString(), b);
        ctx.getSource().sendFeedback(Component.literal(String.format("Highlight for %s set to %s", et, b)));
        return 1;
    }
}
