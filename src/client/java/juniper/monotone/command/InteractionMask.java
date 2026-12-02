package juniper.monotone.command;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import juniper.monotone.Monotone;
import juniper.monotone.interaction.CuboidRegionMask;
import juniper.monotone.interaction.InteractionArgumentType;
import juniper.monotone.interaction.InteractionType;
import juniper.monotone.interaction.MaskDisplayArgumentType;
import juniper.monotone.interaction.MaskDisplayType;
import juniper.monotone.interaction.PathArgumentType;
import juniper.monotone.interaction.RegionMask;
import juniper.monotone.interaction.SchematicRegionMask;
import juniper.monotone.util.MapUtil;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;

public class InteractionMask {
        public static final RequiredArgumentBuilder<FabricClientCommandSource, InteractionType> INTERACTION_ARG = ClientCommands
                        .argument("interaction", new InteractionArgumentType());
        public static final RequiredArgumentBuilder<FabricClientCommandSource, Coordinates> FROM_ARG = ClientCommands
                        .argument("from", new BlockPosArgument());
        public static final RequiredArgumentBuilder<FabricClientCommandSource, Coordinates> TO_ARG = ClientCommands
                        .argument("to", new BlockPosArgument());
        public static final RequiredArgumentBuilder<FabricClientCommandSource, Integer> INDEX_ARG = ClientCommands
                        .argument("index", IntegerArgumentType.integer(0));
        public static final RequiredArgumentBuilder<FabricClientCommandSource, MaskDisplayType> DISPLAY_ARG = ClientCommands
                        .argument("enabled", new MaskDisplayArgumentType());
        public static final RequiredArgumentBuilder<FabricClientCommandSource, String> PATH_ARG = ClientCommands
                        .argument("path", new PathArgumentType());
        public static final RequiredArgumentBuilder<FabricClientCommandSource, Coordinates> BASE_ARG = ClientCommands
                        .argument("base", new BlockPosArgument());

        public static int addCuboid(CommandContext<FabricClientCommandSource> ctx) {
                FabricClientCommandSource fccs = ctx.getSource();
                CommandSourceStack scs = new CommandSourceStack(CommandSource.NULL, fccs.getPosition(),
                                fccs.getRotation(),
                                null, PermissionSet.ALL_PERMISSIONS, null, fccs.getEntity());
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                BlockPos from = ctx.getArgument(FROM_ARG.getName(), Coordinates.class).getBlockPos(scs);
                BlockPos to = ctx.getArgument(TO_ARG.getName(), Coordinates.class).getBlockPos(scs);
                CuboidRegionMask crm = new CuboidRegionMask(from, to);
                Monotone.CONFIG.interactionMask.get(interaction).add(crm);
                fccs.sendFeedback(Component.literal(String.format("Added region %s to %s mask", crm, interaction)));
                return 1;
        }

        public static int addSchematic(CommandContext<FabricClientCommandSource> ctx) {
                FabricClientCommandSource fccs = ctx.getSource();
                CommandSourceStack scs = new CommandSourceStack(CommandSource.NULL, fccs.getPosition(),
                                fccs.getRotation(),
                                null, PermissionSet.ALL_PERMISSIONS, null, fccs.getEntity());
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                String path = StringArgumentType.getString(ctx, PATH_ARG.getName());
                BlockPos base = ctx.getArgument(BASE_ARG.getName(), Coordinates.class).getBlockPos(scs);
                SchematicRegionMask srm = null;
                try {
                        srm = new SchematicRegionMask(path, base);
                } catch (IOException e) {
                        e.printStackTrace();
                        ctx.getSource().sendFeedback(
                                        Component.literal(String.format("Unable to create schematic mask: %s", e)));
                        return -1;
                }
                Monotone.CONFIG.interactionMask.get(interaction).add(srm);
                fccs.sendFeedback(Component.literal(String.format("Added schematic %s to %s mask", srm, interaction)));
                return 1;
        }

        public static int list(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                List<RegionMask> regions = Monotone.CONFIG.interactionMask.get(interaction);
                boolean b = Monotone.CONFIG.interactionMaskEnabled.getOrDefault(interaction, false);
                ctx.getSource().sendFeedback(
                                Component.literal(String.format("%s mask is %s with regions:", interaction,
                                                b ? "enabled" : "disabled")));
                for (int i = 0; i < regions.size(); ++i) {
                        ctx.getSource().sendFeedback(Component.literal(String.format("%s: %s", i, regions.get(i))));
                }
                return regions.size();
        }

        public static int remove(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                List<RegionMask> regions = Monotone.CONFIG.interactionMask.get(interaction);
                int index = IntegerArgumentType.getInteger(ctx, INDEX_ARG.getName());
                if (index >= regions.size()) {
                        ctx.getSource()
                                        .sendFeedback(Component.literal(String.format("%s mask has no region at index %s",
                                                        interaction, index)));
                        return -1;
                }
                RegionMask rm = regions.remove(index);
                ctx.getSource().sendFeedback(Component.literal(String.format("Removed %s from %s mask", rm, interaction)));
                return 1;
        }

        public static int clear(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                List<RegionMask> regions = Monotone.CONFIG.interactionMask.get(interaction);
                int size = regions.size();
                regions.clear();
                ctx.getSource().sendFeedback(
                                Component.literal(String.format("Cleared %s regions from %s mask", size, interaction)));
                return size;
        }

        public static int enable(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                List<RegionMask> regions = Monotone.CONFIG.interactionMask.get(interaction);
                Monotone.CONFIG.interactionMaskEnabled.put(interaction, true);
                ctx.getSource()
                                .sendFeedback(Component.literal(String.format("Enabled %s mask (%s regions)", interaction,
                                                regions.size())));
                return 1;
        }

        public static int disable(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                List<RegionMask> regions = Monotone.CONFIG.interactionMask.get(interaction);
                Monotone.CONFIG.interactionMaskEnabled.put(interaction, false);
                ctx.getSource().sendFeedback(
                                Component.literal(String.format("Disabled %s mask (%s regions)", interaction,
                                                regions.size())));
                return 1;
        }

        public static int setDisplay(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, interaction, ArrayList::new);
                List<RegionMask> regions = Monotone.CONFIG.interactionMask.get(interaction);
                MaskDisplayType display = ctx.getArgument(DISPLAY_ARG.getName(), MaskDisplayType.class);
                Monotone.CONFIG.interactionMaskDisplay.put(interaction, display);
                ctx.getSource().sendFeedback(Component.literal(
                                String.format("Set %s mask display to %s (%s regions)", interaction, display,
                                                regions.size())));
                return 1;
        }

        public static int getDisplay(CommandContext<FabricClientCommandSource> ctx) {
                InteractionType interaction = ctx.getArgument(INTERACTION_ARG.getName(), InteractionType.class);
                MaskDisplayType display = Monotone.CONFIG.interactionMaskDisplay.getOrDefault(interaction,
                                MaskDisplayType.NONE);
                ctx.getSource().sendFeedback(
                                Component.literal(String.format("Displaying %s mask is %s", interaction, display)));
                return 1;
        }
}
