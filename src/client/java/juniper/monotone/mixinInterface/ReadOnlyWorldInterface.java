package juniper.monotone.mixinInterface;

import java.util.List;
import net.minecraft.core.BlockPos;
import juniper.monotone.util.Tuple;
import net.minecraft.world.level.block.state.BlockState;

public interface ReadOnlyWorldInterface {
    public void enable();

    public void disable();

    public List<Tuple<BlockPos, BlockState>> getBlockChanges();

    public void clearBlockChanges();
}
