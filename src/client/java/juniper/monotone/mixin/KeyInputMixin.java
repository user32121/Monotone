package juniper.monotone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import juniper.monotone.task.InputManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

@Mixin(KeyMapping.class)
public class KeyInputMixin {
    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void isPressed(CallbackInfoReturnable<Boolean> info) {
        KeyMapping self = (KeyMapping) (Object) this;
        Options options = Minecraft.getInstance().options;
        if (InputManager.forward && self == options.keyUp) {
            info.setReturnValue(true);
        } else if (InputManager.back && self == options.keyDown) {
            info.setReturnValue(true);
        } else if (InputManager.left && self == options.keyLeft) {
            info.setReturnValue(true);
        } else if (InputManager.right && self == options.keyRight) {
            info.setReturnValue(true);
        } else if (InputManager.jump && self == options.keyJump) {
            info.setReturnValue(true);
        } else if (InputManager.sprint && self == options.keySprint) {
            info.setReturnValue(true);
        } else if (InputManager.sneak && self == options.keyShift) {
            info.setReturnValue(true);
        }
    }
}
