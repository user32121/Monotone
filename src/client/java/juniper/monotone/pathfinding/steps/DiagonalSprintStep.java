package juniper.monotone.pathfinding.steps;

import juniper.monotone.pathfinding.GridView;
import juniper.monotone.pathfinding.PathFind.Tile.TILE_TYPE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public class DiagonalSprintStep extends SprintStep {
    public DiagonalSprintStep(Vec3i offset) {
        super(offset);
    }

    @Override
    public Vec3i getNewPos(GridView grid, Vec3i oldPos) throws InterruptedException {
        Vec3i newPos = oldPos.offset(offset);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.ZERO.offset(oldPos), BlockPos.ZERO.offset(newPos))) {
            if (!grid.hasTileType(p, TILE_TYPE.EMPTY) || !grid.hasTileType(p.above(), TILE_TYPE.EMPTY) || !grid.hasTileType(p.below(), TILE_TYPE.FLOOR)) {
                return null;
            }
        }
        return newPos;
    }
}
