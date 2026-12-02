package juniper.monotone.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import juniper.monotone.Monotone;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;

public enum LocatorMode {
    NONE, XYZ, XZ;

    public static final RequiredArgumentBuilder<FabricClientCommandSource, Coordinates> XYZPOS_ARG = ClientCommands
            .argument("xyz", new BlockPosArgument());
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Coordinates> XZPOS_ARG = ClientCommands
            .argument("xz", new Vec2Argument(true));
    public static final RequiredArgumentBuilder<FabricClientCommandSource, Float> RANGE_ARG = ClientCommands
            .argument("blocks", FloatArgumentType.floatArg(0));

    public static int getTarget(CommandContext<FabricClientCommandSource> ctx) {
        ctx.getSource().sendFeedback(Component.literal(
                String.format("Target is %s (%s)", Monotone.CONFIG.locatorTarget, Monotone.CONFIG.locatorMode)));
        return 1;
    }

    public static int locateXYZ(CommandContext<FabricClientCommandSource> ctx) {
        FabricClientCommandSource fccs = ctx.getSource();
        CommandSourceStack scs = new CommandSourceStack(CommandSource.NULL, fccs.getPosition(), fccs.getRotation(),
                null, PermissionSet.ALL_PERMISSIONS, null, fccs.getEntity());
        BlockPos pos = ctx.getArgument(XYZPOS_ARG.getName(), Coordinates.class).getBlockPos(scs);
        Monotone.CONFIG.locatorTarget = pos;
        Monotone.CONFIG.locatorMode = XYZ;
        ctx.getSource().sendFeedback(Component.literal(String.format("Tracking %s (xyz)", pos)));
        return 1;
    }

    public static int locateXZ(CommandContext<FabricClientCommandSource> ctx) {
        FabricClientCommandSource fccs = ctx.getSource();
        CommandSourceStack scs = new CommandSourceStack(CommandSource.NULL, fccs.getPosition(), fccs.getRotation(),
                null, PermissionSet.ALL_PERMISSIONS, null, fccs.getEntity());
        BlockPos pos = ctx.getArgument(XZPOS_ARG.getName(), Coordinates.class).getBlockPos(scs);
        Monotone.CONFIG.locatorTarget = pos;
        Monotone.CONFIG.locatorMode = XZ;
        ctx.getSource().sendFeedback(Component.literal(String.format("Tracking %s (xz)", pos)));
        return 1;
    }

    public static int clear(CommandContext<FabricClientCommandSource> ctx) {
        Monotone.CONFIG.locatorMode = NONE;
        ctx.getSource().sendFeedback(Component.literal("Cleared tracking"));
        return 1;
    }

    public static int getRange(CommandContext<FabricClientCommandSource> ctx) {
        ctx.getSource().sendFeedback(Component.literal(String.format("Range is %s", Monotone.CONFIG.locatorRange)));
        return 1;
    }

    public static int setRange(CommandContext<FabricClientCommandSource> ctx) {
        Monotone.CONFIG.locatorRange = FloatArgumentType.getFloat(ctx, RANGE_ARG.getName());
        ctx.getSource().sendFeedback(Component.literal(String.format("Set range to %s", Monotone.CONFIG.locatorRange)));
        return 1;
    }
}
