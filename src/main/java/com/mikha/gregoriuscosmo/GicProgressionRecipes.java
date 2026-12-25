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
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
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
    private static final java.util.Set<ResourceLocation> SEEN_IDS = new java.util.HashSet<>();

    private static ItemStack getPart(TagPrefix prefix, Material mat, int count) {
        ItemStack st = ChemicalHelper.get(prefix, mat, count);
        return st.isEmpty() ? new ItemStack(Items.NETHERITE_INGOT, count) : st;
    }

    private static ItemStack getOwnItem(String id, int count) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("gic", id));
        return (item != null && item != Items.AIR) ? new ItemStack(item, count) : new ItemStack(Items.NETHERITE_BLOCK, count);
    }

    private static ItemStack getGtItem(String id, int count) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("gtceu", id));
        return (item != null && item != Items.AIR) ? new ItemStack(item, count) : new ItemStack(Items.NETHER_STAR, count);
    }

    private static ItemStack getGicItem(String id, int count) {
        var entry = AstroComponentsAndCircuits.ITEMS.get(id);
        return entry != null ? entry.asStack(count) : getOwnItem(id, count);
    }

    private static void addDim(GTRecipeBuilder b, String dimPath) {
        b.addCondition(new DimensionCondition(ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("unbound", dimPath))));
    }

    public static void registerAll(RecipeManager rm) {
        var list = new ArrayList<RecipeHolder<?>>(rm.getRecipes());
        SEEN_IDS.clear();
        for (var h : list) SEEN_IDS.add(h.id());
        final boolean[] changed = { false };
        RecipeOutput out = new RecipeOutput() {
            @Override public void accept(ResourceLocation id, Recipe<?> r, @Nullable AdvancementHolder adv, ICondition... conds) {
                list.add(new RecipeHolder<>(id, r));
                if (r instanceof GTRecipe gtr && gtr.getType() != null) gtr.getType().getLookup().addRecipe(gtr);
                changed[0] = true;
            }
            @Override public Advancement.Builder advancement() { return Advancement.Builder.recipeAdvancement(); }
        };
        var asm = GTRecipeTypes.ASSEMBLER_RECIPES;

        addIfAbsent(rm, out, GTRecipeTypes.MIXER_RECIPES, "mix_orbital_aluminide_dust", b -> b
                .circuitMeta(3).inputItems(getPart(TagPrefix.dust, GTMaterials.Titanium, 2)).inputItems(getPart(TagPrefix.dust, GTMaterials.Aluminium, 3)).inputItems(getPart(TagPrefix.dust, GTMaterials.Magnesium, 1))
                .outputItems(getPart(TagPrefix.dust, AstroMaterials.ORBITAL_ALUMINIDE, 6)).duration(120).EUt(GTValues.VA[GTValues.HV]));

        addIfAbsent(rm, out, asm, "asm_casing_orbital_truss", b -> b
                .inputItems(getPart(TagPrefix.frameGt, AstroMaterials.ORBITAL_ALUMINIDE, 1)).inputItems(getPart(TagPrefix.plate, AstroMaterials.ORBITAL_ALUMINIDE, 6))
                .outputItems(getOwnItem("casing_orbital_truss", 2)).duration(100).EUt(GTValues.VA[GTValues.EV]));

        if (AstroMultiblocksBuilder.ORBITAL_SIPHON != null) {
            addIfAbsent(rm, out, asm, "ctrl_orbital_siphon", b -> b
                    .inputItems(getOwnItem("casing_orbital_truss", 4)).inputItems(getGtItem("ev_electric_pump", 4)).inputItems(getGtItem("ev_sensor", 2)).inputItems(getPart(TagPrefix.rotor, AstroMaterials.ORBITAL_ALUMINIDE, 2))
                    .outputItems(AstroMultiblocksBuilder.ORBITAL_SIPHON.asStack(1)).duration(200).EUt(GTValues.VA[GTValues.EV]));
        }
        if (PlanetaryCoreDrill.PLANETARY_CORE_DRILL != null) {
            addIfAbsent(rm, out, asm, "ctrl_planetary_core_drill", b -> b
                    .inputItems(getOwnItem("casing_orbital_truss", 6)).inputItems(getGtItem("iv_electric_motor", 4)).inputItems(getPart(TagPrefix.gear, AstroMaterials.ORBITAL_ALUMINIDE, 4)).inputItems(getPart(TagPrefix.plateDense, GTMaterials.TungstenSteel, 2))
                    .outputItems(PlanetaryCoreDrill.PLANETARY_CORE_DRILL.asStack(1)).duration(240).EUt(GTValues.VA[GTValues.IV]));
        }
        if (AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES != null) {
            var siph = AstroMultiblocksBuilder.ORBITAL_SIPHON_RECIPES;
            addIfAbsent(rm, out, siph, "siphon_aboard", b -> { addDim(b, "aboard"); b.circuitMeta(1).outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000)).outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000)).outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 16)).duration(100).EUt(GTValues.VA[GTValues.EV]); });
            addIfAbsent(rm, out, siph, "siphon_solar_system", b -> { addDim(b, "solar_system"); b.circuitMeta(1).outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000)).outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(16000)).outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 32)).duration(100).EUt(GTValues.VA[GTValues.IV]); });
            addIfAbsent(rm, out, siph, "siphon_jupiter", b -> { addDim(b, "jupiter"); b.circuitMeta(2).outputFluids(GTMaterials.Hydrogen.getFluid(32000)).outputFluids(GTMaterials.Helium.getFluid(16000)).outputFluids(GTMaterials.Methane.getFluid(8000)).outputFluids(GTMaterials.Ammonia.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.IV]); });
            addIfAbsent(rm, out, siph, "siphon_saturn", b -> { addDim(b, "saturn"); b.circuitMeta(2).outputFluids(GTMaterials.Hydrogen.getFluid(32000)).outputFluids(GTMaterials.Helium.getFluid(16000)).outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.IV]); });
            addIfAbsent(rm, out, siph, "siphon_uranus", b -> { addDim(b, "uranus"); b.circuitMeta(3).outputFluids(GTMaterials.Deuterium.getFluid(32000)).outputFluids(GTMaterials.Methane.getFluid(16000)).outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.LuV]); });
            addIfAbsent(rm, out, siph, "siphon_neptune", b -> { addDim(b, "neptune"); b.circuitMeta(3).outputFluids(GTMaterials.Tritium.getFluid(16000)).outputFluids(GTMaterials.Deuterium.getFluid(32000)).outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.LuV]); });
            addIfAbsent(rm, out, siph, "siphon_low_sun", b -> { addDim(b, "low_sun"); b.circuitMeta(4).outputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 16000)).outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.ZPM]); });
            addIfAbsent(rm, out, siph, "siphon_interrift", b -> { addDim(b, "interrift"); b.circuitMeta(5).outputFluids(AstroMaterials.RIFT_ETHER.getFluid(16000)).outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 32)).duration(100).EUt(GTValues.VA[GTValues.UHV]); });
        }

        addIfAbsent(rm, out, GTRecipeTypes.VACUUM_RECIPES, "freeze_planetary_cryo_coolant", b -> b
                .inputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(16000)).outputFluids(AstroMaterials.PLANETARY_CRYO_COOLANT.getFluid(4000)).duration(100).EUt(GTValues.VA[GTValues.EV]));

        if (PlanetaryCoreDrill.PLANETARY_CORE_DRILLING != null) {
            var drill = PlanetaryCoreDrill.PLANETARY_CORE_DRILLING;
            FluidStack cool = AstroMaterials.PLANETARY_CRYO_COOLANT.getFluid(4000);
            addIfAbsent(rm, out, drill, "drill_moon", b -> { addDim(b, "moon"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Ilmenite, 2048)).outputItems(getPart(TagPrefix.dust, GTMaterials.SiliconDioxide, 2048)).outputItems(getPart(TagPrefix.dust, GTMaterials.Aluminium, 1024)).outputFluids(GTMaterials.Titanium.getFluid(16000)).outputFluids(GTMaterials.Helium3.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.IV]); });
            addIfAbsent(rm, out, drill, "drill_mars", b -> { addDim(b, "mars"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Hematite, 4096)).outputItems(getPart(TagPrefix.dust, GTMaterials.Magnesium, 2048)).outputItems(getPart(TagPrefix.dust, GTMaterials.Nickel, 1024)).outputItems(getPart(TagPrefix.dust, GTMaterials.Cobalt, 1024)).outputFluids(GTMaterials.Steel.getFluid(16000)).outputFluids(GTMaterials.CarbonDioxide.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.IV]); });
            addIfAbsent(rm, out, drill, "drill_venus", b -> { addDim(b, "venus"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Sulfur, 4096)).outputItems(getPart(TagPrefix.dust, GTMaterials.Copper, 2048)).outputItems(getPart(TagPrefix.dust, GTMaterials.Lead, 1024)).outputItems(getPart(TagPrefix.dust, GTMaterials.Bismuth, 1024)).outputFluids(GTMaterials.SulfuricAcid.getFluid(32000)).outputFluids(GTMaterials.Lava.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.IV]); });
            addIfAbsent(rm, out, drill, "drill_mercury", b -> { addDim(b, "mercury"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Platinum, 2048)).outputItems(getPart(TagPrefix.dust, GTMaterials.Osmium, 1024)).outputItems(getPart(TagPrefix.dust, GTMaterials.Iridium, 1024)).outputFluids(GTMaterials.Osmiridium.getFluid(16000)).outputFluids(GTMaterials.Mercury.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.LuV]); });
            addIfAbsent(rm, out, drill, "drill_ceres", b -> { addDim(b, "ceres"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Carbon, 4096)).outputItems(getPart(TagPrefix.dust, GTMaterials.Phosphorus, 2048)).outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 1024)).outputFluids(GTMaterials.Oil.getFluid(32000)).duration(100).EUt(GTValues.VA[GTValues.LuV]); });
            addIfAbsent(rm, out, drill, "drill_titan", b -> { addDim(b, "titan"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.RareEarth, 2048)).outputItems(getPart(TagPrefix.dust, GTMaterials.Carbon, 4096)).outputFluids(GTMaterials.Methane.getFluid(32000)).outputFluids(GTMaterials.Nitrogen.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.LuV]); });
            addIfAbsent(rm, out, drill, "drill_pluto", b -> { addDim(b, "pluto"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Naquadah, 4096)).outputItems(getPart(TagPrefix.dust, GTMaterials.Tungsten, 2048)).outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 1024)).outputFluids(GTMaterials.Tritanium.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.ZPM]); });
            addIfAbsent(rm, out, drill, "drill_depths", b -> { addDim(b, "depths"); b.inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.NaquadahEnriched, 4096)).outputItems(getPart(TagPrefix.dust, GTMaterials.Neutronium, 1024)).outputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 512)).outputFluids(GTMaterials.Neutronium.getFluid(16000)).outputFluids(AstroMaterials.RIFT_ETHER.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.UV]); });
            addIfAbsent(rm, out, drill, "drill_underdeep", b -> { addDim(b, "underdeep"); b.notConsumable(getGicItem("uev_core_drill_head", 1)).inputFluids(cool).outputItems(getPart(TagPrefix.dust, GTMaterials.Neutronium, 4096)).outputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 1024)).outputFluids(AstroMaterials.RIFT_ETHER.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.UEV]); });
            addIfAbsent(rm, out, drill, "drill_eye", b -> { addDim(b, "eye"); b.notConsumable(getGicItem("uiv_core_drill_head", 1)).inputFluids(cool).outputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 2048)).outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 512)).outputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(16000)).duration(100).EUt(GTValues.VA[GTValues.UIV]); });
            addIfAbsent(rm, out, drill, "drill_forge", b -> { addDim(b, "forge"); b.notConsumable(getGicItem("uxv_core_drill_head", 1)).inputFluids(cool).outputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_INFINITY_ALLOY, 1024)).outputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.UXV]); });
            addIfAbsent(rm, out, drill, "drill_overlook", b -> { addDim(b, "overlook"); b.notConsumable(getGicItem("opv_core_drill_head", 1)).inputFluids(cool).outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 2048)).outputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.OpV]); });
        }
        if (SpaceElevatorBuilder.SPACE_ELEVATOR != null) {
            addIfAbsent(rm, out, asm, "ctrl_space_elevator", b -> b.inputItems(getOwnItem("casing_astro_thermal", 6)).inputItems(getGtItem("luv_electric_motor", 4)).inputItems(getGtItem("luv_emitter", 2)).inputItems(getGtItem("quantum_star", 1)).outputItems(SpaceElevatorBuilder.SPACE_ELEVATOR.asStack(1)).duration(300).EUt(GTValues.VA[GTValues.LuV]));
            addIfAbsent(rm, out, asm, "elevator_base_casing", b -> b.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 1)).inputItems(getPart(TagPrefix.plateDense, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 2)).outputItems(getOwnItem("space_elevator_base", 2)).duration(140).EUt(GTValues.VA[GTValues.LuV]));
            addIfAbsent(rm, out, asm, "elevator_cable_block", b -> b.inputItems(getPart(TagPrefix.wireGtOctal, GTMaterials.NiobiumTitanium, 4)).inputItems(getPart(TagPrefix.rodLong, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4)).outputItems(getOwnItem("space_elevator_cable", 4)).duration(140).EUt(GTValues.VA[GTValues.LuV]));
            addIfAbsent(rm, out, asm, "elevator_motor_block", b -> b.inputItems(getOwnItem("space_elevator_base", 1)).inputItems(getGtItem("luv_electric_motor", 2)).inputItems(getPart(TagPrefix.gear, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4)).outputItems(getOwnItem("space_elevator_motor", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
            addIfAbsent(rm, out, asm, "elevator_space_port", b -> b.inputItems(getOwnItem("space_elevator_base", 1)).inputItems(getGtItem("luv_conveyor_module", 2)).inputItems(getGtItem("luv_sensor", 1)).outputItems(getOwnItem("spaceport_floor", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
        }

        addIfAbsent(rm, out, asm, "craft_orbital_supply_capsule", b -> b.inputItems(getPart(TagPrefix.plate, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 8)).inputItems(getPart(TagPrefix.ring, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4)).inputItems(getGtItem("luv_electric_pump", 1)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(4000)).outputItems(getGicItem("orbital_supply_capsule", 2)).duration(120).EUt(GTValues.VA[GTValues.LuV]));

        if (SpaceElevatorBuilder.SPACE_ELEVATOR_RECIPES != null) {
            addIfAbsent(rm, out, SpaceElevatorBuilder.SPACE_ELEVATOR_RECIPES, "elevator_orbital_telemetry", b -> b.inputItems(getGicItem("orbital_supply_capsule", 1)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000)).outputItems(getGicItem("orbital_telemetry_drive", 2)).outputItems(getGicItem("exotic_star_core", 1)).duration(200).EUt(GTValues.VA[GTValues.LuV]));
            addIfAbsent(rm, out, SpaceElevatorBuilder.SPACE_ELEVATOR_RECIPES, "elevator_dimensional_blueprint", b -> b.inputItems(getGicItem("orbital_supply_capsule", 4)).inputItems(getGicItem("exotic_star_core", 2)).inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(4000)).outputItems(getGicItem("dimensional_blueprint", 1)).outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 4)).duration(300).EUt(GTValues.VA[GTValues.UV]));
        }

        if (WirelessGridMultiblocks.DIMENSIONAL_RECEIVER != null) {
            addIfAbsent(rm, out, asm, "ctrl_singularity_vault", b -> b.inputItems(getOwnItem("casing_astro_thermal", 4)).inputItems(getGtItem("luv_field_generator", 2)).inputItems(getGtItem("quantum_star", 2)).inputItems(getPart(TagPrefix.plateDense, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 2)).outputItems(WirelessGridMultiblocks.DIMENSIONAL_RECEIVER.asStack(1)).duration(300).EUt(GTValues.VA[GTValues.LuV]));
        }
                addIfAbsent(rm, out, asm, "craft_singularity_uplink_bus", b -> b.inputItems(getGtItem("luv_input_bus", 1)).inputItems(getGtItem("luv_emitter", 2)).inputItems(getGtItem("quantum_star", 1)).outputItems(getOwnItem("singularity_uplink_bus", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
        addIfAbsent(rm, out, asm, "craft_singularity_downlink_bus", b -> b.inputItems(getGtItem("luv_output_bus", 1)).inputItems(getGtItem("luv_sensor", 2)).inputItems(getGtItem("quantum_star", 1)).outputItems(getOwnItem("singularity_downlink_bus", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
        addIfAbsent(rm, out, asm, "craft_singularity_uplink_hatch", b -> b.inputItems(getGtItem("luv_input_hatch", 1)).inputItems(getGtItem("luv_emitter", 2)).inputItems(getGtItem("quantum_star", 1)).outputItems(getOwnItem("singularity_uplink_hatch", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
        addIfAbsent(rm, out, asm, "craft_singularity_downlink_hatch", b -> b.inputItems(getGtItem("luv_output_hatch", 1)).inputItems(getGtItem("luv_sensor", 2)).inputItems(getGtItem("quantum_star", 1)).outputItems(getOwnItem("singularity_downlink_hatch", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
        addIfAbsent(rm, out, asm, "craft_wireless_grid_terminal", b -> b.inputItems(getGtItem("luv_sensor", 2)).inputItems(getGtItem("quantum_star", 1)).inputItems(getPart(TagPrefix.plate, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4)).outputItems(getOwnItem("wireless_grid_terminal", 1)).duration(160).EUt(GTValues.VA[GTValues.LuV]));
        if (MESingularityBridge.ME_SINGULARITY_BRIDGE != null) {
            addIfAbsent(rm, out, asm, "craft_me_singularity_bridge", b -> b.inputItems(getOwnItem("casing_astro_thermal", 2)).inputItems(getGtItem("luv_field_generator", 1)).inputItems(getGtItem("quantum_star", 2)).outputItems(MESingularityBridge.ME_SINGULARITY_BRIDGE.asStack(1)).duration(200).EUt(GTValues.VA[GTValues.LuV]));
        }

        if (EndgameAssemblers.COSMIC_COMPONENT_ASSEMBLER != null) {
            addIfAbsent(rm, out, asm, "ctrl_cosmic_component_assembler", b -> b.inputItems(getOwnItem("casing_astro_thermal", 8)).inputItems(getGicItem("orbital_telemetry_drive", 4)).inputItems(getGicItem("exotic_star_core", 2)).inputItems(getGtItem("zpm_robot_arm", 4)).inputItems(getGtItem("zpm_conveyor_module", 4)).outputItems(EndgameAssemblers.COSMIC_COMPONENT_ASSEMBLER.asStack(1)).duration(360).EUt(GTValues.VA[GTValues.ZPM]));
        }
        if (EndgameAssemblers.QUANTUM_CIRCUIT_ASSEMBLER != null) {
            addIfAbsent(rm, out, asm, "ctrl_quantum_circuit_assembler", b -> b.inputItems(getOwnItem("casing_astro_thermal", 8)).inputItems(getGicItem("orbital_telemetry_drive", 4)).inputItems(getGicItem("exotic_star_core", 2)).inputItems(getGtItem("zpm_emitter", 4)).inputItems(getGtItem("zpm_sensor", 4)).outputItems(EndgameAssemblers.QUANTUM_CIRCUIT_ASSEMBLER.asStack(1)).duration(360).EUt(GTValues.VA[GTValues.ZPM]));
        }

        if (AstroMultiblocksBuilder.HADRON_COLLIDER != null) {
            addIfAbsent(rm, out, asm, "ctrl_hadron_collider", b -> b.inputItems(getOwnItem("casing_quantum_lithography", 6)).inputItems(getGtItem("zpm_field_generator", 4)).inputItems(getGtItem("zpm_sensor", 4)).inputItems(getGtItem("quantum_star", 4)).outputItems(AstroMultiblocksBuilder.HADRON_COLLIDER.asStack(1)).duration(360).EUt(GTValues.VA[GTValues.ZPM]));
        }
        if (AstroMultiblocksBuilder.NEBULA_CONDENSER != null) {
            addIfAbsent(rm, out, asm, "ctrl_nebula_condenser", b -> b.inputItems(getOwnItem("casing_quantum_lithography", 4)).inputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 8)).inputItems(getGtItem("uv_electric_pump", 4)).inputItems(getGtItem("uv_field_generator", 2)).outputItems(AstroMultiblocksBuilder.NEBULA_CONDENSER.asStack(1)).duration(360).EUt(GTValues.VA[GTValues.UV]));
        }
        if (AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR != null) {
            addIfAbsent(rm, out, asm, "ctrl_dark_matter_extractor", b -> b.inputItems(getOwnItem("casing_gravimetric_quasar", 6)).inputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 16)).inputItems(getGtItem("uhv_field_generator", 4)).inputItems(getGtItem("wetware_mainframe", 2)).outputItems(AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR.asStack(1)).duration(400).EUt(GTValues.VA[GTValues.UHV]));
        }
        if (AstroMultiblocksBuilder.STELLAR_SPLITTER != null) {
            addIfAbsent(rm, out, asm, "ctrl_stellar_splitter", b -> b.inputItems(getOwnItem("casing_stellar_containment", 8)).inputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 8)).inputItems(getGtItem("uev_emitter", 4)).inputItems(getGtItem("uev_field_generator", 4)).inputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(4000)).outputItems(AstroMultiblocksBuilder.STELLAR_SPLITTER.asStack(1)).duration(440).EUt(GTValues.VA[GTValues.UEV]));
        }
        if (AstroMultiblocksBuilder.QUASAR_GENERATOR != null) {
            addIfAbsent(rm, out, asm, "ctrl_quasar_generator", b -> b.inputItems(getGicItem("dimensional_blueprint", 2)).inputItems(getOwnItem("casing_infinity_singularity", 8)).inputItems(getGicItem("cosmic_infinity_mainframe", 2)).inputItems(getGtItem("opv_field_generator", 4)).inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(4000)).outputItems(AstroMultiblocksBuilder.QUASAR_GENERATOR.asStack(1)).duration(500).EUt(GTValues.VA[GTValues.OpV]));
        }
        if (WirelessGridMultiblocks.ENERGY_MONUMENT != null) {
addIfAbsent(rm, out, asm, "ctrl_energy_monument", b -> b.inputItems(getGicItem("orbital_telemetry_drive", 4)).inputItems(getOwnItem("casing_stellar_containment", 6)).inputItems(getGicItem("stellar_mainframe", 2)).inputItems(getGtItem("uev_field_generator", 2)).inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000)).outputItems(WirelessGridMultiblocks.ENERGY_MONUMENT.asStack(1)).duration(300).EUt(GTValues.VA[GTValues.UEV]));
}
        addIfAbsent(rm, out, asm, "craft_wireless_energy_in", b -> b.inputItems(getGtItem("uev_energy_input_hatch", 1)).inputItems(getGtItem("uev_field_generator", 1)).inputItems(getGicItem("stellar_processor", 2)).outputItems(getOwnItem("wireless_energy_input_hatch", 1)).duration(200).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, asm, "craft_wireless_energy_out", b -> b.inputItems(getGtItem("uev_energy_output_hatch", 1)).inputItems(getGtItem("uev_emitter", 2)).inputItems(getGicItem("stellar_processor", 2)).outputItems(getOwnItem("wireless_energy_output_hatch", 1)).duration(200).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, asm, "ctrl_fusion_mk4", b -> b.inputItems(getGtItem("fusion_casing_mk3", 4)).inputItems(getGtItem("uev_field_generator", 4)).inputItems(getGicItem("stellar_mainframe", 2)).inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 4000)).outputItems(getOwnItem("fusion_reactor_mk4", 1)).duration(400).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, asm, "ctrl_fusion_mk5", b -> b.inputItems(getOwnItem("fusion_reactor_mk4", 1)).inputItems(getOwnItem("casing_graviton_field", 4)).inputItems(getGtItem("uiv_field_generator", 4)).inputItems(getGicItem("graviton_mainframe", 2)).inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 8000)).outputItems(getOwnItem("fusion_reactor_mk5", 1)).duration(400).EUt(GTValues.VA[GTValues.UIV]));
        addIfAbsent(rm, out, asm, "ctrl_mega_fusion_mk1", b -> b.inputItems(getGtItem("fusion_casing_mk3", 8)).inputItems(getGtItem("uhv_field_generator", 4)).inputItems(getGtItem("wetware_mainframe", 4)).inputFluids(GTMaterials.Neutronium.getFluid(4608)).outputItems(getOwnItem("mega_fusion_mk1", 1)).duration(440).EUt(GTValues.VA[GTValues.UHV]));
        addIfAbsent(rm, out, asm, "ctrl_mega_fusion_mk2", b -> b.inputItems(getOwnItem("mega_fusion_mk1", 1)).inputItems(getOwnItem("casing_stellar_containment", 8)).inputItems(getGtItem("uev_field_generator", 4)).inputItems(getGicItem("stellar_mainframe", 4)).inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 8000)).outputItems(getOwnItem("mega_fusion_mk2", 1)).duration(480).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, asm, "ctrl_mega_fusion_mk3", b -> b.inputItems(getOwnItem("mega_fusion_mk2", 1)).inputItems(getOwnItem("casing_graviton_field", 8)).inputItems(getGtItem("uiv_field_generator", 4)).inputItems(getGicItem("graviton_mainframe", 4)).inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 16000)).outputItems(getOwnItem("mega_fusion_mk3", 1)).duration(520).EUt(GTValues.VA[GTValues.UIV]));
        if (AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES != null) {
            var col = AstroMultiblocksBuilder.HADRON_COLLIDER_RECIPES;
            addIfAbsent(rm, out, col, "collide_higgs_and_strange", b -> b.inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 8)).inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000)).outputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4)).outputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 2)).duration(140).EUt(GTValues.VA[GTValues.ZPM]));
            addIfAbsent(rm, out, col, "collide_singularity_core", b -> b.inputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 4)).inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000)).duration(160).EUt(GTValues.VA[GTValues.UHV]));
        }
        if (AstroMultiblocksBuilder.NEBULA_CONDENSER_RECIPES != null) {
            var neb = AstroMultiblocksBuilder.NEBULA_CONDENSER_RECIPES;
            addIfAbsent(rm, out, neb, "condense_relict_cryo_gas", b -> b.inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000)).inputFluids(GTMaterials.Helium.getFluid(4000)).outputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(8000)).duration(100).EUt(GTValues.VA[GTValues.UV]));
            addIfAbsent(rm, out, neb, "condense_ionized_stellar_plasma", b -> b.inputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4)).inputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(8000)).outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 16)).outputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(4000)).duration(140).EUt(GTValues.VA[GTValues.UV]));
        }
        if (AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES != null) {
            var dme = AstroMultiblocksBuilder.DARK_MATTER_EXTRACTOR_RECIPES;
            addIfAbsent(rm, out, dme, "extract_dark_matter_and_quasar_fuel", b -> b.inputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 4)).inputFluids(AstroMaterials.RIFT_ETHER.getFluid(4000)).outputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(4000)).outputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000)).outputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(1000)).duration(160).EUt(GTValues.VA[GTValues.UHV]));
            addIfAbsent(rm, out, dme, "synthesize_singular_quasar_fuel", b -> b.inputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 2)).inputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(4000)).inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000)).outputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(4000)).duration(200).EUt(GTValues.VA[GTValues.UXV]));
        }
        if (AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES != null) {
            var split = AstroMultiblocksBuilder.STELLAR_SPLITTER_RECIPES;
            addIfAbsent(rm, out, split, "star_0_test_ignition", b -> b.circuitMeta(0).inputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 16)).inputFluids(GTMaterials.DistilledWater.getFluid(1000)).outputItems(getPart(TagPrefix.dust, GTMaterials.Copper, 64)).outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(1000)).duration(200).EUt(GTValues.VA[GTValues.HV]));
            addIfAbsent(rm, out, split, "star_1_red_dwarf", b -> b.circuitMeta(1).inputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 1024)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(2_000_000)).inputFluids(GTMaterials.Helium.getFluid(1_000_000)).outputItems(getPart(TagPrefix.dust, GTMaterials.Copper, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Tin, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Iron, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Gold, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Silver, 8192)).outputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 2048)).outputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 8_000_000)).outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4_000_000)).duration(3600).EUt(GTValues.VA[GTValues.UEV]));
            addIfAbsent(rm, out, split, "star_2_yellow_dwarf", b -> b.circuitMeta(2).inputItems(getPart(TagPrefix.dust, AstroMaterials.COSMIC_DUST, 2048)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(4_000_000)).inputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(2_000_000)).outputItems(getPart(TagPrefix.dust, GTMaterials.Titanium, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Aluminium, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Chromium, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Nickel, 8192)).outputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 2048)).outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(12_000_000)).outputFluids(GTMaterials.Oxygen.getFluid(FluidStorageKeys.PLASMA, 8_000_000)).outputFluids(GTMaterials.Nitrogen.getFluid(FluidStorageKeys.PLASMA, 4_000_000)).duration(4200).EUt(GTValues.VA[GTValues.UEV]));
            addIfAbsent(rm, out, split, "star_3_white_dwarf", b -> b.circuitMeta(3).inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 4096)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8_000_000)).inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4_000_000)).outputItems(getPart(TagPrefix.dust, GTMaterials.Tungsten, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Platinum, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Osmium, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Iridium, 8192)).outputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 4096)).outputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(16_000_000)).outputFluids(GTMaterials.Argon.getFluid(FluidStorageKeys.PLASMA, 8_000_000)).outputFluids(GTMaterials.Iron.getFluid(FluidStorageKeys.PLASMA, 4_000_000)).duration(4800).EUt(GTValues.VA[GTValues.UIV]));
            addIfAbsent(rm, out, split, "star_4_blue_supergiant", b -> b.circuitMeta(4).inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 8192)).inputItems(getGicItem("exotic_star_core", 16)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(16_000_000)).inputFluids(AstroMaterials.RELICT_CRYO_GAS.getFluid(4_000_000)).outputItems(getPart(TagPrefix.dust, GTMaterials.Uranium238, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Plutonium241, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Naquadah, 16384)).outputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 4096)).outputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(24_000_000)).outputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(16_000_000)).outputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(8_000_000)).duration(5400).EUt(GTValues.VA[GTValues.UIV]));
            addIfAbsent(rm, out, split, "star_5_neutron_pulsar", b -> b.circuitMeta(5).inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 16384)).inputItems(getGicItem("exotic_star_core", 32)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(32_000_000)).inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(8_000_000)).outputItems(getPart(TagPrefix.dust, GTMaterials.NaquadahEnriched, 16384)).outputItems(getPart(TagPrefix.dust, GTMaterials.Naquadria, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Tritanium, 8192)).outputItems(getPart(TagPrefix.dust, GTMaterials.Neutronium, 8192)).outputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 4096)).outputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(32_000_000)).outputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(16_000_000)).outputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(8_000_000)).duration(6000).EUt(GTValues.VA[GTValues.UXV]));
            addIfAbsent(rm, out, split, "star_6_hypernova_singularity", b -> b.circuitMeta(6).inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 32768)).inputItems(getGicItem("exotic_star_core", 64)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(64_000_000)).inputFluids(AstroMaterials.RIFT_ETHER.getFluid(16_000_000)).outputItems(getPart(TagPrefix.dust, GTMaterials.Neutronium, 32768)).outputItems(getPart(TagPrefix.dust, GTMaterials.Tritanium, 16384)).outputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 8192)).outputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 4096)).outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(64_000_000)).outputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(32_000_000)).outputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(16_000_000)).outputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(8_000_000)).duration(6000).EUt(GTValues.VA[GTValues.OpV]));
        }
        if (AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES != null) {
            addIfAbsent(rm, out, AstroMultiblocksBuilder.QUASAR_GENERATOR_RECIPES, "quasar_fuel_burn", b -> b.inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(100)).outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(25)).duration(20).EUt(-GTValues.V[GTValues.OpV] * 4L));
        }
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_astro_osmiridium_steel", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.ORBITAL_ALUMINIDE, 4)).inputItems(getPart(TagPrefix.ingot, GTMaterials.Osmiridium, 2)).inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(2000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 6)).blastFurnaceTemp(3600).duration(200).EUt(GTValues.VA[GTValues.IV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_quantum_tritanium_steel", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 4)).inputItems(getPart(TagPrefix.ingot, GTMaterials.Tritanium, 2)).inputFluids(AstroMaterials.RIFT_ETHER.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.QUANTUM_TRITANIUM_STEEL, 6)).blastFurnaceTemp(5400).duration(240).EUt(GTValues.VA[GTValues.ZPM]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_chrono_inconel", b -> b.inputItems(getPart(TagPrefix.ingot, GTMaterials.HSSE, 4)).inputItems(getPart(TagPrefix.ingot, AstroMaterials.ORBITAL_ALUMINIDE, 2)).inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(500)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.CHRONO_INCONEL, 6)).blastFurnaceTemp(6800).duration(220).EUt(GTValues.VA[GTValues.ZPM]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_stellar_superalloy", b -> b.inputItems(getPart(TagPrefix.dust, AstroMaterials.PROTOSTELLAR_DUST, 4)).inputItems(getPart(TagPrefix.ingot, GTMaterials.Neutronium, 4)).inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 4)).blastFurnaceTemp(10800).duration(200).EUt(GTValues.VA[GTValues.UHV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_chrono_neutronium_sc", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 2)).inputItems(getPart(TagPrefix.dust, AstroMaterials.NEUTRON_STAR_SHARD, 1)).inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.CHRONO_NEUTRONIUM_SC, 4)).blastFurnaceTemp(10800).duration(180).EUt(GTValues.VA[GTValues.UHV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_magneto_rhenium_hastelloy", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.CHRONO_INCONEL, 4)).inputItems(getPart(TagPrefix.ingot, GTMaterials.Rhenium, 2)).inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.MAGNETO_RHENIUM_HASTELLOY, 6)).blastFurnaceTemp(12600).duration(260).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_graviton_titanium", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.STELLAR_SUPERALLOY, 4)).inputItems(getPart(TagPrefix.dust, AstroMaterials.HIGGS_BOSON, 2)).inputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.GRAVITON_TITANIUM, 4)).blastFurnaceTemp(12600).duration(240).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_tachyon_singularity_sc", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.GRAVITON_TITANIUM, 2)).inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(2000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.TACHYON_SINGULARITY_SC, 4)).blastFurnaceTemp(12600).duration(200).EUt(GTValues.VA[GTValues.UEV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_aether_quark_matrix", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.GRAVITON_TITANIUM, 4)).inputItems(getPart(TagPrefix.dust, AstroMaterials.STRANGE_MATTER, 2)).inputFluids(AstroMaterials.DARK_MATTER_CONDENSATE.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.AETHER_QUARK_MATRIX, 4)).blastFurnaceTemp(14400).duration(280).EUt(GTValues.VA[GTValues.UIV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_void_antimatter_sc", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.AETHER_QUARK_MATRIX, 2)).inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.VOID_ANTIMATTER_SC, 4)).blastFurnaceTemp(14400).duration(220).EUt(GTValues.VA[GTValues.UIV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_quasar_iridium_monocrystal", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.MAGNETO_RHENIUM_HASTELLOY, 4)).inputItems(getPart(TagPrefix.ingot, GTMaterials.Iridium, 4)).inputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.QUASAR_IRIDIUM_MONOCRYSTAL, 6)).blastFurnaceTemp(16200).duration(320).EUt(GTValues.VA[GTValues.UXV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_cosmic_infinity_alloy", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.AETHER_QUARK_MATRIX, 4)).inputItems(getPart(TagPrefix.dust, AstroMaterials.SINGULARITY_CORE, 2)).inputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.COSMIC_INFINITY_ALLOY, 4)).blastFurnaceTemp(16200).duration(320).EUt(GTValues.VA[GTValues.UXV]));
        addIfAbsent(rm, out, GTRecipeTypes.BLAST_RECIPES, "ebf_omniversal_absolute_sc", b -> b.inputItems(getPart(TagPrefix.ingot, AstroMaterials.COSMIC_INFINITY_ALLOY, 2)).inputFluids(AstroMaterials.SINGULAR_QUASAR_FUEL.getFluid(1000)).outputItems(getPart(TagPrefix.ingot, AstroMaterials.OMNIVERSAL_ABSOLUTE_SC, 4)).blastFurnaceTemp(16200).duration(240).EUt(GTValues.VA[GTValues.UXV]));

        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_solar_corona_plasma", b -> b.inputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(8000)).inputFluids(GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA, 4000)).outputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000)).duration(64).EUt(GTValues.VA[GTValues.UV]).fusionStartEU(1_200_000_000L));
        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_positron_plasma", b -> b.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(4000)).inputFluids(GTMaterials.Oxygen.getFluid(FluidStorageKeys.PLASMA, 4000)).outputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000)).duration(80).EUt(GTValues.VA[GTValues.UEV]).fusionStartEU(2_500_000_000L));
        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_graviton_plasma", b -> b.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000)).inputFluids(GTMaterials.Tritanium.getFluid(1152)).outputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(4000)).duration(96).EUt(GTValues.VA[GTValues.UIV]).fusionStartEU(5_000_000_000L));
        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_hyper_argon_plasma", b -> b.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(4000)).inputFluids(GTMaterials.Argon.getFluid(FluidStorageKeys.PLASMA, 4000)).outputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(4000)).duration(96).EUt(GTValues.VA[GTValues.UIV]).fusionStartEU(6_500_000_000L));
        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_void_tachyon_plasma", b -> b.inputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(4000)).inputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(1000)).outputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(4000)).duration(120).EUt(GTValues.VA[GTValues.UXV]).fusionStartEU(14_000_000_000L));
        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_neutron_star_shard", b -> b.inputFluids(AstroMaterials.GRAVITON_PLASMA.getFluid(4000)).inputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(4000)).outputFluids(AstroMaterials.TACHYON_CONDENSATE.getFluid(2000)).duration(120).EUt(GTValues.VA[GTValues.UXV]).fusionStartEU(10_000_000_000L));
        addIfAbsent(rm, out, GTRecipeTypes.FUSION_RECIPES, "fusion_degenerate_quasar_plasma", b -> b.inputFluids(AstroMaterials.IONIZED_STELLAR_PLASMA.getFluid(8000)).inputFluids(AstroMaterials.STABILIZED_ANTIMATTER.getFluid(2000)).outputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(4000)).duration(160).EUt(GTValues.VA[GTValues.OpV]).fusionStartEU(25_000_000_000L));

        addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_solar_corona", b -> b.inputFluids(AstroMaterials.SOLAR_CORONA_PLASMA.getFluid(1)).outputFluids(GTMaterials.Helium.getFluid(1)).duration(40).EUt(-16384L));
        addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_positron", b -> b.inputFluids(AstroMaterials.POSITRON_PLASMA.getFluid(1)).outputFluids(GTMaterials.Oxygen.getFluid(1)).duration(80).EUt(-32768L));
        addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_hyper_argon", b -> b.inputFluids(AstroMaterials.HYPER_ARGON_PLASMA.getFluid(1)).outputFluids(GTMaterials.Argon.getFluid(1)).duration(160).EUt(-65536L));
        addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_void_tachyon", b -> b.inputFluids(AstroMaterials.VOID_TACHYON_PLASMA.getFluid(1)).outputFluids(GTMaterials.Iron.getFluid(1)).duration(320).EUt(-131072L));
        addIfAbsent(rm, out, GTRecipeTypes.PLASMA_GENERATOR_FUELS, "turbine_degenerate_quasar", b -> b.inputFluids(AstroMaterials.DEGENERATE_QUASAR_PLASMA.getFluid(1)).outputFluids(AstroMaterials.INTERSTELLAR_HYDROGEN.getFluid(1)).duration(640).EUt(-262144L));
