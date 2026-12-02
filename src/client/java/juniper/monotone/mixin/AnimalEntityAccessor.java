package juniper.monotone.mixin;

import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Animal.class)
public interface AnimalEntityAccessor {
    @Accessor
    public static int getPARENT_AGE_AFTER_BREEDING() {
        throw new AssertionError("Mixin failed");
    }
}
