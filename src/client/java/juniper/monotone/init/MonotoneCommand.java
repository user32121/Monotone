package juniper.monotone.init;

import java.util.function.Function;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import juniper.monotone.Monotone;
import juniper.monotone.command.InteractionMask;
import juniper.monotone.command.LocatorMode;
import juniper.monotone.command.RotationPlane;
import juniper.monotone.command.TaskQueue;
import juniper.monotone.command.VisibilitySetting;
import juniper.monotone.pathfinding.PathFind;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class MonotoneCommand {
        public static void init() {
                makeCommand("visibility", node -> node
                                .then(VisibilitySetting.SETTING_ARG.executes(VisibilitySetting::getHighlight).then(
                                                VisibilitySetting.VALUE_ARG.executes(VisibilitySetting::setHighlight)))
                                .then(VisibilitySetting.ENTITY_TYPE_ARG.executes(VisibilitySetting::getHighlightEntity)
                                                .then(VisibilitySetting.VALUE_ARG
                                                                .executes(VisibilitySetting::setHighlightEntity))));
                makeCommand("limit", node -> node.then(RotationPlane.PLANE_ARG.executes(RotationPlane::getLimit)
                                .then(ClientCommands.literal("clear").executes(RotationPlane::clearLimit))
                                .then(RotationPlane.MIN_ARG.then(RotationPlane.MAX_ARG.executes(RotationPlane::setLimit)
                                                .then(RotationPlane.DEVIANCE_ARG
                                                                .executes(RotationPlane::setLimitWithDeviance)
                                                                .then(RotationPlane.SOFTCAP_ARG.executes(
                                                                                RotationPlane::setLimitWithDevianceSoftcap)))))));
                makeCommand("tasks",
                                node -> node.then(ClientCommands.literal("start").executes(TaskQueue::startTasks))
                                                .then(ClientCommands.literal("stop")
                                                                .executes(TaskQueue::stopTasks))
                                                .then(ClientCommands.literal("skip")
                                                                .executes(TaskQueue::skipTask))
                                                .then(ClientCommands.literal("clear")
                                                                .executes(TaskQueue::clearTasks))
                                                .then(ClientCommands.literal("view")
                                                                .executes(TaskQueue::viewTasks))
                                                .then(TaskQueue.makeInfoCommand()).then(TaskQueue.makeAddCommand()));
                makeCommand("pathfinding",
                                node -> node.then(ClientCommands.literal("notify_interval")
                                                .executes(PathFind::getNotifyInterval)
                                                .then(PathFind.INTERVAL_ARG.executes(PathFind::setNotifyInterval)))
                                                .then(ClientCommands.literal("search_radius")
                                                                .executes(PathFind::getSearchRadius)
                                                                .then(PathFind.RADIUS_ARG
                                                                                .executes(PathFind::setSearchRadius)))
                                                .then(ClientCommands.literal("search_angle")
                                                                .executes(PathFind::getSearchAngle)
                                                                .then(PathFind.ANGLE_ARG
                                                                                .executes(PathFind::setSearchAngle)))
                                                .then(ClientCommands.literal("show_path")
                                                                .executes(PathFind::getShowPath)
                                                                .then(PathFind.ENABLED_ARG
                                                                                .executes(PathFind::setShowPath))));
                makeCommand("mask", node -> node.then(InteractionMask.INTERACTION_ARG
                                .then(ClientCommands.literal("add").then(ClientCommands.literal("cuboid")
                                                .then(InteractionMask.FROM_ARG.then(InteractionMask.TO_ARG
                                                                .executes(InteractionMask::addCuboid))))
                                                .then(ClientCommands.literal("schematic").then(
                                                                InteractionMask.PATH_ARG.then(InteractionMask.BASE_ARG
                                                                                .executes(InteractionMask::addSchematic)))))
                                .then(ClientCommands.literal("remove")
                                                .then(InteractionMask.INDEX_ARG.executes(InteractionMask::remove)))
                                .then(ClientCommands.literal("list").executes(InteractionMask::list))
                                .then(ClientCommands.literal("display").executes(InteractionMask::getDisplay)
                                                .then(InteractionMask.DISPLAY_ARG
                                                                .executes(InteractionMask::setDisplay)))
                                .then(ClientCommands.literal("clear").executes(InteractionMask::clear))
                                .then(ClientCommands.literal("enable").executes(InteractionMask::enable))
                                .then(ClientCommands.literal("disable").executes(InteractionMask::disable))));
                makeCommand("locate",
                                node -> node.then(LocatorMode.XYZPOS_ARG.executes(LocatorMode::locateXYZ))
                                                .then(ClientCommands.literal("get")
                                                                .executes(LocatorMode::getTarget))
                                                .then(LocatorMode.XZPOS_ARG.executes(LocatorMode::locateXZ))
                                                .then(ClientCommands.literal("clear")
                                                                .executes(LocatorMode::clear))
                                                .then(ClientCommands.literal("range")
                                                                .executes(LocatorMode::getRange)
                                                                .then(LocatorMode.RANGE_ARG
                                                                                .executes(LocatorMode::setRange))));
        }

        private static void makeCommand(String command,
                        Function<LiteralArgumentBuilder<FabricClientCommandSource>, LiteralArgumentBuilder<FabricClientCommandSource>> buildCommand) {
                ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> dispatcher.register(
                                buildCommand.apply(ClientCommands.literal(Monotone.MODID + ":" + command))));
        }
}
