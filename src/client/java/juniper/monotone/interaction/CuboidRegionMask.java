package juniper.monotone.interaction;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import juniper.monotone.util.Tuple;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.google.common.collect.Iterators;

public class CuboidRegionMask implements RegionMask {
    public final BlockPos from, to;

    public CuboidRegionMask(BlockPos from, BlockPos to) {
        this.from = from;
        this.to = to;
        init();
    }

    @Override
    public String toString() {
        return "CuboidRegionMask [from=" + from + ", to=" + to + "]";
    }

    @Override
    public boolean contains(BlockPos pos, BlockState state) {
        return AABB.encapsulatingFullBlocks(from, to).contains(Vec3.atCenterOf(pos));
    }

    @Override
    public Tuple<BlockPos, BlockPos> getBounds() {
        return new Tuple<>(from, to);
    }

    @Override
    public Iterator<Tuple<BlockPos, BlockState>> iterator() {
        return Iterators.transform(BlockPos.betweenClosed(from, to).iterator(), bp -> new Tuple<>(bp, null));
    }

    @Override
    public void init() {
    }
}
