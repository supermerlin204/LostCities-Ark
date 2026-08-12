package merlin204.lostcitiesark.mixin;

import merlin204.lostcitiesark.worldgen.LostCityWorldGenSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseGeneratorSettings.class)
public abstract class NoiseGeneratorSettingsMixin {

    @Shadow
    public abstract NoiseSettings noiseSettings();

    @Shadow
    public abstract BlockState defaultFluid();

    @Inject(method = "seaLevel", at = @At("HEAD"), cancellable = true)
    private void lostcitiesArk$useConfiguredOverworldSeaLevel(CallbackInfoReturnable<Integer> callback) {
        NoiseSettings noiseSettings = noiseSettings();
        if (noiseSettings.minY() == -64
                && noiseSettings.height() == 384
                && noiseSettings.noiseSizeHorizontal() == 1
                && noiseSettings.noiseSizeVertical() == 2
                && defaultFluid().is(Blocks.WATER)) {
            callback.setReturnValue(LostCityWorldGenSettings.DEFAULT_OVERWORLD_SEA_LEVEL);
        }
    }
}
