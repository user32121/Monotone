package juniper.monotone.interaction;

import net.minecraft.commands.arguments.StringRepresentableArgument;

public class MaskDisplayArgumentType extends StringRepresentableArgument<MaskDisplayType> {
    public MaskDisplayArgumentType() {
        super(MaskDisplayType.CODEC, MaskDisplayType::values);
    }
}