addIfAbsent(rm, out, asm, "asm_casing_astro_thermal", b -> b.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 1)).inputItems(getPart(TagPrefix.plate, AstroMaterials.ASTRO_OSMIRIDIUM_STEEL, 6)).outputItems(getOwnItem("casing_astro_thermal", 2)).duration(120).EUt(GTValues.VA[GTValues.IV]));
addIfAbsent(rm, out, asm, "asm_casing_quantum_lithography", b -> b.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.QUANTUM_TRITANIUM_STEEL, 1)).inputItems(getPart(TagPrefix.plate, AstroMaterials.QUANTUM_TRITANIUM_STEEL, 6)).outputItems(getOwnItem("casing_quantum_lithography", 2)).duration(140).EUt(GTValues.VA[GTValues.ZPM]));
addIfAbsent(rm, out, asm, "asm_casing_gravimetric_quasar", b -> b.inputItems(getPart(TagPrefix.frameGt, AstroMaterials.AETHER_QUARK_MATRIX, 1)).inputItems(getPart(TagPrefix.plate, AstroMaterials.AETHER_QUARK_MATRIX, 6)).outputItems(getOwnItem("casing_gravimetric_quasar", 2)).duration(180).EUt(GTValues.VA[GTValues.UXV]));
registerTierProgression(rm, out, "uev", "stellar", GTValues.UEV, AstroMaterials.STELLAR_SUPERALLOY, AstroMaterials.CHRONO_NEUTRONIUM_SC, AstroMaterials.SOLAR_CORONA_PLASMA, getOwnItem("coil_stellar_superalloy", 2), getOwnItem("casing_stellar_containment", 2));
registerTierProgression(rm, out, "uiv", "graviton", GTValues.UIV, AstroMaterials.GRAVITON_TITANIUM, AstroMaterials.TACHYON_SINGULARITY_SC, AstroMaterials.GRAVITON_PLASMA, getOwnItem("coil_graviton_titanium", 2), getOwnItem("casing_graviton_field", 2));
registerTierProgression(rm, out, "uxv", "aether", GTValues.UXV, AstroMaterials.AETHER_QUARK_MATRIX, AstroMaterials.VOID_ANTIMATTER_SC, AstroMaterials.DARK_MATTER_CONDENSATE, getOwnItem("coil_aether_quark", 2), getOwnItem("casing_dimensional_rift", 2));
registerTierProgression(rm, out, "opv", "cosmic_infinity", GTValues.OpV, AstroMaterials.COSMIC_INFINITY_ALLOY, AstroMaterials.OMNIVERSAL_ABSOLUTE_SC, AstroMaterials.DEGENERATE_QUASAR_PLASMA, getOwnItem("coil_cosmic_infinity", 2), getOwnItem("casing_infinity_singularity", 2));
        if (patchHighTierSingleblocks(list)) changed[0] = true;
        if (changed[0]) rm.replaceRecipes(list);
}
private static void registerTierProgression(RecipeManager rm, RecipeOutput out, String tKey, String pKey, int tier, Material alloy, Material sc, Material fluid, ItemStack coilOut, ItemStack casingOut) {
long eut = GTValues.VA[tier];
FluidStack fIn = fluid.getFluid(1000); var asm = GTRecipeTypes.ASSEMBLER_RECIPES; addIfAbsent(rm, out, asm, tKey + "_energy_in_2a", b -> b.inputItems(getGtItem(tKey + "_machine_hull", 1)).inputItems(getPart(TagPrefix.wireGtSingle, sc, 2)).inputItems(getGicItem(pKey + "_processor", 2)).inputItems(getGtItem("uhv_voltage_coil", 2)).inputFluids(GTMaterials.SodiumPotassium.getFluid(12000)).outputItems(getGtItem(tKey + "_energy_input_hatch", 1)).duration(200).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_out_2a", b -> b.inputItems(getGtItem(tKey + "_machine_hull", 1)).inputItems(getPart(TagPrefix.wireGtSingle, sc, 2)).inputItems(getGicItem(pKey + "_processor", 2)).inputItems(getGtItem("uhv_voltage_coil", 2)).inputFluids(GTMaterials.SodiumPotassium.getFluid(12000)).outputItems(getGtItem(tKey + "_energy_output_hatch", 1)).duration(200).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_in_4a", b -> b.inputItems(getGtItem(tKey + "_energy_input_hatch", 2)).inputItems(getPart(TagPrefix.wireGtQuadruple, sc, 2)).inputItems(getGicItem(pKey + "_assembly", 2)).inputItems(getPart(TagPrefix.plate, alloy, 4)).inputFluids(GTMaterials.SodiumPotassium.getFluid(16000)).outputItems(getGtItem(tKey + "_energy_input_hatch_4a", 1)).duration(240).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_out_4a", b -> b.inputItems(getGtItem(tKey + "_energy_output_hatch", 2)).inputItems(getPart(TagPrefix.wireGtQuadruple, sc, 2)).inputItems(getGicItem(pKey + "_assembly", 2)).inputItems(getPart(TagPrefix.plate, alloy, 4)).inputFluids(GTMaterials.SodiumPotassium.getFluid(16000)).outputItems(getGtItem(tKey + "_energy_output_hatch_4a", 1)).duration(240).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_in_16a", b -> b.inputItems(getGtItem(tKey + "_energy_input_hatch_4a", 2)).inputItems(getPart(TagPrefix.wireGtOctal, sc, 2)).inputItems(getGicItem(pKey + "_supercomputer", 2)).inputItems(getPart(TagPrefix.plateDense, alloy, 4)).inputFluids(GTMaterials.SodiumPotassium.getFluid(24000)).outputItems(getGtItem(tKey + "_energy_input_hatch_16a", 1)).duration(300).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_out_16a", b -> b.inputItems(getGtItem(tKey + "_energy_output_hatch_4a", 2)).inputItems(getPart(TagPrefix.wireGtOctal, sc, 2)).inputItems(getGicItem(pKey + "_supercomputer", 2)).inputItems(getPart(TagPrefix.plateDense, alloy, 4)).inputFluids(GTMaterials.SodiumPotassium.getFluid(24000)).outputItems(getGtItem(tKey + "_energy_output_hatch_16a", 1)).duration(300).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_in_64a", b -> b.inputItems(getGtItem(tKey + "_energy_input_hatch_16a", 2)).inputItems(getPart(TagPrefix.wireGtHex, sc, 2)).inputItems(getGicItem(pKey + "_mainframe", 2)).inputItems(getPart(TagPrefix.plateDense, alloy, 4)).inputFluids(GTMaterials.SodiumPotassium.getFluid(32000)).outputItems(getGtItem(tKey + "_energy_input_hatch_64a", 1)).duration(360).EUt(eut)); addIfAbsent(rm, out, asm, tKey + "_energy_out_64a", b -> b.inputItems(getGtItem(tKey + "_energy_output_hatch_16a", 2)).inputItems(getPart(TagPrefix.wireGtHex, sc, 2)).inputItems(getGicItem(pKey + "_mainframe", 2)).inputItems(getPart(TagPrefix.plateDense, alloy, 4)).inputFluids(GTMaterials.SodiumPotassium.getFluid(32000)).outputItems(getGtItem(tKey + "_energy_output_hatch_64a", 1)).duration(360).EUt(eut));
if (EndgameAssemblers.COSMIC_COMPONENT_RECIPES != null) {
var compType = EndgameAssemblers.COSMIC_COMPONENT_RECIPES;
addIfAbsent(rm, out, compType, tKey + "_motor", b -> b.inputItems(getPart(TagPrefix.rodLong, alloy, 4)).inputItems(getPart(TagPrefix.wireGtDouble, sc, 8)).inputItems(getPart(TagPrefix.ring, alloy, 4)).inputFluids(fIn).outputItems(getGtItem(tKey + "_electric_motor", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_pump", b -> b.inputItems(getGtItem(tKey + "_electric_motor", 1)).inputItems(getPart(TagPrefix.rotor, alloy, 2)).inputItems(getPart(TagPrefix.plate, alloy, 4)).inputItems(getPart(TagPrefix.screw, alloy, 8)).inputFluids(fIn).outputItems(getGtItem(tKey + "_electric_pump", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_piston", b -> b.inputItems(getGtItem(tKey + "_electric_motor", 1)).inputItems(getPart(TagPrefix.plate, alloy, 4)).inputItems(getPart(TagPrefix.gearSmall, alloy, 2)).inputItems(getPart(TagPrefix.rod, alloy, 4)).inputFluids(fIn).outputItems(getGtItem(tKey + "_electric_piston", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_conveyor", b -> b.inputItems(getGtItem(tKey + "_electric_motor", 2)).inputItems(getPart(TagPrefix.plate, alloy, 6)).inputItems(getPart(TagPrefix.cableGtSingle, sc, 2)).inputFluids(fIn).outputItems(getGtItem(tKey + "_conveyor_module", 1)).duration(100).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_robot_arm", b -> b.inputItems(getGtItem(tKey + "_electric_motor", 2)).inputItems(getGtItem(tKey + "_electric_piston", 1)).inputItems(getPart(TagPrefix.rodLong, alloy, 4)).inputItems(getPart(TagPrefix.gear, alloy, 2)).inputItems(getGicItem(pKey + "_processor", 1)).inputFluids(fIn).outputItems(getGtItem(tKey + "_robot_arm", 1)).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_emitter", b -> b.inputItems(getPart(TagPrefix.rodLong, alloy, 4)).inputItems(getPart(TagPrefix.foil, sc, 16)).inputItems(getGicItem(pKey + "_processor", 2)).inputItems(getGicItem("exotic_star_core", 1)).inputFluids(fIn).outputItems(getGtItem(tKey + "_emitter", 1)).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_sensor", b -> b.inputItems(getPart(TagPrefix.plate, alloy, 4)).inputItems(getPart(TagPrefix.wireFine, sc, 16)).inputItems(getGicItem(pKey + "_processor", 2)).inputItems(getGicItem("orbital_telemetry_drive", 1)).inputFluids(fIn).outputItems(getGtItem(tKey + "_sensor", 1)).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_field_generator", b -> b.inputItems(getPart(TagPrefix.frameGt, alloy, 2)).inputItems(getGtItem(tKey + "_emitter", 2)).inputItems(getPart(TagPrefix.wireGtQuadruple, sc, 8)).inputItems(getGicItem(pKey + "_supercomputer", 2)).inputFluids(fIn).outputItems(getGtItem(tKey + "_field_generator", 1)).duration(160).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_coil_assembly", b -> b.inputItems(getPart(TagPrefix.wireGtOctal, sc, 8)).inputItems(getPart(TagPrefix.plateDense, alloy, 2)).inputItems(getPart(TagPrefix.bolt, alloy, 16)).inputFluids(fIn).outputItems(coilOut).duration(160).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_casing_assembly", b -> b.inputItems(getPart(TagPrefix.frameGt, alloy, 1)).inputItems(getPart(TagPrefix.plate, alloy, 6)).inputItems(getPart(TagPrefix.screw, alloy, 12)).inputFluids(fIn).outputItems(casingOut).duration(120).EUt(eut));
addIfAbsent(rm, out, compType, tKey + "_drill_head", b -> b.inputItems(getPart(TagPrefix.plateDense, alloy, 4)).inputItems(getPart(TagPrefix.gear, alloy, 4)).inputItems(getGtItem(tKey + "_electric_motor", 2)).inputFluids(fIn).outputItems(getGicItem(tKey + "_core_drill_head", 1)).duration(160).EUt(eut));
}
if (EndgameAssemblers.QUANTUM_CIRCUIT_RECIPES != null) {
var circType = EndgameAssemblers.QUANTUM_CIRCUIT_RECIPES;
addIfAbsent(rm, out, circType, pKey + "_board", b -> b.inputItems(getPart(TagPrefix.plate, alloy, 2)).inputItems(getPart(TagPrefix.foil, sc, 16)).inputFluids(fIn).outputItems(getGicItem(pKey + "_circuit_board", 2)).duration(80).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_processor", b -> b.inputItems(getGicItem(pKey + "_circuit_board", 1)).inputItems(getPart(TagPrefix.wireFine, sc, 16)).inputItems(getPart(TagPrefix.bolt, alloy, 8)).inputFluids(fIn).outputItems(getGicItem(pKey + "_processor", 2)).duration(100).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_assembly", b -> b.inputItems(getGicItem(pKey + "_circuit_board", 2)).inputItems(getGicItem(pKey + "_processor", 2)).inputItems(getPart(TagPrefix.wireGtSingle, sc, 8)).inputFluids(fIn).outputItems(getGicItem(pKey + "_assembly", 2)).duration(120).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_supercomputer", b -> b.inputItems(getGicItem(pKey + "_circuit_board", 4)).inputItems(getGicItem(pKey + "_assembly", 2)).inputItems(getPart(TagPrefix.wireGtDouble, sc, 8)).inputFluids(fIn).outputItems(getGicItem(pKey + "_supercomputer", 1)).duration(160).EUt(eut));
addIfAbsent(rm, out, circType, pKey + "_mainframe", b -> {
b.inputItems(getPart(TagPrefix.frameGt, alloy, 2)).inputItems(getGicItem(pKey + "_supercomputer", 2)).inputItems(getPart(TagPrefix.wireGtQuadruple, sc, 12)).inputItems(getGicItem("orbital_telemetry_drive", 1));
if (tKey.equals("opv")) b.inputItems(getGicItem("dimensional_blueprint", 1));
b.inputFluids(fIn).outputItems(getGicItem(pKey + "_mainframe", 1)).duration(200).EUt(eut);
});
}
}
private static void addIfAbsent(RecipeManager rm, RecipeOutput out, GTRecipeType type, String name, Consumer<GTRecipeBuilder> spec) {
ResourceLocation id = ResourceLocation.fromNamespaceAndPath("gic", type.registryName.getPath() + "/" + name);
if (rm.byKey(id).isPresent() || !SEEN_IDS.add(id)) return;
GTRecipeBuilder builder = type.recipeBuilder(id);
spec.accept(builder);
builder.save(out);
}


    private static boolean patchHighTierSingleblocks(java.util.List<RecipeHolder<?>> list) {
        String[] tierPrefixes = {"uev_", "uiv_", "uxv_", "opv_"};
        Material[] alloys = {AstroMaterials.STELLAR_SUPERALLOY, AstroMaterials.GRAVITON_TITANIUM, AstroMaterials.AETHER_QUARK_MATRIX, AstroMaterials.COSMIC_INFINITY_ALLOY};
        Material[] scs = {AstroMaterials.CHRONO_NEUTRONIUM_SC, AstroMaterials.TACHYON_SINGULARITY_SC, AstroMaterials.VOID_ANTIMATTER_SC, AstroMaterials.OMNIVERSAL_ABSOLUTE_SC};
        String[] coils = {"coil_stellar_superalloy", "coil_graviton_titanium", "coil_aether_quark", "coil_cosmic_infinity"};
        String[] mainframes = {"stellar_mainframe", "graviton_mainframe", "aether_mainframe", "cosmic_infinity_mainframe"};
        String[] glasses = {"fusion_glass", "fusion_glass", "fusion_glass", "fusion_glass"};

        java.util.Map<String, net.minecraft.world.item.crafting.ShapedRecipe> uhvMap = new java.util.HashMap<>();
        for (RecipeHolder<?> h : list) {
            if (h.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe sr) {
                ItemStack r = sr.getResultItem(null);
                if (!r.isEmpty()) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(r.getItem());
                    if (id.getNamespace().equals("gtceu") && id.getPath().startsWith("uhv_")) {
                        uhvMap.put(id.getPath().substring(4), sr);
                    }
                }
            }
        }

        boolean any = false;
        for (int i = 0; i < list.size(); i++) {
            RecipeHolder<?> holder = list.get(i);
            if (!(holder.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe sr)) continue;
            ItemStack res = sr.getResultItem(null);
            if (res.isEmpty()) continue;
            ResourceLocation resId = BuiltInRegistries.ITEM.getKey(res.getItem());
            if (!resId.getNamespace().equals("gtceu")) continue;
            String path = resId.getPath();

            int tIdx = -1;
            for (int t = 0; t < tierPrefixes.length; t++) {
                if (path.startsWith(tierPrefixes[t])) { tIdx = t; break; }
            }
            if (tIdx == -1) continue;

            if (path.endsWith("_machine_hull")) {
                var hullIngs = net.minecraft.core.NonNullList.withSize(6, net.minecraft.world.item.crafting.Ingredient.EMPTY);
                var plateIng = net.minecraft.world.item.crafting.Ingredient.of(getPart(TagPrefix.plate, alloys[tIdx], 1));
                var wireIng = net.minecraft.world.item.crafting.Ingredient.of(getPart(TagPrefix.wireGtSingle, scs[tIdx], 1));
                var casingIng = net.minecraft.world.item.crafting.Ingredient.of(getGtItem(tierPrefixes[tIdx] + "machine_casing", 1));
                hullIngs.set(0, plateIng); hullIngs.set(1, plateIng); hullIngs.set(2, plateIng);
                hullIngs.set(3, wireIng); hullIngs.set(4, casingIng); hullIngs.set(5, wireIng);
                var newPattern = new net.minecraft.world.item.crafting.ShapedRecipePattern(3, 2, hullIngs, java.util.Optional.empty());
                list.set(i, new RecipeHolder<>(holder.id(), new net.minecraft.world.item.crafting.ShapedRecipe(sr.getGroup(), sr.category(), newPattern, res, sr.showNotification())));
                any = true;
                continue;
            }

            if (path.endsWith("_machine_casing") || path.endsWith("_energy_input_hatch") || path.endsWith("_energy_output_hatch")
                || path.endsWith("_electric_motor") || path.endsWith("_electric_pump") || path.endsWith("_electric_piston")
                || path.endsWith("_conveyor_module") || path.endsWith("_robot_arm") || path.endsWith("_emitter")
                || path.endsWith("_sensor") || path.endsWith("_field_generator")) continue;

            String suffix = path.substring(tierPrefixes[tIdx].length());
            var tpl = uhvMap.get(suffix);
            var srcPat = (tpl != null) ? tpl.pattern : sr.pattern;
            var oldIngs = srcPat.ingredients();
            var newIngs = net.minecraft.core.NonNullList.withSize(oldIngs.size(), net.minecraft.world.item.crafting.Ingredient.EMPTY);
            boolean modified = (tpl != null);

            for (int s = 0; s < oldIngs.size(); s++) {
                var ing = oldIngs.get(s);
                if (ing.isEmpty()) continue;
                if (ing.toString().contains("circuits")) {
                    newIngs.set(s, net.minecraft.world.item.crafting.Ingredient.of(getGicItem(mainframes[tIdx], 1)));
                    modified = true;
                    continue;
                }
                ItemStack[] stacks = ing.getItems();
                if (stacks.length == 0) continue;
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stacks[0].getItem());
                String ip = itemId.getPath();
                ItemStack rep = ItemStack.EMPTY;

                if (ip.startsWith("uhv_")) {
                    rep = getGtItem(tierPrefixes[tIdx] + ip.substring(4), 1);
                } else if (ip.endsWith("_plate") && !ip.endsWith("_double_plate") && !ip.endsWith("_dense_plate") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.plate, alloys[tIdx], 1);
                } else if (ip.endsWith("_wire") && !itemId.getNamespace().equals("gic")) {
                    rep = getOwnItem(coils[tIdx], 1);
                } else if (ip.endsWith("_cable") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.wireGtSingle, scs[tIdx], 1);
                } else if (ip.endsWith("_rod") && !ip.endsWith("_long_rod") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.rod, alloys[tIdx], 1);
                } else if (ip.endsWith("_long_rod") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.rodLong, alloys[tIdx], 1);
                } else if (ip.endsWith("_rotor") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.rotor, alloys[tIdx], 1);
                } else if (ip.endsWith("_gear") && !ip.endsWith("_small_gear") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.gear, alloys[tIdx], 1);
                } else if (ip.endsWith("_small_gear") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.gearSmall, alloys[tIdx], 1);
                } else if (ip.endsWith("_spring") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.spring, alloys[tIdx], 1);
                } else if (ip.endsWith("_ring") && !itemId.getNamespace().equals("gic")) {
                    rep = getPart(TagPrefix.ring, alloys[tIdx], 1);
                } else if (ip.equals("glass") || ip.equals("tempered_glass") || ip.equals("cleanroom_glass")) {
                    rep = getGtItem(glasses[tIdx], 1);
                } else if (ip.contains("processor") || ip.contains("assembly") || ip.contains("supercomputer") || ip.contains("mainframe") || ip.contains("circuit")) {
                    rep = getGicItem(mainframes[tIdx], 1);
                }

                if (!rep.isEmpty()) {
                    newIngs.set(s, net.minecraft.world.item.crafting.Ingredient.of(rep));
                    modified = true;
                } else {
                    newIngs.set(s, ing);
                }
            }

            if (modified) {
                var newPattern = new net.minecraft.world.item.crafting.ShapedRecipePattern(srcPat.width(), srcPat.height(), newIngs, java.util.Optional.empty());
                list.set(i, new RecipeHolder<>(holder.id(), new net.minecraft.world.item.crafting.ShapedRecipe(sr.getGroup(), sr.category(), newPattern, res, sr.showNotification())));
                any = true;
            }
        }
        return any;
    }
}