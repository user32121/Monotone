package juniper.monotone.interaction;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum InteractionType implements StringRepresentable {
    PLACE("place"), BREAK("break");

    public static final Codec<InteractionType> CODEC;
    static {
        CODEC = StringRepresentable.fromEnum(InteractionType::values);
    }
    private final String id;

    private InteractionType(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

}
