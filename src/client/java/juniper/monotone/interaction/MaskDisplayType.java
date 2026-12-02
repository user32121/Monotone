package juniper.monotone.interaction;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum MaskDisplayType implements StringRepresentable {
    NONE("none"), UNMATCHING("unmatching"), BOUNDS("bounds");

    public static final Codec<MaskDisplayType> CODEC;
    static {
        CODEC = StringRepresentable.fromEnum(MaskDisplayType::values);
    }
    private final String id;

    private MaskDisplayType(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

}