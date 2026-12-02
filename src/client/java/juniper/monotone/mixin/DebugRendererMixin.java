package juniper.monotone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import juniper.monotone.mixinInterface.DebugRendererInterface;
import juniper.monotone.render.InteractionMaskDebugRenderer;
import juniper.monotone.render.LocatorDebugRenderer;
import juniper.monotone.render.PathFindDebugRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.util.debug.DebugValueAccess;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin implements DebugRendererInterface {
    public final PathFindDebugRenderer pathFindDebugRenderer = new PathFindDebugRenderer();
    public final InteractionMaskDebugRenderer interactionMaskDebugRenderer = new InteractionMaskDebugRenderer();
    public final LocatorDebugRenderer locatorDebugRenderer = new LocatorDebugRenderer();

    @Override
    public PathFindDebugRenderer getPathFindDebugRenderer() {
        return pathFindDebugRenderer;
    }

    @Inject(method = "emitGizmos", at = @At("TAIL"))
    public void render(Frustum frustum, double cameraX, double cameraY, double cameraZ, float tickProgress,
            CallbackInfo info) {
        Minecraft minecraftClient = Minecraft.getInstance();
        DebugValueAccess store = minecraftClient.getConnection().createDebugValueAccess();
        pathFindDebugRenderer.emitGizmos(cameraX, cameraY, cameraZ, store, frustum, tickProgress);
        interactionMaskDebugRenderer.emitGizmos(cameraX, cameraY, cameraZ, store, frustum, tickProgress);
        locatorDebugRenderer.emitGizmos(cameraX, cameraY, cameraZ, store, frustum, tickProgress);
    }
}
