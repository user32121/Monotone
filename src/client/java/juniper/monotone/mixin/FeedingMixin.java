package juniper.monotone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import juniper.monotone.mixinInterface.FeedingInterface;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.animal.Animal;

@Mixin(Animal.class)
public abstract class FeedingMixin implements FeedingInterface {
    public long lastFed = -1;

    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    public void handleStatus(byte status, CallbackInfo info) {
        if (status == EntityEvent.IN_LOVE_HEARTS) {
            lastFed = ((Animal) (Object) this).level().getGameTime();
        }
    }

    @Override
    public long getLastFed() {
        return lastFed;
    }
}
