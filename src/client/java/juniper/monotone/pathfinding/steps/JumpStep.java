package juniper.monotone.pathfinding.steps;

import juniper.monotone.pathfinding.GridView;
import juniper.monotone.pathfinding.PathFind.Tile.TILE_TYPE;
import juniper.monotone.task.InputManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Vec3i;

public class JumpStep implements SmoothStep {
    public Vec3i offset;

    public JumpStep(Vec3i offset) {
        this.offset = offset;
    }

    @Override
    public Vec3i getNewPos(GridView grid, Vec3i oldPos) throws InterruptedException {
        Vec3i newPos = oldPos.offset(offset);
        if (!grid.hasTileType(oldPos.above().above(), TILE_TYPE.EMPTY) || !grid.hasTileType(newPos, TILE_TYPE.EMPTY) || !grid.hasTileType(newPos.above(), TILE_TYPE.EMPTY)
                || !grid.hasTileType(newPos.below(), TILE_TYPE.FLOOR)) {
            return null;
        }
        return newPos;
    }

    @Override
    public boolean tick(Minecraft client, Vec3i destination) {
        InputManager.jump = true;
        boolean ret = SmoothStep.super.tick(client, destination);
        if (ret) {
            InputManager.jump = false;
        }
        return ret;
    }

    @Override
    public Vec3i getOffset() {
        return offset;
    }
}
