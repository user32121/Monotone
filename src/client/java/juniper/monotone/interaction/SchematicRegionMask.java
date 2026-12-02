package juniper.monotone.interaction;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.List;

import com.google.common.collect.Iterators;

import juniper.monotone.mixin.StructureTemplateAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import juniper.monotone.util.Tuple;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class SchematicRegionMask implements RegionMask {
    // TODO schematic transforms
    public final String path;
    public final BlockPos base;
    public transient List<StructureBlockInfo> sbis;
    public transient BlockPos from, to;

    public SchematicRegionMask(String path, BlockPos basePos) throws IOException {
        this.path = path;
        this.base = basePos;
        init();
    }

    @Override
    public Iterator<Tuple<BlockPos, BlockState>> iterator() {
        return Iterators.transform(sbis.iterator(), sbi -> new Tuple<>(sbi.pos().offset(base), sbi.state()));
    }

    @Override
    public boolean contains(BlockPos pos, BlockState state) {
        for (StructureBlockInfo sbi : sbis) {
            if (sbi.pos().offset(base).equals(pos) && (state == null || sbi.state().equals(state))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Tuple<BlockPos, BlockPos> getBounds() {
        return new Tuple<>(from, to);
    }

    @Override
    public void init() throws IOException {
        StructureTemplate st = new StructureTemplate();
        Path path2 = Paths.get("schematics", path);
        CompoundTag nbt = NbtIo.readCompressed(path2, NbtAccounter.unlimitedHeap());
        if (nbt == null) {
            throw new FileNotFoundException(String.format("Could not read file at %s", path2));
        }
        st.load(BuiltInRegistries.BLOCK, nbt);
        sbis = ((StructureTemplateAccessor) (Object) st).getPalettes().get(0).blocks();
        BoundingBox bb = st.getBoundingBox(new StructurePlaceSettings(), base);
        from = new BlockPos(bb.minX(), bb.minY(), bb.minZ());
        to = new BlockPos(bb.maxX(), bb.maxY(), bb.maxZ());
    }

    @Override
    public String toString() {
        return "SchematicRegionMask [path=" + path + ", base=" + base + "]";
    }
}
