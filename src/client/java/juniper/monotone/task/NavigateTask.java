package juniper.monotone.task;

import java.util.List;

import com.google.common.base.MoreObjects;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import juniper.monotone.mixinInterface.DebugRendererInterface;
import juniper.monotone.pathfinding.GridView;
import juniper.monotone.pathfinding.PathFind;
import juniper.monotone.pathfinding.PathFind.Tile;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;
import juniper.monotone.util.Tuple;
import net.minecraft.world.level.ChunkPos;

public class NavigateTask implements Task {
    private BlockPos target;
    private boolean fuzzy;
    private GridView grid;
    private PathFind path;

    public NavigateTask(BlockPos target, boolean fuzzy) {
        this.target = target;
        this.fuzzy = fuzzy;
    }

    @Override
    public void prepare(Minecraft client) {
        grid = new GridView(client.level, client.player.chunkPosition(), ChunkPos.containing(target));
        path = new PathFind(client.player.blockPosition(), target, grid, fuzzy);
        path.start();
        ((DebugRendererInterface) (Object) client.levelExtractor.debugRenderer).getPathFindDebugRenderer().addPath(path);
    }

    @Override
    public boolean tick(Minecraft client) {
        grid.processMainThread(client);

        Component t = path.feedback.poll();
        if (t != null) {
            client.player.sendSystemMessage(t);
        }

        // wait for pathfinding to finish
        if (path.isAlive()) {
            return false;
        }

        // follow path
        if (path.path == null || path.path.size() == 0) {
            InputManager.reset();
            return true;
        }
        Tuple<Vec3i, Tile> step = path.path.getFirst();
        boolean done = step.getB().travelUsing.tick(client, step.getA());
        if (done) {
            path.path.removeFirst();
        }

        return false;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("target", target.toShortString()).toString();
    }

    public static class NavigateTaskFactory implements TaskFactory<NavigateTask> {
        public static final RequiredArgumentBuilder<FabricClientCommandSource, ?> POS_ARG = ClientCommands
                .argument("position", BlockPosArgument.blockPos());
        public static final RequiredArgumentBuilder<FabricClientCommandSource, ?> FUZZY_ARG = ClientCommands
                .argument("fuzzy", BoolArgumentType.bool());

        @Override
        public String getTaskName() {
            return "navigate";
        }

        @Override
        public Component getDescription() {
            return Component.literal("Pathfind to a location, or to the closest possible spot if fuzzy is enabled");
        }

        @Override
        public List<RequiredArgumentBuilder<FabricClientCommandSource, ?>> getArgs() {
            return List.of(POS_ARG, FUZZY_ARG);
        }

        @Override
        public NavigateTask makeTask(CommandContext<FabricClientCommandSource> ctx) {
            FabricClientCommandSource fccs = ctx.getSource();
            CommandSourceStack scs = new CommandSourceStack(CommandSource.NULL, fccs.getPosition(),
                    fccs.getRotation(), null, PermissionSet.ALL_PERMISSIONS, null, fccs.getEntity());
            BlockPos pos = ctx.getArgument(POS_ARG.getName(), Coordinates.class).getBlockPos(scs);
            boolean fuzzy = BoolArgumentType.getBool(ctx, FUZZY_ARG.getName());
            return new NavigateTask(pos, fuzzy);
        }
    }
}
