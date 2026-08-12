package merlin204.lostcitiesark.setup;


import com.mojang.serialization.Codec;
import merlin204.lostcitiesark.LostCitiesArk;
import merlin204.lostcitiesark.worldgen.LostCityFeature;
import merlin204.lostcitiesark.worldgen.LostCitySphereFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class Registration {

    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, LostCitiesArk.MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LostCitiesArk.MODID);

    public static final Supplier<AttachmentType<Boolean>> ATTACHMENT_TYPE_SPAWNSET = ATTACHMENT_TYPES.register("spawnset", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL)
            .copyOnDeath()
            .build());

    public static void init(IEventBus bus) {
        FEATURES.register(bus);
        ATTACHMENT_TYPES.register(bus);
    }

    public static final DeferredHolder<Feature<?>, LostCityFeature> LOSTCITY_FEATURE = FEATURES.register("lostcity", LostCityFeature::new);
    public static final DeferredHolder<Feature<?>, LostCitySphereFeature> LOSTCITY_SPHERE_FEATURE = FEATURES.register("spheres", LostCitySphereFeature::new);

}
