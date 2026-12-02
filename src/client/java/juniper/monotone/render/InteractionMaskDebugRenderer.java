package juniper.monotone.render;

import java.util.function.Predicate;

import juniper.monotone.Monotone;
import juniper.monotone.interaction.InteractionType;
import juniper.monotone.interaction.MaskDisplayType;
import juniper.monotone.interaction.RegionMask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import juniper.monotone.util.Tuple;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class InteractionMaskDebugRenderer implements SimpleDebugRenderer {
    @Override
    public void emitGizmos(double cameraX, double cameraY, double cameraZ, DebugValueAccess store, Frustum frustum,
            float tickProgress) {
        Minecraft client = Minecraft.getInstance();
        Level world = client.level;
        for (InteractionType it : Monotone.CONFIG.interactionMask.keySet()) {
            MaskDisplayType mdt = Monotone.CONFIG.interactionMaskDisplay.getOrDefault(it, MaskDisplayType.UNMATCHING);
            Vec3 col;
            Predicate<Tuple<BlockPos, BlockState>> blockRenderPredicate;
            if (it.equals(InteractionType.BREAK)) {
                col = new Vec3(1, 0, 0);
                blockRenderPredicate = pair -> !world.getBlockState(pair.getA()).isAir();
            } else if (it.equals(InteractionType.PLACE)) {
                col = new Vec3(0, 1, 0);
                blockRenderPredicate = pair -> {
                    BlockState state = world.getBlockState(pair.getA());
                    return pair.getB() == null ? state.isAir() : state != pair.getB();
                };
            } else {
                continue;
            }
            for (RegionMask rm : Monotone.CONFIG.interactionMask.get(it)) {
                if (mdt.equals(MaskDisplayType.BOUNDS)) {
                    Tuple<BlockPos, BlockPos> bounds = rm.getBounds();
                    Gizmos.cuboid(AABB.encapsulatingFullBlocks(bounds.getA(), bounds.getB()),
                            GizmoStyle.fill(ARGB.color(0.5f, ARGB.color(col))));
                } else if (mdt.equals(MaskDisplayType.UNMATCHING)) {
                    for (Tuple<BlockPos, BlockState> pair : rm) {
                        if (blockRenderPredicate.test(pair)) {
                            Gizmos.cuboid(new AABB(pair.getA()).move(-cameraX, -cameraY, -cameraZ),
                                    GizmoStyle.fill(ARGB.color(0.5f, ARGB.color(col))));
                        }
                    }
                }
            }
        }
    }
}
