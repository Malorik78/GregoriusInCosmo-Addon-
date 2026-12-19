package com.mikha.gregoriuscosmo;
import com.gregtechceu.gtceu.api.fluid.store.FluidStorageKeys;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.tag.TagPrefix;
import com.gregtechceu.gtceu.data.material.GTMaterials;
import net.minecraft.data.recipes.RecipeOutput;

public class AstroRecipes {
    public static void init(RecipeOutput provider) {
        AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES.recipeBuilder("siphon_interstellar_mix")
                .circuitMeta(1)
                .outputItems(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 16)
                .outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(16000), AstroMaterials.RIFT_ETHER.getFluid(2000))
                .duration(200).EUt(GTValues.VA[GTValues.UV]).save(provider);
        AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES.recipeBuilder("siphon_solar_corona")
                .circuitMeta(2)
                .outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(FluidStorageKeys.PLASMA, 4000), AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000))
                .duration(240).EUt(GTValues.VA[GTValues.UV]).save(provider);

        AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES.recipeBuilder("lhc_positrons")
                .circuitMeta(1)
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
                .circuitMeta(1)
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
                .circuitMeta(1)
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
                .circuitMeta(1)
                .outputItems(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Naquadah, 64))
                .outputItems(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Uranium238, 64))
                .outputFluids(GTMaterials.Lava.getFluid(16000))
                .duration(100)
                .EUt(GTValues.VA[GTValues.UHV])
                .save(provider);
    }
}