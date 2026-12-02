package juniper.monotone.mixin;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import juniper.monotone.mixinInterface.ReadOnlyWorldInterface;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import juniper.monotone.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ClientLevel.class)
public abstract class ReadOnlyWorldMixin implements ReadOnlyWorldInterface {
    private boolean enabled = false;
    private List<Tuple<BlockPos, BlockState>> blockChanges = new ArrayList<>();

    @Override
    public void enable() {
        enabled = true;
    }

    @Override
    public void disable() {
        enabled = false;
    }

    @Override
    public List<Tuple<BlockPos, BlockState>> getBlockChanges() {
        return blockChanges;
    }

    @Override
    public void clearBlockChanges() {
        blockChanges.clear();
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
    private void setBlockState(BlockPos pos, BlockState state, int flags, int maxUpdateDepth,
            CallbackInfoReturnable<Boolean> info) {
        if (enabled) {
            blockChanges.add(new Tuple<BlockPos, BlockState>(pos, state));
            info.setReturnValue(true);
        }
    }

    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"), cancellable = true)
    private void playSound(@Nullable Entity source, double x, double y, double z, Holder<SoundEvent> sound,
            SoundSource category, float volume, float pitch, long seed, CallbackInfo info) {
        if (enabled) {
            info.cancel();
        }
    }
}
