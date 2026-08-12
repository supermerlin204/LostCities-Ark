package merlin204.lostcitiesark;

import merlin204.lostcitiesark.api.ILostCitiesPre;
import merlin204.lostcitiesark.api.ILostCityProfileSetup;

import java.util.function.Consumer;

public class LostCitiesPreImp implements ILostCitiesPre {

    @Override
    public void registerProfileSetupCallback(Consumer<ILostCityProfileSetup> runnable) {
        LostCitiesArk.setup.profileSetups.add(runnable);
    }
}
