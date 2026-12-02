package juniper.monotone.pathfinding;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;

import juniper.monotone.pathfinding.PathFind.Tile;
import juniper.monotone.pathfinding.PathFind.Tile.TILE_TYPE;
import juniper.monotone.util.ArrayUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import juniper.monotone.util.Tuple;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.EmptyLevelChunk;

/**
 * Provides a way for non-render threads to access the world in a thread safe manner
 */
public class GridView {
    private final int minY, maxY; //inclusive
    private final ChunkPos start;
    private final float targetAngle;

    private Map<ChunkPos, Tuple<CountDownLatch, Tile[][][]>> chunks = new HashMap<>();
    private BlockingQueue<ChunkPos> toProcess = new LinkedBlockingQueue<>();

    public GridView(Level world, ChunkPos start, ChunkPos target) {
        this.minY = world.getMinY();
        this.maxY = world.getMinY() + world.getHeight() - 1;
        this.start = start;
        this.targetAngle = (float) Math.toDegrees(Math.atan2(target.z() - start.z(), target.x() - start.x()));
    }

    public Tile getTile(Vec3i pos) throws InterruptedException {
        if (pos.getY() < minY || pos.getY() > maxY) {
            return new Tile(TILE_TYPE.OUT_OF_BOUNDS);
        }

        ChunkPos cp = ChunkPos.containing(BlockPos.ZERO.offset(pos));
        Tuple<CountDownLatch, Tile[][][]> chunk = chunks.get(cp);

        if (chunk == null) {
            chunk = new Tuple<>(new CountDownLatch(1), null);
            chunks.put(cp, chunk);
            toProcess.add(cp);
        }
        chunk.getA().await();

        return ArrayUtil.get(chunk.getB(), pos.subtract(getMinPos(cp)));
    }

    public Vec3i getClosestReachablePos(Vec3i target) {
        Vec3i minPos = null;
        double minDistSqr = Double.POSITIVE_INFINITY;
        for (Entry<ChunkPos, Tuple<CountDownLatch, Tile[][][]>> e : chunks.entrySet()) {
            if (e.getValue().getA().getCount() != 0) {
                continue;
            }
            Tile[][][] chunk = e.getValue().getB();
            for (int x = 0; x < chunk.length; ++x) {
                for (int y = 0; y < chunk[x].length; ++y) {
                    for (int z = 0; z < chunk[x][y].length; ++z) {
                        Tile t = chunk[x][y][z];
                        BlockPos pos = getMinPos(e.getKey()).offset(x, y, z);
                        double distSqr = target.distSqr(pos);
                        if (distSqr < minDistSqr && t.cost < Integer.MAX_VALUE) {
                            minDistSqr = distSqr;
                            minPos = pos;
                        }
                    }
                }
            }
        }
        if (minPos == null) {
            throw new RuntimeException("No tiles could be found");
        }
        return minPos;
    }

    /**
     * Runs processing that needs to be done on the main (client) thread
     */
    public void processMainThread(Minecraft client) {
        ChunkPos cp = toProcess.poll();
        if (cp == null) {
            return;
        }
        Vec3i size = getMaxPos(cp).subtract(getMinPos(cp)).offset(1, 1, 1);
        Tile[][][] grid = new Tile[size.getX()][size.getY()][size.getZ()];
        if ((!radiusCheck(cp) && !angleCheck(cp)) || client.level.getChunk(cp.x(), cp.z()) instanceof EmptyLevelChunk) {
            for (BlockPos pos : BlockPos.betweenClosed(getMinPos(cp), getMaxPos(cp))) {
                ArrayUtil.set(grid, pos.subtract(getMinPos(cp)), new Tile(TILE_TYPE.OUT_OF_BOUNDS));
            }
        } else {
            for (BlockPos pos : BlockPos.betweenClosed(getMinPos(cp), getMaxPos(cp))) {
                TILE_TYPE tt = TILE_TYPE.OBSTACLE;
                if (client.level.getBlockState(pos).getCollisionShape(client.level, pos).isEmpty()) {
                    tt = TILE_TYPE.EMPTY;
                } else if (client.level.loadedAndEntityCanStandOn(pos, client.player)) {
                    tt = TILE_TYPE.FLOOR;
                }
                ArrayUtil.set(grid, pos.subtract(getMinPos(cp)), new Tile(tt));
            }
        }

        chunks.get(cp).setB(grid);
        chunks.get(cp).getA().countDown();
    }

    /**
     * @return The most negative possible BlockPos in a ChunkPos, inclusive
     */
    public BlockPos getMinPos(ChunkPos cp) {
        return cp.getWorldPosition().atY(minY);
    }

    /**
     * @return The most positive possible BlockPos in a ChunkPos, inclusive
     */
    public BlockPos getMaxPos(ChunkPos cp) {
        return new BlockPos(cp.getMaxBlockX(), maxY, cp.getMaxBlockZ());
    }

    public boolean hasTileType(Vec3i pos, TILE_TYPE type) throws InterruptedException {
        return getTile(pos).type.equals(type);
    }

    /**
     * Clear all tile data. Mainly for memory reasons.
     */
    public void clear() {
        toProcess.clear();
        chunks.clear();
    }

    private boolean angleCheck(ChunkPos cp) {
        float angle = (float) Math.toDegrees(Math.atan2(cp.z() - start.z(), cp.x() - start.x()));
        float angleBetween = Mth.degreesDifferenceAbs(targetAngle, angle);
        float searchAngle = PathFind.getSearchAngle() / 2;
        return angleBetween <= searchAngle;
    }

    private boolean radiusCheck(ChunkPos cp) {
        float sr = PathFind.getSearchRadius();
        return start.distanceSquared(cp) <= sr * sr;
    }
}
