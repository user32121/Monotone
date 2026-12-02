package juniper.monotone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import juniper.monotone.Monotone;
import juniper.monotone.command.VisibilitySetting;
import juniper.monotone.mixinInterface.FeedingInterface;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;

@Mixin(Minecraft.class)
public abstract class HighlightMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void hasOutline(Entity entity, CallbackInfoReturnable<Boolean> info) {
        if ((Object) entity instanceof FeedingInterface aea && Monotone.CONFIG.highlight.getOrDefault(VisibilitySetting.CAN_FEED, false) && !((Animal) entity).isBaby()
                && entity.level().getGameTime() - aea.getLastFed() >= AnimalEntityAccessor.getPARENT_AGE_AFTER_BREEDING()) {
            info.setReturnValue(true);
        }
        if (Monotone.CONFIG.highlightEntity.getOrDefault(entity.getType().toShortString(), false)) {
            info.setReturnValue(true);
        }
    }
}
