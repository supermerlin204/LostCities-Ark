package merlin204.lostcitiesark.worldgen;

import merlin204.lostcitiesark.LostCitiesArk;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

public class LostTags {

    public static final ResourceLocation FOLIAGE = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "foliage");
    public static final TagKey<Block> FOLIAGE_TAG = TagKey.create(Registries.BLOCK, FOLIAGE);

    public static final ResourceLocation ROTATABLE = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "rotatable");
    public static final TagKey<Block> ROTATABLE_TAG = TagKey.create(Registries.BLOCK, ROTATABLE);

    public static final ResourceLocation EASY_BREAKABLE = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "easybreakable");
    public static final TagKey<Block> EASY_BREAKABLE_TAG = TagKey.create(Registries.BLOCK, EASY_BREAKABLE);

    public static final ResourceLocation NOT_BREAKABLE = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "notbreakable");
    public static final TagKey<Block> NOT_BREAKABLE_TAG = TagKey.create(Registries.BLOCK, NOT_BREAKABLE);

    public static final ResourceLocation LIGHTS = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "lights");
    public static final TagKey<Block> LIGHTS_TAG = TagKey.create(Registries.BLOCK, LIGHTS);

    public static final ResourceLocation NEEDSPOI = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "needspoi");
    public static final TagKey<Block> NEEDSPOI_TAG = TagKey.create(Registries.BLOCK, NEEDSPOI);

    public static final ResourceLocation NATURAL_FISH = ResourceLocation.fromNamespaceAndPath(LostCitiesArk.MODID, "natural_fish");
    public static final TagKey<EntityType<?>> NATURAL_FISH_TAG = TagKey.create(Registries.ENTITY_TYPE, NATURAL_FISH);
}
