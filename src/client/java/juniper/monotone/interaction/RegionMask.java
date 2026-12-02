package juniper.monotone.interaction;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import juniper.monotone.Monotone;
import juniper.monotone.mixinInterface.ReadOnlyWorldInterface;
import juniper.monotone.util.MapUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import juniper.monotone.util.Tuple;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public interface RegionMask extends Iterable<Tuple<BlockPos, BlockState>> {
    /**
     * Check if the position and state would be accepted by the mask
     * @param state the state, or null if state is not relevant (e.g. BREAK mask)
     * @return true if the state is valid at the position by the mask
     */
    public boolean contains(BlockPos pos, BlockState state);

    public Tuple<BlockPos, BlockPos> getBounds();

    /**
     * Called when deserializing to ensure nonserialized fields are initialized
     */
    public void init() throws IOException;

    public static InteractionResult checkBreakMask(Player player, Level world, InteractionHand hand, BlockPos pos, Direction direction) {
        return checkMask(pos, InteractionType.BREAK, null);
    }

    public static InteractionResult checkPlaceMask(Player player, Level world, InteractionHand hand, BlockHitResult hitResult) {
        if (!world.isClientSide()) {
            return InteractionResult.PASS;
        }
        //return early to avoid extraneous world processing
        if (!Monotone.CONFIG.interactionMaskEnabled.getOrDefault(InteractionType.PLACE, false)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand).copy();
        UseOnContext iuc = new UseOnContext(world, player, hand, stack, hitResult);
        ReadOnlyWorldInterface rowi = (ReadOnlyWorldInterface) world;
        rowi.enable();
        stack.useOn(iuc);
        rowi.disable();
        List<Tuple<BlockPos, BlockState>> changes = rowi.getBlockChanges();
        for (Tuple<BlockPos, BlockState> change : changes) {
            InteractionResult ar = checkMask(change.getA(), InteractionType.PLACE, change.getB());
            if (!ar.equals(InteractionResult.PASS)) {
                rowi.clearBlockChanges();
                return ar;
            }
        }
        rowi.clearBlockChanges();
        return InteractionResult.PASS;
    }

    public static InteractionResult checkMask(BlockPos pos, InteractionType type, BlockState state) {
        if (!Monotone.CONFIG.interactionMaskEnabled.getOrDefault(type, false)) {
            return InteractionResult.PASS;
        }
        MapUtil.ensureKey2(Monotone.CONFIG.interactionMask, type, ArrayList::new);
        List<RegionMask> rms = Monotone.CONFIG.interactionMask.get(type);
        for (RegionMask rm : rms) {
            if (rm.contains(pos, state)) {
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.FAIL;
    }
}
