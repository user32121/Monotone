package juniper.monotone.render;

import java.util.ArrayList;
import java.util.List;

import juniper.monotone.pathfinding.PathFind;
import juniper.monotone.pathfinding.PathFind.Tile;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import net.minecraft.core.Vec3i;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import juniper.monotone.util.Tuple;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.Vec3;

public class PathFindDebugRenderer implements SimpleDebugRenderer {
    private List<PathFind> paths = new ArrayList<>();

    public void addPath(PathFind path) {
        paths.add(path);
    }

    @Override
    public void emitGizmos(double cameraX, double cameraY, double cameraZ, DebugValueAccess store, Frustum frustum,
            float tickProgress) {
        if (!PathFind.getShowPath()) {
            return;
        }
        for (int i = 0; i < paths.size(); ++i) {
            PathFind path = paths.get(i);
            if (path.path == null) {
                continue;
            }
            Vec3 prev = null;
            for (Tuple<Vec3i, Tile> cur : path.path) {
                Vec3 pos = Vec3.atCenterOf(cur.getA());
                if (prev != null) {
                    Gizmos.line(prev, pos, ARGB.color(255, 0, 255, 0));
                }
                prev = pos;
            }
            if (path.path.isEmpty()) {
                paths.remove(i);
                --i;
            }
        }
    }
}
