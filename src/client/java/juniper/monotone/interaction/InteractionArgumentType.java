package juniper.monotone.interaction;

import net.minecraft.commands.arguments.StringRepresentableArgument;

public class InteractionArgumentType extends StringRepresentableArgument<InteractionType> {
    public InteractionArgumentType() {
        super(InteractionType.CODEC, InteractionType::values);
    }
}
