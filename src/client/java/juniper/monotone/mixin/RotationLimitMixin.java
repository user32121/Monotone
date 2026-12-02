package juniper.monotone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import juniper.monotone.command.RotationPlane;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public abstract class RotationLimitMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void changeLookDirection(double cursorDeltaX, double cursorDeltaY, CallbackInfo info) {
        Entity self = (Entity) (Object) this;
        if (self != Minecraft.getInstance().player) {
            return;
        }
        info.cancel();
        float deltaPitch = (float) cursorDeltaY * 0.15f;
        float deltaYaw = (float) cursorDeltaX * 0.15f;
        self.setXRot(RotationPlane.limitIfSet(RotationPlane.PITCH, self.getXRot() + deltaPitch));
        self.setYRot(RotationPlane.limitIfSet(RotationPlane.YAW, self.getYRot() + deltaYaw));
        self.setXRot(Mth.clamp(self.getXRot(), -90.0f, 90.0f));
        self.xRotO = RotationPlane.limitIfSet(RotationPlane.PITCH, self.xRotO + deltaPitch);
        self.yRotO = RotationPlane.limitIfSet(RotationPlane.YAW, self.yRotO + deltaYaw);
        self.xRotO = Mth.clamp(self.xRotO, -90.0f, 90.0f);
        if (getVehicle() != null) {
            getVehicle().onPassengerTurned(self);
        }
    }

    @Accessor
    public abstract Entity getVehicle();
}
