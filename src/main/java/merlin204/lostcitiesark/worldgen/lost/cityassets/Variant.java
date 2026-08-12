package merlin204.lostcitiesark.worldgen.lost.cityassets;

import merlin204.lostcitiesark.api.ILostCityAsset;
import merlin204.lostcitiesark.varia.Tools;
import merlin204.lostcitiesark.worldgen.lost.regassets.VariantRE;
import merlin204.lostcitiesark.worldgen.lost.regassets.data.BlockEntry;
import merlin204.lostcitiesark.worldgen.lost.regassets.data.DataTools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * A block variant
 */
public class Variant implements ILostCityAsset {

    private final ResourceLocation name;
    private final List<Pair<Integer, BlockState>> blocks = new ArrayList<>();

    public Variant(VariantRE object) {
        name = object.getRegistryName();
        for (BlockEntry entry : object.getBlocks()) {
            BlockState state = Tools.stringToState(entry.block());
            blocks.add(Pair.of(entry.random(), state));
        }
    }

    @Override
    public String getName() {
        return DataTools.toName(name);
    }

    @Override
    public ResourceLocation getId() {
        return name;
    }

    public List<Pair<Integer, BlockState>> getBlocks() {
        return blocks;
    }
}