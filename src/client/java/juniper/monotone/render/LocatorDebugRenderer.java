package juniper.monotone.render;

import org.apache.commons.lang3.NotImplementedException;

import juniper.monotone.Monotone;
import juniper.monotone.command.LocatorMode;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LocatorDebugRenderer implements SimpleDebugRenderer {
    @Override
    public void emitGizmos(double cameraX, double cameraY, double cameraZ, DebugValueAccess store, Frustum frustum,
            float tickProgress) {
        if (Monotone.CONFIG.locatorMode.equals(LocatorMode.NONE)) {
            return;
        }
        double dist = Monotone.CONFIG.locatorTarget.distToCenterSqr(cameraX, cameraY, cameraZ);
        Vec3 inRangeTarget = Vec3.atCenterOf(Monotone.CONFIG.locatorTarget);
        if (dist > Monotone.CONFIG.locatorRange * Monotone.CONFIG.locatorRange) {
            Vec3 delta = Vec3.atCenterOf(Monotone.CONFIG.locatorTarget).subtract(cameraX, cameraY, cameraZ);
            delta = delta.normalize().scale(Monotone.CONFIG.locatorRange);
            inRangeTarget = delta.add(cameraX, cameraY, cameraZ);
        }
        AABB box = new AABB(inRangeTarget, inRangeTarget).inflate(0.5);

        switch (Monotone.CONFIG.locatorMode) {
            case NONE: {
                return;
            }
            case XYZ: {
                Gizmos.cuboid(box, GizmoStyle.fill(ARGB.color(127, 0, 255, 0)));
                break;
            }
            case XZ: {
                box = box.inflate(0, 1000, 0);
                Gizmos.cuboid(box, GizmoStyle.fill(ARGB.color(127, 0, 255, 0)));
                break;
            }
            default: {
                throw new NotImplementedException(Monotone.CONFIG.locatorMode.toString());
            }
        }
    }
}
