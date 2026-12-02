package juniper.monotone.task;

import java.util.List;

import com.google.common.base.MoreObjects;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import juniper.monotone.mixin.MouseInputAccessor;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SpinTask implements Task {
    private float rotation;
    private float targetYaw;

    public SpinTask(float rotation) {
        this.rotation = rotation;
    }

    @Override
    public void prepare(Minecraft client) {
        targetYaw = client.player.getYRot() + rotation;
    }

    @Override
    public boolean tick(Minecraft client) {
        double move = Mth.sign(targetYaw - client.player.getYRot());
        if (move != Mth.sign(rotation)) {
            return true;
        }
        MouseInputAccessor mia = (MouseInputAccessor) (Object) client.mouseHandler;
        mia.setAccumulatedDX(mia.getAccumulatedDX() + move * 30);
        //finish when rotation changes sign
        return false;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("degrees", rotation).toString();
    }

    public static class SpinTaskFactory implements TaskFactory<SpinTask> {
        public static final RequiredArgumentBuilder<FabricClientCommandSource, Float> DEGREES_ARG = ClientCommands.argument("degrees", FloatArgumentType.floatArg());

        @Override
        public String getTaskName() {
            return "spin";
        }

        @Override
        public Component getDescription() {
            return Component.literal("Spin a certain amount of degrees");
        }

        @Override
        public List<RequiredArgumentBuilder<FabricClientCommandSource, ?>> getArgs() {
            return List.of(DEGREES_ARG);
        }

        @Override
        public SpinTask makeTask(CommandContext<FabricClientCommandSource> ctx) {
            float rotation = FloatArgumentType.getFloat(ctx, DEGREES_ARG.getName());
            return new SpinTask(rotation);
        }

    }
}
