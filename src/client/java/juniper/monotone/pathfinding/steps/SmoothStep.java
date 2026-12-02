package juniper.monotone.pathfinding.steps;

import org.jetbrains.annotations.Nullable;

import juniper.monotone.mixin.MouseInputAccessor;
import juniper.monotone.task.InputManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;

public interface SmoothStep extends Step {
    public Vec3i getOffset();

    @Override
    public default int getCost(@Nullable Step prevStep) {
        int smoothFactor = 0;
        if (prevStep instanceof SmoothStep ss) {
            smoothFactor = (int) (2 * getSmoothness(ss));
        }
        return (int) (10 * Math.sqrt(getOffset().distSqr(Vec3i.ZERO))) - smoothFactor;
    }

    public default double getSmoothness(SmoothStep other) {
        //dot product: the closer the angles, the higher the smoothness
        Vec3i offset1 = getOffset();
        Vec3i offset2 = other.getOffset();
        int dot = offset1.getX() * offset2.getX() + offset1.getZ() * offset2.getZ();
        double dotNorm = dot / Math.sqrt(offset1.distSqr(Vec3i.ZERO)) / Math.sqrt(offset2.distSqr(Vec3i.ZERO));
        return dotNorm;
    }

    @Override
    public default boolean tick(Minecraft client, Vec3i destination) {
        float deltaAngle = Mth.degreesDifference((float) Math.toDegrees(Math.atan2(destination.getZ() + 0.5 - client.player.getZ(), destination.getX() + 0.5 - client.player.getX())) - 90,
                client.player.getYRot());
        MouseInputAccessor mia = (MouseInputAccessor) (Object) client.mouseHandler;
        mia.setAccumulatedDX(mia.getAccumulatedDX() - deltaAngle * 2);

        InputManager.forward = Mth.degreesDifferenceAbs(deltaAngle, 0) <= 60;
        InputManager.left = Mth.degreesDifferenceAbs(deltaAngle, 90) <= 60;
        InputManager.back = Mth.degreesDifferenceAbs(deltaAngle, 180) <= 60;
        InputManager.right = Mth.degreesDifferenceAbs(deltaAngle, 270) <= 60;
        InputManager.sprint = true;

        if (client.player.blockPosition().equals(destination)) {
            return true;
        }
        return false;
    }
}
