package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.material.ChemicalHelper;
import com.gregtechceu.gtceu.api.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluid.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.material.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.kind.GTRecipe;
import com.gregtechceu.gtceu.common.recipe.condition.DimensionCondition;
import com.gregtechceu.gtceu.data.material.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.GTRecipeTypes;
import com.gregtechceu.gtceu.common.recipe.builder.GTRecipeBuilder;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Consumer;

public class GicProgressionRecipes {

    private static ItemStack getPart(TagPrefix prefix, Material mat, int count) {
        ItemStack st = ChemicalHelper.get(prefix, mat, count);
        return st.isEmpty() ? new ItemStack(Items.NETHERITE_INGOT, count) : st;
    }

    private static ItemStack getGtItem(String id, int count) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("gtceu", id));
        return (item != null && item != Items.AIR) ? new ItemStack(item, count) : new ItemStack(Items.NETHER_STAR, count);
    }

    private static ItemStack getGicItem(String id, int count) {
        var entry = AstroComponentsAndCircuits.ITEMS.get(id);
        if (entry != null) return entry.asStack(count);
        return getGtItem(id, count);
    }

    private static void addDim(GTRecipeBuilder b, String dimPath) {
        b.addCondition(new DimensionCondition(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("unbound", dimPath))));
    }

    public static void registerAll(RecipeManager rm) {
        var list = new ArrayList<RecipeHolder<?>>(rm.getRecipes());
        final boolean[] changed = { false };

        RecipeOutput out = new RecipeOutput() {
            @Override
            public void accept(ResourceLocation id, Recipe<?> r, @Nullable AdvancementHolder adv, ICondition... conds) {
                list.add(new RecipeHolder<>(id, r));
                if (r instanceof GTRecipe gtr && gtr.getType() != null) {
                    gtr.getType().getLookup().addRecipe(gtr);
                }
                changed[0] = true;
            }
            @Override
            public Advancement.Builder advancement() { return Advancement.Builder.recipeAdvancement(); }
        };

        // 1. ОРБИТАЛЬНЫЙ СИФОН
        if (AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES != null) {
            var siph = AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES;

            addIfAbsent(rm, out, siph, "siphon_aboard_cryo_and_hydrogen", b -> {
                addDim(b, "aboard");
                b.circuitMeta(1)
                 .outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000))
                 .outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000))
                 .outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 16))
                 .duration(100).EUt(GTValues.VA[GTValues.HV]);
            });

            addIfAbsent(rm, out, siph, "siphon_solar_system_cryo", b -> {
                addDim(b, "solar_system");
                b.circuitMeta(1)
                 .outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000))
                 .outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(16000))
                 .outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 32))
                 .duration(100).EUt(GTValues.VA[GTValues.EV]);
            });

            addIfAbsent(rm, out, siph, "siphon_jupiter_atmosphere", b -> {
                addDim(b, "jupiter");
                b.circuitMeta(2)
                 .outputFluids(GTMaterials.Hydrogen.getFluid(32000))
                 .outputFluids(GTMaterials.Helium.getFluid(16000))
                 .outputFluids(GTMaterials.Methane.getFluid(8000))
                 .outputFluids(GTMaterials.Ammonia.getFluid(8000))
                 .duration(100).EUt(GTValues.VA[GTValues.IV]);
            });

            addIfAbsent(rm, out, siph, "siphon_saturn_atmosphere", b -> {
                addDim(b, "saturn");
                b.circuitMeta(2)
                 .outputFluids(GTMaterials.Hydrogen.getFluid(32000))
                 .outputFluids(GTMaterials.Helium.getFluid(16000))
                 .outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000))
                 .duration(100).EUt(GTValues.VA[GTValues.IV]);
            });

            addIfAbsent(rm, out, siph, "siphon_uranus_ice_giant", b -> {
                addDim(b, "uranus");
                b.circuitMeta(3)
                 .outputFluids(GTMaterials.Deuterium.getFluid(32000))
                 .outputFluids(GTMaterials.Methane.getFluid(16000))
                 .outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000))
                 .duration(100).EUt(GTValues.VA[GTValues.LuV]);
            });

            addIfAbsent(rm, out, siph, "siphon_neptune_ice_giant", b -> {
                addDim(b, "neptune");
                b.circuitMeta(3)
                 .outputFluids(GTMaterials.Tritium.getFluid(16000))
                 .outputFluids(GTMaterials.Deuterium.getFluid(32000))
                 .outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000))
                 .duration(100).EUt(GTValues.VA[GTValues.LuV]);
            });

            addIfAbsent(rm, out, siph, "siphon_low_sun_corona", b -> {
                addDim(b, "low_sun");
                b.circuitMeta(4)
                 .outputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 16000))
                 .outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(8000))
                 .duration(100).EUt(GTValues.VA[GTValues.ZPM]);
            });

            addIfAbsent(rm, out, siph, "siphon_interrift_ether", b -> {
                addDim(b, "interrift");
                b.circuitMeta(5)
                 .outputFluids(AstroMaterials.RIFT_ETHER.getFluid(16000))
                 .outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 32))
                 .duration(100).EUt(GTValues.VA[GTValues.UHV]);
            });
        }

        addIfAbsent(rm, out, GTRecipeTypes.VACUUM_RECIPES, "freeze_planetary_cryo_coolant", b -> b
                .inputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000))
                .outputFluids(AstroMaterials.PLANETARY_CRYO_COOLANT.getFluid(4000))
                .duration(100).EUt(GTValues.VA[GTValues.EV]));

        // 2. ПЛАНЕТАРНЫЙ КОПАТЕЛЬ НЕДР
        if (PlanetaryCoreDrill.PLANETARY_CORE_DRILLING != null) {
            var drill = PlanetaryCoreDrill.PLANETARY_CORE_DRILLING;
            FluidStack coolant = AstroMaterials.PLANETARY_CRYO_COOLANT.getFluid(4000);

            addIfAbsent(rm, out, drill, "core_drill_moon", b -> {
                addDim(b, "moon");
                b.inputFluids(coolant)
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Ilmenite, 2048))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.SiliconDioxide, 2048))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Aluminium, 1024))
                 .outputFluids(GTMaterials.Titanium.getFluid(16000))
                 .outputFluids(GTMaterials.Helium3.getFluid(8000))
                 .duration(100).EUt(GTValues.VA[GTValues.HV]);
            });

            addIfAbsent(rm, out, drill, "core_drill_mars", b -> {
                addDim(b, "mars");
                b.inputFluids(coolant)
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Hematite, 4096))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Magnesium, 2048))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Nickel, 1024))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Cobalt, 1024))
                 .outputFluids(GTMaterials.Steel.getFluid(16000))
                 .outputFluids(GTMaterials.CarbonDioxide.getFluid(16000))
                 .duration(100).EUt(GTValues.VA[GTValues.EV]);
            });

            addIfAbsent(rm, out, drill, "core_drill_venus", b -> {
                addDim(b, "venus");
                b.inputFluids(coolant)
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Sulfur, 4096))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Copper, 2048))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Lead, 1024))
                 .outputItems(getPart(TagPrefix.dust, GTMaterials.Bismuth, 1024))
                 .outputFluids(GTMaterials.SulfuricAcid.getFluid(32000))
