package merlin204.lostcitiesark;

import merlin204.lostcitiesark.api.*;
import merlin204.lostcitiesark.gui.GuiLCConfig;
import merlin204.lostcitiesark.setup.Registration;
import merlin204.lostcitiesark.varia.ChunkCoord;
import merlin204.lostcitiesark.worldgen.IDimensionInfo;
import merlin204.lostcitiesark.worldgen.lost.BuildingInfo;
import merlin204.lostcitiesark.worldgen.lost.cityassets.AssetRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LostCitiesImp implements ILostCities {

    private final Map<ResourceKey<Level>, LostCityInformation> info = new ConcurrentHashMap<>();

    public void cleanUp() {
        info.clear();
    }

    @Nullable
    @Override
    public ILostCityInformation getLostInfo(Level world) {
        IDimensionInfo dimensionInfo = Registration.LOSTCITY_FEATURE.get().getDimensionInfo((WorldGenLevel) world);
        if (dimensionInfo != null) {
            return info.computeIfAbsent(world.dimension(), key -> new LostCityInformation(dimensionInfo));
        }
        return null;
    }

    @Override
    public void setOverworldProfile(String profile) {
        GuiLCConfig.selectProfile(profile, null);
    }

    public record LostCityInformation(IDimensionInfo dimensionInfo) implements ILostCityInformation {

        @Override
        public ILostChunkInfo getChunkInfo(int chunkX, int chunkZ) {
            ChunkCoord coord = new ChunkCoord(dimensionInfo.getType(), chunkX, chunkZ);
            return BuildingInfo.getBuildingInfo(coord, dimensionInfo);
        }

        @Override
        public ILostSphere getSphere(int x, int y, int z) {
            if (dimensionInfo.getProfile().isSpheres() || dimensionInfo.getProfile().isSpace()) {
                return BuildingInfo.getSphereInt(x, y, z, dimensionInfo);
            } else {
                return null;
            }
        }

        @Override
        public ILostSphere getSphere(int x, int z) {
            if (dimensionInfo.getProfile().isSpheres() || dimensionInfo.getProfile().isSpace()) {
                return BuildingInfo.getSphereInt(x, z, dimensionInfo);
            } else {
                return null;
            }
        }

        @Override
        public int getRealHeight(int level) {
            return dimensionInfo.getProfile().GROUNDLEVEL + level * 6;
        }

        @Override
        public ILostCityAssetRegistry<ILostCityBuilding> getBuildings() {
            return AssetRegistries.BUILDINGS.cast();
        }

        @Override
        public ILostCityAssetRegistry<ILostCityMultiBuilding> getMultiBuildings() {
            return AssetRegistries.MULTI_BUILDINGS.cast();
        }

        @Override
        public ILostCityAssetRegistry<ILostCityCityStyle> getCityStyles() {
            return AssetRegistries.CITYSTYLES.cast();
        }
    }
}
