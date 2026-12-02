package juniper.monotone.pathfinding.steps;

import java.util.Iterator;

import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Iterables;

import juniper.monotone.Monotone;
import juniper.monotone.mixin.MouseInputAccessor;
import juniper.monotone.pathfinding.GridView;
import juniper.monotone.pathfinding.PathFind.Tile.TILE_TYPE;
import juniper.monotone.task.InputManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ParkourStep implements Step {
    public Vec3i offset;

    private enum STATE {
        PREPARING, JUMPING, JUMPED
    }

    private STATE state = STATE.PREPARING;

    public ParkourStep(Vec3i offset) {
        this.offset = offset;
    }

    @Override
    public Vec3i getNewPos(GridView grid, Vec3i oldPos) throws InterruptedException {
        Vec3i newPos = oldPos.offset(offset);
        if (!grid.hasTileType(newPos.below(), TILE_TYPE.FLOOR)) {
            return null;
        }
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.ZERO.offset(oldPos), BlockPos.ZERO.offset(newPos))) {
            if ((!p.equals(oldPos.below()) && !p.equals(newPos.below()) && !grid.hasTileType(p, TILE_TYPE.EMPTY))
                    || !grid.hasTileType(p.above(), TILE_TYPE.EMPTY)
                    || !grid.hasTileType(p.above(2), TILE_TYPE.EMPTY)) {
                return null;
            }
        }
        return newPos;
    }

    @Override
    public int getCost(@Nullable Step prevStep) {
        return (int) (Math.sqrt(offset.distSqr(Vec3i.ZERO)) * 20);
    }

    @Override
    public boolean tick(Minecraft client, Vec3i destination) {
        Vec3 destinationDelta = client.player.position().subtract(Vec3.atBottomCenterOf(destination));
        float destinationDeltaAngle = Mth.degreesDifference(
                (float) Math.toDegrees(Math.atan2(destinationDelta.z, destinationDelta.x)) + 90,
                client.player.getYRot());
        switch (state) {
            case PREPARING: {
                InputManager.reset();
                InputManager.sneak = true;

                AABB bb = client.player.getBoundingBox().move(0, -0.001, 0);
                Iterator<VoxelShape> collisions = client.level.getCollisions(client.player, bb).iterator();
                if (!collisions.hasNext()) {
                    break;
                }
                Vec3 blockDelta = client.player.position().subtract(collisions.next().bounds().getCenter())
                        .with(Axis.Y, 0);
                if (Math.abs(destinationDeltaAngle) >= 1) {
                    MouseInputAccessor mia = (MouseInputAccessor) (Object) client.mouseHandler;
                    mia.setAccumulatedDX(mia.getAccumulatedDX() - destinationDeltaAngle * 2);
                }
                if (!blockDelta.closerThan(Vec3.ZERO, 0.1)) {
                    float blockDeltaAngle = Mth.degreesDifference(
                            (float) Math.toDegrees(Math.atan2(blockDelta.z, blockDelta.x)) + 90,
                            client.player.getYRot());
                    InputManager.forward = Mth.degreesDifferenceAbs(blockDeltaAngle, 0) <= 60;
                    InputManager.left = Mth.degreesDifferenceAbs(blockDeltaAngle, 90) <= 60;
                    InputManager.back = Mth.degreesDifferenceAbs(blockDeltaAngle, 180) <= 60;
                    InputManager.right = Mth.degreesDifferenceAbs(blockDeltaAngle, 270) <= 60;
                }
                if (Math.abs(destinationDeltaAngle) < 1 && blockDelta.closerThan(Vec3.ZERO, 0.1)) {
                    InputManager.reset();
                    state = STATE.JUMPING;
                }
                break;
            }
            case JUMPING: {
                InputManager.sprint = !destinationDelta.closerThan(Vec3.ZERO, 2.5);
                InputManager.forward = true;
                state = STATE.JUMPING;

                if (destinationDelta.closerThan(Vec3.ZERO, 4)) {
                    AABB bb = client.player.getBoundingBox().move(0, -0.001, 0);
                    if (!Iterables.isEmpty(client.level.getCollisions(client.player, bb))
                            && Iterables.isEmpty(client.level.getCollisions(client.player,
                                    bb.move(client.player.getDeltaMovement().scale(3))))) {
                        Monotone.LOGGER.info("jump from {}", client.player.blockPosition());
                        InputManager.jump = true;
                        state = STATE.JUMPED;
                    }
                } else {
                    // jump at last moment if jump is long
                    AABB bb = client.player.getBoundingBox().move(0, -0.001, 0);
                    if (!Iterables.isEmpty(client.level.getCollisions(client.player, bb))
                            && Iterables.isEmpty(client.level.getCollisions(client.player,
                                    bb.move(client.player.getDeltaMovement())))) {
                        Monotone.LOGGER.info("late jump from {}", client.player.blockPosition());
                        InputManager.jump = true;
                        state = STATE.JUMPED;
                    }
                }
                break;
            }
            case JUMPED: {
                if (client.player.blockPosition().atY(destination.getY()).equals(destination)
                        || client.player.onGround()) {
                    InputManager.reset();
                    InputManager.sneak = true;
                    InputManager.back = true;
                }
                if (client.player.blockPosition().equals(destination) || client.player.onGround()) {
                    InputManager.reset();
                    state = STATE.PREPARING;
                    return true;
                }
                break;
            }
            default:
                throw new NotImplementedException();
        }
        return false;
    }
}
