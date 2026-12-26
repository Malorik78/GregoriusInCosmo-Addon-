package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.fluid.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.tag.TagPrefix;
import com.gregtechceu.gtceu.data.block.GTBlocks;
import com.gregtechceu.gtceu.data.item.GTItems;
import com.gregtechceu.gtceu.data.material.GTMaterials;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import com.gregtechceu.gtceu.data.tag.CustomTags;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.world.item.Items;

public class AstroRecipes {
    public static void init(RecipeOutput provider) {
        if (AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES == null) return;

        AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES.recipeBuilder("siphon_interstellar_mix")
                .outputItems(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 16)
                .outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(16000), AstroMaterials.RIFT_ETHER.getFluid(2000))
                .duration(200).EUt(GTValues.VA[GTValues.UV]).save(provider);
        AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES.recipeBuilder("siphon_solar_corona")
                .circuitMeta(2)
                .outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(FluidStorageKeys.PLASMA, 4000), AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000))
                .duration(240).EUt(GTValues.VA[GTValues.UV]).save(provider);

        AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES.recipeBuilder("lhc_positrons")
                .inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 2000), AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(4000))
                .outputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 1000))
                .duration(160).EUt(GTValues.VA[GTValues.ZPM]).save(provider);
        AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES.recipeBuilder("lhc_higgs_boson")
                .circuitMeta(2)
                .inputItems(TagPrefix.dust, GTMaterials.Neutronium, 2)
                .inputFluids(GTMaterials.Americium.getFluid(FluidStorageKeys.PLASMA, 1000))
                .outputItems(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4)
                .duration(240).EUt(GTValues.VA[GTValues.UV]).save(provider);
        AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES.recipeBuilder("lhc_gravitons")
                .circuitMeta(3)
                .inputFluids(AstroMaterials.RIFT_ETHER.getFluid(2000), AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(FluidStorageKeys.PLASMA, 2000))
                .outputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 1000))
                .duration(200).EUt(GTValues.VA[GTValues.UV]).save(provider);
        AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES.recipeBuilder("lhc_quasar_byproduct_recycle")
                .circuitMeta(4)
                .inputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 4000))
                .outputItems(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 2)
                .outputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(1000))
                .duration(220).EUt(GTValues.VA[GTValues.UV]).save(provider);

        AstroMultiblocksBuilder.NEBULA_CONDENSER_RECIPES.recipeBuilder("condense_nebula_matter")
                .inputItems(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 32)
                .inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(16000), AstroMaterials.GRAVITON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 500))
                .outputItems(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 16)
                .outputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 8000), AstroMaterials.RELICT_CRYO_GAS.getFluid(6000))
                .duration(260).EUt(GTValues.VA[GTValues.UV]).save(provider);

        AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES.recipeBuilder("split_rocky_geoid")
                .inputItems(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 16)
                .inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 1000))
                .outputItems(TagPrefix.dust, GTMaterials.Titanium, 64)
                .outputItems(TagPrefix.dust, GTMaterials.Tungsten, 64)
                .outputItems(TagPrefix.dust, GTMaterials.Iridium, 32)
                .outputItems(TagPrefix.dust, GTMaterials.Osmium, 32)
                .duration(300).EUt(GTValues.VA[GTValues.UV]).save(provider);
        AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES.recipeBuilder("split_gas_giant")
                .circuitMeta(2)
                .inputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 8000), AstroMaterials.RELICT_CRYO_GAS.getFluid(4000))
                .outputItems(TagPrefix.dust, GTMaterials.Platinum, 64)
                .outputItems(TagPrefix.dust, GTMaterials.Naquadah, 48)
                .outputItems(TagPrefix.dust, GTMaterials.Trinium, 32)
                .duration(320).EUt(GTValues.VA[GTValues.UV]).save(provider);
        AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES.recipeBuilder("split_blue_supergiant")
                .circuitMeta(3)
                .inputItems(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4)
                .inputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 16000), AstroMaterials.GRAVITON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 2000))
                .outputItems(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 8)
                .outputItems(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 16)
                .duration(400).EUt(GTValues.VA[GTValues.UHV]).save(provider);
        AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES.recipeBuilder("split_collapsar_core")
                .circuitMeta(4)
                .inputItems(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 8)
                .inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(2000))
                .outputItems(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 4)
                .duration(480).EUt(GTValues.VA[GTValues.UHV]).save(provider);

        AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES.recipeBuilder("extract_dark_matter_t1")
                .inputItems(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4)
                .inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 2000), AstroMaterials.RELICT_CRYO_GAS.getFluid(4000))
                .outputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(2000))
                .duration(240).EUt(GTValues.VA[GTValues.UHV]).save(provider);
        AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES.recipeBuilder("extract_antimatter_t2")
                .circuitMeta(2)
                .inputItems(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 4)
                .inputItems(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 2)
                .inputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(2000), AstroMaterials.POSITRON_PLASMA.getFluid(FluidStorageKeys.PLASMA, 4000))
                .outputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000))
                .duration(300).EUt(GTValues.VA[GTValues.UHV]).save(provider);
        AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES.recipeBuilder("extract_singular_fuel_t3")
                .circuitMeta(3)
                .inputItems(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 2)
                .inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000), AstroMaterials.TACHYON_CONDENSATE.getFluid(1000))
                .outputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(2000))
                .duration(360).EUt(GTValues.VA[GTValues.UHV]).save(provider);

        AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES.recipeBuilder("quasar_burn_t1")
                .inputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(100))
                .outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 50))
                .duration(100).EUt(-GTValues.V[GTValues.UHV] * 2).save(provider);
        AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES.recipeBuilder("quasar_burn_t2")
                .inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(100))
                .outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 80))
                .duration(120).EUt(-GTValues.V[GTValues.UHV] * 4).save(provider);
        AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES.recipeBuilder("quasar_burn_t3")
                .inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(100))
                .outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(FluidStorageKeys.PLASMA, 120))
                .duration(160).EUt(-GTValues.V[GTValues.UHV] * 8).save(provider);

        PlanetaryCoreDrill.PLANETARY_CORE_DRILLING.recipeBuilder("test_planetary_core_drill")
                .outputItems(TagPrefix.dust, GTMaterials.Naquadah, 64)
                .outputItems(TagPrefix.dust, GTMaterials.Uranium238, 64)
                .outputFluids(GTMaterials.Lava.getFluid(16000))
                .duration(100)
                .EUt(GTValues.VA[GTValues.UHV])
                .save(provider);

        initGreenhouseRecipes(provider);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, GregoriusCosmoAddon.GREENHOUSE.asStack())
                .pattern("PGP")
                .pattern("SHS")
                .pattern("CMC")
                .define('P', GTItems.ELECTRIC_PUMP_HV.get())
                .define('G', Items.GLOWSTONE)
                .define('S', GTBlocks.CASING_TEMPERED_GLASS.get())
                .define('H', com.gregtechceu.gtceu.data.machine.GTMachines.HULL[GTValues.HV].getItem())
                .define('C', GTItems.CONVEYOR_MODULE_HV.get())
                .define('M', CustomTags.HV_CIRCUITS)
                .unlockedBy("has_hv_hull", InventoryChangeTrigger.TriggerInstance.hasItems(com.gregtechceu.gtceu.data.machine.GTMachines.HULL[GTValues.HV].getItem()))
                .save(provider, "gic:craft_greenhouse_controller");
    }

    private static void initGreenhouseRecipes(RecipeOutput provider) {
        if (GregoriusCosmoAddon.GREENHOUSE_RECIPES == null) return;

        addTree(provider, "oak", Items.OAK_SAPLING, Items.OAK_LOG, Items.APPLE);
        addTree(provider, "spruce", Items.SPRUCE_SAPLING, Items.SPRUCE_LOG, null);
        addTree(provider, "birch", Items.BIRCH_SAPLING, Items.BIRCH_LOG, null);
        addTree(provider, "jungle", Items.JUNGLE_SAPLING, Items.JUNGLE_LOG, null);
        addTree(provider, "acacia", Items.ACACIA_SAPLING, Items.ACACIA_LOG, null);
addTree(provider, "dark_oak", Items.DARK_OAK_SAPLING, Items.DARK_OAK_LOG, Items.APPLE);
addTree(provider, "mangrove", Items.MANGROVE_PROPAGULE, Items.MANGROVE_LOG, null);
addTree(provider, "cherry", Items.CHERRY_SAPLING, Items.CHERRY_LOG, null);
addTree(provider, "crimson", Items.CRIMSON_FUNGUS, Items.CRIMSON_STEM, Items.SHROOMLIGHT);
addTree(provider, "warped", Items.WARPED_FUNGUS, Items.WARPED_STEM, Items.SHROOMLIGHT);
// Гевея (резиновое дерево GregTech)
GregoriusCosmoAddon.GREENHOUSE_RECIPES.recipeBuilder("greenhouse_rubber_tree")
.notConsumable(GTBlocks.RUBBER_SAPLING.asItem())
.inputFluids(GTMaterials.Water.getFluid(1000))
.outputItems(GTBlocks.RUBBER_LOG.asItem(), 16)
.outputItems(GTItems.STICKY_RESIN.asItem(), 8)
.chancedOutput(GTBlocks.RUBBER_SAPLING.asStack(), 5000, 500)
.duration(600).EUt(GTValues.VA[GTValues.MV]).save(provider);
GregoriusCosmoAddon.GREENHOUSE_RECIPES.recipeBuilder("greenhouse_rubber_tree_boosted")
.notConsumable(GTBlocks.RUBBER_SAPLING.asItem())
.inputItems(Items.BONE_MEAL, 4)
.inputFluids(GTMaterials.Water.getFluid(1000))
.outputItems(GTBlocks.RUBBER_LOG.asItem(), 32)
.outputItems(GTItems.STICKY_RESIN.asItem(), 20)
.outputItems(GTBlocks.RUBBER_SAPLING.asItem(), 2)
.duration(300).EUt(GTValues.VA[GTValues.MV]).save(provider);
// Ванильные культуры
addCrop(provider, "wheat", Items.WHEAT_SEEDS, Items.WHEAT, 24);
addCrop(provider, "carrot", Items.CARROT, Items.CARROT, 24);
addCrop(provider, "potato", Items.POTATO, Items.POTATO, 24);
addCrop(provider, "beetroot", Items.BEETROOT_SEEDS, Items.BEETROOT, 24);
addCrop(provider, "sugar_cane", Items.SUGAR_CANE, Items.SUGAR_CANE, 24);
addCrop(provider, "cactus", Items.CACTUS, Items.CACTUS, 24);
addCrop(provider, "bamboo", Items.BAMBOO, Items.BAMBOO, 32);
addCrop(provider, "nether_wart", Items.NETHER_WART, Items.NETHER_WART, 16);
addCrop(provider, "pumpkin", Items.PUMPKIN_SEEDS, Items.PUMPKIN, 16);
addCrop(provider, "melon", Items.MELON_SEEDS, Items.MELON, 16);
addCrop(provider, "sweet_berries", Items.SWEET_BERRIES, Items.SWEET_BERRIES, 24);
addCrop(provider, "glow_berries", Items.GLOW_BERRIES, Items.GLOW_BERRIES, 24);
addCrop(provider, "cocoa", Items.COCOA_BEANS, Items.COCOA_BEANS, 24);
addCrop(provider, "kelp", Items.KELP, Items.KELP, 32);
}
private static void addTree(RecipeOutput provider, String name, Item sapling, Item log, Item extra) {
var b1 = GregoriusCosmoAddon.GREENHOUSE_RECIPES.recipeBuilder("greenhouse_tree_" + name)
.notConsumable(sapling)
.inputFluids(GTMaterials.Water.getFluid(1000))
.outputItems(log, 16)
.chancedOutput(sapling.getDefaultInstance(), 5000, 500)
.duration(600).EUt(GTValues.VA[GTValues.MV]);
if (extra != null) b1.chancedOutput(extra.getDefaultInstance(), 2500, 500);
b1.save(provider);
var b2 = GregoriusCosmoAddon.GREENHOUSE_RECIPES.recipeBuilder("greenhouse_tree_" + name + "_boosted")
.notConsumable(sapling)
.inputItems(Items.BONE_MEAL, 4)
.inputFluids(GTMaterials.Water.getFluid(1000))
.outputItems(log, 32)
.outputItems(sapling, 2)
.duration(300).EUt(GTValues.VA[GTValues.MV]);
if (extra != null) b2.outputItems(extra, 4);
b2.save(provider);
}
private static void addCrop(RecipeOutput provider, String name, Item seed, Item crop, int count) {
GregoriusCosmoAddon.GREENHOUSE_RECIPES.recipeBuilder("greenhouse_crop_" + name)
.notConsumable(seed)
.inputFluids(GTMaterials.Water.getFluid(500))
.outputItems(crop, count)
.duration(400).EUt(GTValues.VA[GTValues.LV]).save(provider);
GregoriusCosmoAddon.GREENHOUSE_RECIPES.recipeBuilder("greenhouse_crop_" + name + "_boosted")
.notConsumable(seed)
.inputItems(Items.BONE_MEAL, 2)
.inputFluids(GTMaterials.Water.getFluid(500))
.outputItems(crop, count * 2)
.duration(200).EUt(GTValues.VA[GTValues.LV]).save(provider);
}
}