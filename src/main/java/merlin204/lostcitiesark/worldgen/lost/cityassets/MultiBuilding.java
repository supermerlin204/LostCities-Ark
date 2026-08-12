package merlin204.lostcitiesark.worldgen.lost.cityassets;

import merlin204.lostcitiesark.api.ILostCityMultiBuilding;
import merlin204.lostcitiesark.worldgen.lost.regassets.MultiBuildingRE;
import merlin204.lostcitiesark.worldgen.lost.regassets.data.DataTools;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MultiBuilding implements ILostCityMultiBuilding {

    private final ResourceLocation name;
    private final int dimX;
    private final int dimZ;
    private final List<List<String>> buildings;
    private final Set<String> buildingSet;

    public MultiBuilding(MultiBuildingRE object) {
        name = object.getRegistryName();
        this.dimX = object.getDimX();
        this.dimZ = object.getDimZ();
        this.buildings = object.getBuildings();
        this.buildingSet = new HashSet<>();
        for (List<String> row : buildings) {
            for (String building : row) {
                if (building != null && !building.isEmpty()) {
                    buildingSet.add(building);
                }
            }
        }
    }

    @Override
    public String getBuilding(int x, int z) {
        return buildings.get(x).get(z);
    }

    @Override
    public int getDimX() {
        return dimX;
    }

    @Override
    public int getDimZ() {
        return dimZ;
    }

    @Override
    public String getName() {
        return DataTools.toName(name);
    }

    @Override
    public ResourceLocation getId() {
        return name;
    }

    public Set<String> getBuildingSet() {
        return buildingSet;
    }
}
