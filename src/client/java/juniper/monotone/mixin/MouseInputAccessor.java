package juniper.monotone.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MouseInputAccessor {
    @Accessor
    public double getAccumulatedDX();

    @Accessor
    public double getAccumulatedDY();

    @Accessor
    public void setAccumulatedDX(double value);

    @Accessor
    public void setAccumulatedDY(double value);
}