.outputFluids(GTMaterials.Lava.getFluid(16000))
.duration(100).EUt(GTValues.VA[GTValues.EV]);
});
addIfAbsent(rm, out, drill, "core_drill_mercury", b -> {
addDim(b, "mercury");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.Platinum, 2048))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Osmium, 1024))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Iridium, 1024))
.outputFluids(GTMaterials.Osmiridium.getFluid(16000))
.outputFluids(GTMaterials.Mercury.getFluid(8000))
.duration(100).EUt(GTValues.VA[GTValues.IV]);
});
addIfAbsent(rm, out, drill, "core_drill_ceres", b -> {
addDim(b, "ceres");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.Carbon, 4096))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Phosphorus, 2048))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 1024))
.outputFluids(GTMaterials.Oil.getFluid(32000))
.duration(100).EUt(GTValues.VA[GTValues.IV]);
});
addIfAbsent(rm, out, drill, "core_drill_io", b -> {
addDim(b, "io");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.Sulfur, 4096))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Sodium, 2048))
.outputFluids(GTMaterials.Lava.getFluid(32000))
.duration(100).EUt(GTValues.VA[GTValues.LuV]);
});
addIfAbsent(rm, out, drill, "core_drill_europa", b -> {
addDim(b, "europa");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.Lithium, 2048))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Magnesium, 2048))
.outputFluids(GTMaterials.DistilledWater.getFluid(64000))
.duration(100).EUt(GTValues.VA[GTValues.LuV]);
});
addIfAbsent(rm, out, drill, "core_drill_titan", b -> {
addDim(b, "titan");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.RareEarth, 2048))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Carbon, 4096))
.outputFluids(GTMaterials.Methane.getFluid(32000))
.outputFluids(GTMaterials.Nitrogen.getFluid(16000))
.duration(100).EUt(GTValues.VA[GTValues.LuV]);
});
addIfAbsent(rm, out, drill, "core_drill_pluto", b -> {
addDim(b, "pluto");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.Naquadah, 4096))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Tungsten, 2048))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 1024))
.outputFluids(GTMaterials.Tritanium.getFluid(16000))
.duration(100).EUt(GTValues.VA[GTValues.ZPM]);
});
addIfAbsent(rm, out, drill, "core_drill_depths", b -> {
addDim(b, "depths");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, GTMaterials.NaquadahEnriched, 4096))
.outputItems(getPart(TagPrefix.dust, GTMaterials.Neutronium, 1024))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 512))
.outputFluids(GTMaterials.Neutronium.getFluid(16000))
.outputFluids(AstroMaterials.RIFT_ETHER.getFluid(8000))
.duration(100).EUt(GTValues.VA[GTValues.UV]);
});
addIfAbsent(rm, out, drill, "core_drill_wanderer", b -> {
addDim(b, "wanderer");
b.inputFluids(coolant)
.outputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 1024))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 1024))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 256))
.outputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(16000))
.outputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(8000))
.duration(100).EUt(GTValues.VA[GTValues.UEV]);
});
}
// 3. КОНДЕНСАТОР, РАСЩЕПИТЕЛЬ, КОЛЛАЙДЕР, ЭКСТРАКТОР И КВАЗАР
if (AstroMultiblocksBuilder.NEBULA_CONDENSER_RECIPES != null) {
addIfAbsent(rm, out, AstroMultiblocksBuilder.NEBULA_CONDENSER_RECIPES, "condense_protostellar_dust", b -> b
.inputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 16))
.inputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(4000))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 8))
.outputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(2000))
.duration(140).EUt(GTValues.VA[GTValues.IV]));
}
if (AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES != null) {
addIfAbsent(rm, out, AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES, "split_solar_corona", b -> b
.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4))
.outputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(2000))
.duration(100).EUt(GTValues.VA[GTValues.ZPM]));
}
if (AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES != null) {
addIfAbsent(rm, out, AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES, "collide_strange_matter", b -> b
.inputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4))
.inputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(2000))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 4))
.duration(120).EUt(GTValues.VA[GTValues.UV]));
}
if (AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES != null) {
addIfAbsent(rm, out, AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES, "extract_dark_matter_and_quasar_fuel", b -> b
.inputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 4))
.inputFluids(AstroMaterials.RIFT_ETHER.getFluid(4000))
.outputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(2000))
.outputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(1000))
.outputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(1000))
.duration(160).EUt(GTValues.VA[GTValues.UXV]));
}
if (AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES != null) {
addIfAbsent(rm, out, AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES, "quasar_fuel_burn", b -> b
.inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(100))
.outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(25))
.duration(20).EUt(-GTValues.V[GTValues.OpV] * 4L));
}
// 4. ТЕРМОЯДЕРНЫЕ РЕАКТОРЫ + ТУРБИНЫ
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_solar_corona_plasma", b -> b
.inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000))
.inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 4000))
.outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000))
.duration(64).EUt(GTValues.VA[GTValues.UV])
.fusionStartEU(1_200_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_positron_plasma", b -> b
.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000))
.inputFluids(GTMaterials.Oxygen.getFluid(FluidStorageKeys.PLASMA, 4000))
.outputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000))
.duration(80).EUt(GTValues.VA[GTValues.UEV])
.fusionStartEU(2_500_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_graviton_plasma", b -> b
.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000))
.inputFluids(GTMaterials.Tritanium.getFluid(1152))
.outputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(4000))
.duration(96).EUt(GTValues.VA[GTValues.UIV])
.fusionStartEU(5_000_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_hyper_argon_plasma", b -> b
.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000))
.inputFluids(GTMaterials.Argon.getFluid(FluidStorageKeys.PLASMA, 4000))
.outputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(4000))
.duration(96).EUt(GTValues.VA[GTValues.UIV])
.fusionStartEU(6_500_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_void_tachyon_plasma", b -> b
.inputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(4000))
.inputFluids(GTMaterials.Iron.getFluid(FluidStorageKeys.PLASMA, 4000))
.inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(1000))
.outputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(4000))
.duration(120).EUt(GTValues.VA[GTValues.UXV])
.fusionStartEU(14_000_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_neutron_star_shard", b -> b
.inputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(4000))
.inputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(4000))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 4))
.duration(120).EUt(GTValues.VA[GTValues.UXV])
.fusionStartEU(10_000_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_degenerate_quasar_plasma", b -> b
.inputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(8000))
.inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000))
.outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(4000))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 2))
.duration(160).EUt(GTValues.VA[GTValues.OpV])
.fusionStartEU(25_000_000_000L));
addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_solar_corona", b -> b
.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(1))
.outputFluids(GTMaterials.Helium.getFluid(1))
.duration(40).EUt(-16384L));
addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_positron", b -> b
.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(1))
.outputFluids(GTMaterials.Oxygen.getFluid(1))
.duration(80).EUt(-32768L));
addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_hyper_argon", b -> b
.inputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(1))
.outputFluids(GTMaterials.Argon.getFluid(1))
.duration(160).EUt(-65536L));
addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_void_tachyon", b -> b
.inputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(1))
.outputFluids(GTMaterials.Iron.getFluid(1))
.duration(320).EUt(-131072L));
addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_degenerate_quasar", b -> b
.inputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(1))
.outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(1))
.duration(640).EUt(-262144L));
// 5. ПЛАВКА ВСЕХ СПЛАВОВ (HV 1800K -> OpV 18000K)
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_orbital_aluminide", b -> b
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Titanium, 2))
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Aluminium, 4))
.inputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 2))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.ORBITAL_ALUMINIDE, 6))
.blastFurnaceTemp(1800).duration(160).EUt(GTValues.VA[GTValues.HV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_astro_osmiridium_steel", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.ORBITAL_ALUMINIDE, 4))
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Osmiridium, 2))
.inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(2000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 6))
.blastFurnaceTemp(3600).duration(200).EUt(GTValues.VA[GTValues.IV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_quantum_tritanium_steel", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4))
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Tritanium, 2))
.inputFluids(AstroMaterials.RIFT_ETHER.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.QUANTUM_TRITANIUM_STEEL, 6))
.blastFurnaceTemp(5400).duration(240).EUt(GTValues.VA[GTValues.ZPM]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_chrono_inconel", b -> b
.inputItems(getPart(TagPrefix.ingot, GTMaterials.HSSE, 4))
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.ORBITAL_ALUMINIDE, 2))
.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(500))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.CHRONO_INCONEL, 6))
.blastFurnaceTemp(6800).duration(220).EUt(GTValues.VA[GTValues.ZPM]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_stellar_superalloy", b -> b
.inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 4))
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Neutronium, 4))
.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 4))
.blastFurnaceTemp(12600).duration(200).EUt(GTValues.VA[GTValues.UEV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_magneto_rhenium_hastelloy", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.CHRONO_INCONEL, 4))
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Rhenium, 2))
.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.MAGNETO_RHENIUM_HASTELLOY, 6))
.blastFurnaceTemp(13200).duration(260).EUt(GTValues.VA[GTValues.UEV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_graviton_titanium", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 4))
.inputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 2))
.inputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.GRAVITON_TITANIUM, 4))
.blastFurnaceTemp(14400).duration(240).EUt(GTValues.VA[GTValues.UIV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_aether_quark_matrix", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.GRAVITON_TITANIUM, 4))
.inputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 2))
.inputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.AETHER_QUARK_MATRIX, 4))
.blastFurnaceTemp(16200).duration(280).EUt(GTValues.VA[GTValues.UXV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_quasar_iridium_monocrystal", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.MAGNETO_RHENIUM_HASTELLOY, 4))
.inputItems(getPart(TagPrefix.ingot, GTMaterials.Iridium, 4))
.inputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.QUASAR_IRIDIUM_MONOCRYSTAL, 6))
.blastFurnaceTemp(17400).duration(320).EUt(GTValues.VA[GTValues.UXV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_cosmic_infinity_alloy", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.AETHER_QUARK_MATRIX, 4))
.inputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 2))
.inputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.COSMIC_INFINITY_ALLOY, 4))
.blastFurnaceTemp(18000).duration(320).EUt(GTValues.VA[GTValues.OpV]));
// Сверхпроводники
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_chrono_neutronium_sc", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 2))
.inputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 1))
.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.CHRONO_NEUTRONIUM_SC, 4))
.blastFurnaceTemp(12600).duration(180).EUt(GTValues.VA[GTValues.UEV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_tachyon_singularity_sc", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.GRAVITON_TITANIUM, 2))
.inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(2000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.TACHYON_SINGULARITY_SC, 4))
.blastFurnaceTemp(14400).duration(200).EUt(GTValues.VA[GTValues.UIV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_void_antimatter_sc", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.AETHER_QUARK_MATRIX, 2))
.inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.VOID_ANTIMATTER_SC, 4))
.blastFurnaceTemp(16200).duration(220).EUt(GTValues.VA[GTValues.UXV]));
addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_omniversal_absolute_sc", b -> b
.inputItems(getPart(TagPrefix.ingot, AstroMaterials.COSMIC_INFINITY_ALLOY, 2))
.inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(1000))
.outputItems(getPart(TagPrefix.ingot, AstroMaterials.OMNIVERSAL_ABSOLUTE_SC, 4))
.blastFurnaceTemp(18000).duration(240).EUt(GTValues.VA[GTValues.OpV]));
// 6. КОСМИЧЕСКИЙ ЛИФТ
if (SpaceElevatorBuilder.SPACE_ELEVATOR_RECIPES != null) {
addIfAbsent(rm, out, SpaceElevatorBuilder.SPACE_ELEVATOR_RECIPES, "elevator_orbital_telemetry", b -> b
.inputItems(getGicItem("orbital_supply_capsule", 1))
.inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000))
.outputItems(getGicItem("orbital_telemetry_drive", 2))
.outputItems(getGicItem("exotic_star_core", 1))
.duration(200).EUt(GTValues.VA[GTValues.LuV]));
addIfAbsent(rm, out, SpaceElevatorBuilder.SPACE_ELEVATOR_RECIPES, "elevator_dimensional_blueprint", b -> b
.inputItems(getGicItem("orbital_supply_capsule", 4))
.inputItems(getGicItem("exotic_star_core", 2))
.inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(4000))
.outputItems(getGicItem("dimensional_blueprint", 1))
.outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 4))
.duration(300).EUt(GTValues.VA[GTValues.UV]));
}
// 7. КРАФТЫ ВСЕХ КЕЙСИНГОВ И КОНТРОЛЛЕРОВ (HV -> OpV)
var asm = GTRecipeTypes.ASSEMBLER_RECIPES;
addIfAbsent(rm, out, asm, "asm_casing_orbital_truss", b -> b
.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.ORBITAL_ALUMINIDE, 1))
.inputItems(getPart(TagPrefix.plate, AstroMaterials.ORBITAL_ALUMINIDE, 6))
.outputItems(AstroCoilsAndCasings.CASING_ORBITAL_TRUSS.asStack(2))
.duration(100).EUt(GTValues.VA[GTValues.HV]));
addIfAbsent(rm, out, asm, "asm_casing_astro_thermal", b -> b
.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 1))
.inputItems(getPart(TagPrefix.plate, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 6))
.outputItems(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.asStack(2))
.duration(120).EUt(GTValues.VA[GTValues.IV]));
addIfAbsent(rm, out, asm, "asm_casing_quantum_lithography", b -> b
.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.QUANTUM_TRITANIUM_STEEL, 1))
.inputItems(getPart(TagPrefix.plate, AstroMaterials.QUANTUM_TRITANIUM_STEEL, 6))
.outputItems(AstroCoilsAndCasings.CASING_QUANTUM_LITHOGRAPHY.asStack(2))
.duration(140).EUt(GTValues.VA[GTValues.ZPM]));
addIfAbsent(rm, out, asm, "asm_casing_gravimetric_quasar", b -> b
.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.AETHER_QUARK_MATRIX, 1))
.inputItems(getPart(TagPrefix.plate, AstroMaterials.AETHER_QUARK_MATRIX, 6))
.outputItems(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.asStack(2))
.duration(180).EUt(GTValues.VA[GTValues.UXV]));
if (AstroMultiblocksBuilder.ORBITAL_SIPHON != null) {
addIfAbsent(rm, out, asm, "ctrl_orbital_siphon", b -> b
.inputItems(AstroCoilsAndCasings.CASING_ORBITAL_TRUSS.asStack(4))
.inputItems(getGtItem("hv_electric_pump", 4))
.inputItems(getGtItem("hv_sensor", 2))
.inputItems(getPart(TagPrefix.rotor, AstroMaterials.ORBITAL_ALUMINIDE, 2))
.outputItems(AstroMultiblocksBuilder.ORBITAL_SIPHON.asStack(1))
.duration(200).EUt(GTValues.VA[GTValues.HV]));
}
if (PlanetaryCoreDrill.PLANETARY_CORE_DRILL != null) {
addIfAbsent(rm, out, asm, "ctrl_planetary_core_drill", b -> b
.inputItems(AstroCoilsAndCasings.CASING_ORBITAL_TRUSS.asStack(4))
.inputItems(getGtItem("hv_electric_motor", 4))
.inputItems(getPart(TagPrefix.gear, AstroMaterials.ORBITAL_ALUMINIDE, 4))
.inputItems(getPart(TagPrefix.plateDense, GTMaterials.Titanium, 2))
.outputItems(PlanetaryCoreDrill.PLANETARY_CORE_DRILL.asStack(1))
.duration(240).EUt(GTValues.VA[GTValues.HV]));
}
if (AstroMultiblocksBuilder.NEBULA_CONDENSER != null) {
addIfAbsent(rm, out, asm, "ctrl_nebula_condenser", b -> b
.inputItems(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.asStack(4))
.inputItems(getGtItem("iv_electric_pump", 4))
.inputItems(getGtItem("iv_field_generator", 1))
.inputItems(getPart(TagPrefix.gear, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4))
.outputItems(AstroMultiblocksBuilder.NEBULA_CONDENSER.asStack(1))
.duration(240).EUt(GTValues.VA[GTValues.IV]));
}
if (SpaceElevatorBuilder.SPACE_ELEVATOR != null) {
addIfAbsent(rm, out, asm, "ctrl_space_elevator", b -> b
.inputItems(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.asStack(6))
.inputItems(getGtItem("luv_electric_motor", 4))
.inputItems(getGtItem("luv_emitter", 2))
.inputItems(getGtItem("quantum_star", 1))
.outputItems(SpaceElevatorBuilder.SPACE_ELEVATOR.asStack(1))
.duration(300).EUt(GTValues.VA[GTValues.LuV]));
}
if (WirelessGridMultiblocks.DIMENSIONAL_RECEIVER != null) {
addIfAbsent(rm, out, asm, "ctrl_singularity_vault", b -> b
.inputItems(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.asStack(4))
.inputItems(getGtItem("luv_field_generator", 2))
.inputItems(getGtItem("quantum_star", 2))
.inputItems(getPart(TagPrefix.plateDense, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 2))
.outputItems(WirelessGridMultiblocks.DIMENSIONAL_RECEIVER.asStack(1))
.duration(300).EUt(GTValues.VA[GTValues.LuV]));
}
if (AstroMultiblocksBuilder.STELLAR_SPLITTER != null) {
addIfAbsent(rm, out, asm, "ctrl_stellar_splitter", b -> b
.inputItems(AstroCoilsAndCasings.CASING_QUANTUM_LITHOGRAPHY.asStack(4))
.inputItems(getGtItem("zpm_emitter", 4))
.inputItems(getGtItem("zpm_field_generator", 2))
.outputItems(AstroMultiblocksBuilder.STELLAR_SPLITTER.asStack(1))
.duration(320).EUt(GTValues.VA[GTValues.ZPM]));
}
if (AstroMultiblocksBuilder.HADRON_COLLIDER != null) {
addIfAbsent(rm, out, asm, "ctrl_hadron_collider", b -> b
.inputItems(AstroCoilsAndCasings.CASING_QUANTUM_LITHOGRAPHY.asStack(6))
.inputItems(getGtItem("uv_field_generator", 4))
.inputItems(getGtItem("uv_sensor", 4))
.inputItems(getGtItem("gravi_star", 2))
.outputItems(AstroMultiblocksBuilder.HADRON_COLLIDER.asStack(1))
.duration(400).EUt(GTValues.VA[GTValues.UV]));
}
if (EndgameAssemblers.COSMIC_COMPONENT_RECIPES != null) {
var compAsm = EndgameAssemblers.COSMIC_COMPONENT_RECIPES;
if (EndgameAssemblers.COSMIC_COMPONENT_ASSEMBLER != null) {
addIfAbsent(rm, out, asm, "ctrl_cosmic_component_assembler", b -> b
.inputItems(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.asStack(6))
.inputItems(getGtItem("uhv_robot_arm", 4))
.inputItems(getGtItem("uhv_conveyor_module", 4))
.inputItems(getGtItem("wetware_mainframe", 2))
.outputItems(EndgameAssemblers.COSMIC_COMPONENT_ASSEMBLER.asStack(1))
.duration(400).EUt(GTValues.VA[GTValues.UHV]));
}
if (EndgameAssemblers.QUANTUM_CIRCUIT_ASSEMBLER != null) {
addIfAbsent(rm, out, compAsm, "ctrl_quantum_circuit_assembler", b -> b
.inputItems(AstroCoilsAndCasings.CASING_GRAVITON_FIELD.asStack(6))
.inputItems(getGtItem("uev_emitter", 4))
.inputItems(getGtItem("uev_sensor", 4))
.inputItems(getGicItem("stellar_mainframe", 2))
.outputItems(EndgameAssemblers.QUANTUM_CIRCUIT_ASSEMBLER.asStack(1))
.duration(400).EUt(GTValues.VA[GTValues.UEV]));
}
if (AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR != null) {
addIfAbsent(rm, out, compAsm, "ctrl_dark_matter_extractor", b -> b
.inputItems(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.asStack(6))
.inputItems(getGtItem("uxv_field_generator", 4))
.inputItems(getGicItem("aether_mainframe", 2))
.inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000))
.outputItems(AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR.asStack(1))
.duration(400).EUt(GTValues.VA[GTValues.UXV]));
}
if (WirelessGridMultiblocks.ENERGY_MONUMENT != null) {
addIfAbsent(rm, out, compAsm, "ctrl_energy_monument", b -> b
.inputItems(getGicItem("dimensional_blueprint", 1))
.inputItems(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.asStack(6))
.inputItems(getGicItem("aether_mainframe", 2))
.inputItems(getGtItem("uxv_field_generator", 2))
.inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000))
.outputItems(WirelessGridMultiblocks.ENERGY_MONUMENT.asStack(1))
.duration(400).EUt(GTValues.VA[GTValues.UXV]));
}
if (AstroMultiblocksBuilder.QUASAR_GENERATOR != null) {
addIfAbsent(rm, out, compAsm, "ctrl_quasar_generator", b -> b
.inputItems(getGicItem("dimensional_blueprint", 2))
.inputItems(AstroCoilsAndCasings.CASING_INFINITY_SINGULARITY.asStack(8))
.inputItems(getGicItem("cosmic_infinity_mainframe", 2))
.inputItems(getGtItem("opv_field_generator", 4))
.inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(4000))
.outputItems(AstroMultiblocksBuilder.QUASAR_GENERATOR.asStack(1))
.duration(500).EUt(GTValues.VA[GTValues.OpV]));
}
}
// 8. ЭНДГЕЙМ-СБОРКА КОМПОНЕНТОВ, ПЛАТ, КАТУШЕК И БУРОВЫХ ГОЛОВОК (UEV -> OpV)
registerTierProgression(rm, out, "uev", "stellar", GTValues.UEV,
AstroMaterials.STELLAR_SUPERALLOY, AstroMaterials.CHRONO_NEUTRONIUM_SC, AstroMaterials.SOLAR_CORONA_PLASMA,
AstroCoilsAndCasings.COIL_STELLAR_SUPERALLOY.asStack(2), AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.asStack(2));
registerTierProgression(rm, out, "uiv", "graviton", GTValues.UIV,
AstroMaterials.GRAVITON_TITANIUM, AstroMaterials.TACHYON_SINGULARITY_SC, AstroMaterials.GRAVITON_PLASMA,
AstroCoilsAndCasings.COIL_GRAVITON_TITANIUM.asStack(2), AstroCoilsAndCasings.CASING_GRAVITON_FIELD.asStack(2));
registerTierProgression(rm, out, "uxv", "aether", GTValues.UXV,
AstroMaterials.AETHER_QUARK_MATRIX, AstroMaterials.VOID_ANTIMATTER_SC, AstroMaterials.DARK_MATTER_CONDENSATE,
AstroCoilsAndCasings.COIL_AETHER_QUARK.asStack(2), AstroCoilsAndCasings.CASING_DIMENSIONAL_RIFT.asStack(2));
registerTierProgression(rm, out, "opv", "cosmic_infinity", GTValues.OpV,
AstroMaterials.COSMIC_INFINITY_ALLOY, AstroMaterials.OMNIVERSAL_ABSOLUTE_SC, AstroMaterials.DEGENERATE_QUASAR_PLASMA,
AstroCoilsAndCasings.COIL_COSMIC_INFINITY.asStack(2), AstroCoilsAndCasings.CASING_INFINITY_SINGULARITY.asStack(2));
if (changed[0]) {
rm.replaceRecipes(list);
}
}
private static void registerTierProgression(RecipeManager rm, RecipeOutput out, String tKey, String pKey, int tier,
Material alloy, Material sc, Material fluid,
ItemStack coilOut, ItemStack casingOut) {
long eut = GTValues.VA[tier];
FluidStack fIn = fluid.getFluid(1000);
if (EndgameAssemblers.COSMIC_COMPONENT_RECIPES != null) {
var compType = EndgameAssemblers.COSMIC_COMPONENT_RECIPES;
addIfAbsent(rm, out, compType, tKey + "_motor", b -> b
.inputItems(getPart(TagPrefix.rodLong, alloy, 4))
.inputItems(getPart(TagPrefix.wireGtDouble, sc, 8))
.inputItems(getPart(TagPrefix.ring, alloy, 4))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_electric_motor", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_pump", b -> b
.inputItems(getGtItem(tKey + "_electric_motor", 1))
.inputItems(getPart(TagPrefix.rotor, alloy, 2))
.inputItems(getPart(TagPrefix.plate, alloy, 4))
.inputItems(getPart(TagPrefix.screw, alloy, 8))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_electric_pump", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_piston", b -> b
.inputItems(getGtItem(tKey + "_electric_motor", 1))
.inputItems(getPart(TagPrefix.plate, alloy, 4))
.inputItems(getPart(TagPrefix.gearSmall, alloy, 2))
.inputItems(getPart(TagPrefix.rod, alloy, 4))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_electric_piston", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_conveyor", b -> b
.inputItems(getGtItem(tKey + "_electric_motor", 2))
.inputItems(getPart(TagPrefix.plate, alloy, 6))
.inputItems(getPart(TagPrefix.cableGtSingle, sc, 2))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_conveyor_module", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_robot_arm", b -> b
.inputItems(getGtItem(tKey + "_electric_motor", 2))
.inputItems(getGtItem(tKey + "_electric_piston", 1))
.inputItems(getPart(TagPrefix.rodLong, alloy, 4))
.inputItems(getPart(TagPrefix.gear, alloy, 2))
.inputItems(getGicItem(pKey + "_processor", 1))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_robot_arm", 1)).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_emitter", b -> b
.inputItems(getPart(TagPrefix.rodLong, alloy, 4))
.inputItems(getPart(TagPrefix.foil, sc, 16))
.inputItems(getGicItem(pKey + "_processor", 2))
.inputItems(getGicItem("exotic_star_core", 1))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_emitter", 1)).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_sensor", b -> b
.inputItems(getPart(TagPrefix.plate, alloy, 4))
.inputItems(getPart(TagPrefix.wireFine, sc, 16))
.inputItems(getGicItem(pKey + "_processor", 2))
.inputItems(getGicItem("orbital_telemetry_drive", 1))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_sensor", 1)).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_field_generator", b -> b
.inputItems(getPart(TagPrefix.frameGt, alloy, 2))
.inputItems(getGtItem(tKey + "_emitter", 2))
.inputItems(getPart(TagPrefix.wireGtQuadruple, sc, 8))
.inputItems(getGicItem(pKey + "_supercomputer", 2))
.inputFluids(fIn).outputItems(getGtItem(tKey + "_field_generator", 1)).duration(160).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_coil_assembly", b -> b
.inputItems(getPart(TagPrefix.wireGtOctal, sc, 8))
.inputItems(getPart(TagPrefix.plateDense, alloy, 2))
.inputItems(getPart(TagPrefix.bolt, alloy, 16))
.inputFluids(fIn).outputItems(coilOut).duration(160).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_casing_assembly", b -> b
.inputItems(getPart(TagPrefix.frameGt, alloy, 1))
.inputItems(getPart(TagPrefix.plate, alloy, 6))
.inputItems(getPart(TagPrefix.screw, alloy, 12))
.inputFluids(fIn).outputItems(casingOut).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_drill_head", b -> b
.inputItems(getPart(TagPrefix.plateDense, alloy, 4))
.inputItems(getPart(TagPrefix.gear, alloy, 4))
.inputItems(getGtItem(tKey + "_electric_motor", 2))
.inputFluids(fIn).outputItems(getGicItem(tKey + "_core_drill_head", 1)).duration(160).EUt(eut));
}
if (EndgameAssemblers.QUANTUM_CIRCUIT_RECIPES != null) {
var circType = EndgameAssemblers.QUANTUM_CIRCUIT_RECIPES;
addIfAbsent(rm, out, circType, pKey + "_board", b -> b
.inputItems(getPart(TagPrefix.plate, alloy, 2))
.inputItems(getPart(TagPrefix.foil, sc, 16))
.inputFluids(fIn).outputItems(getGicItem(pKey + "_circuit_board", 2)).duration(80).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_processor", b -> b
.inputItems(getGicItem(pKey + "_circuit_board", 1))
.inputItems(getPart(TagPrefix.wireFine, sc, 16))
.inputItems(getPart(TagPrefix.bolt, alloy, 8))
.inputFluids(fIn).outputItems(getGicItem(pKey + "_processor", 2)).duration(100).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_assembly", b -> b
.inputItems(getGicItem(pKey + "_circuit_board", 2))
.inputItems(getGicItem(pKey + "_processor", 2))
.inputItems(getPart(TagPrefix.wireGtSingle, sc, 8))
.inputFluids(fIn).outputItems(getGicItem(pKey + "_assembly", 2)).duration(120).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_supercomputer", b -> b
.inputItems(getGicItem(pKey + "_circuit_board", 4))
.inputItems(getGicItem(pKey + "_assembly", 2))
.inputItems(getPart(TagPrefix.wireGtDouble, sc, 8))
.inputFluids(fIn).outputItems(getGicItem(pKey + "_supercomputer", 1)).duration(160).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_mainframe", b -> {
b.inputItems(getPart(TagPrefix.frameGt, alloy, 2))
.inputItems(getGicItem(pKey + "_supercomputer", 2))
.inputItems(getPart(TagPrefix.wireGtQuadruple, sc, 12))
.inputItems(getGicItem("orbital_telemetry_drive", 1));
if (tKey.equals("opv")) b.inputItems(getGicItem("dimensional_blueprint", 1));
b.inputFluids(fIn).outputItems(getGicItem(pKey + "_mainframe", 1)).duration(200).EUt(eut);
});
}
if (tKey.equals("uev") && EndgameAssemblers.COSMIC_COMPONENT_RECIPES != null) {
addIfAbsent(rm, out, EndgameAssemblers.COSMIC_COMPONENT_RECIPES, "craft_orbital_supply_capsule", b -> b
.inputItems(getPart(TagPrefix.plate, AstroMaterials.STELLAR_SUPERALLOY, 8))
.inputItems(getPart(TagPrefix.ring, AstroMaterials.STELLAR_SUPERALLOY, 4))
.inputItems(getGtItem("uev_electric_pump", 1))
.inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(4000))
.outputItems(getGicItem("orbital_supply_capsule", 2))
.duration(120).EUt(GTValues.VA[GTValues.UEV]));
}
}
private static void addIfAbsent(RecipeManager rm, RecipeOutput out, GTRecipeType type, String name, Consumer<GTRecipeBuilder> spec) {
ResourceLocation id = ResourceLocation.fromNamespaceAndPath("gic", type.registryName.getPath() + "/" + name);
if (rm.byKey(id).isPresent()) return;
GTRecipeBuilder builder = type.recipeBuilder(id);
spec.accept(builder);
builder.save(out);
}
}