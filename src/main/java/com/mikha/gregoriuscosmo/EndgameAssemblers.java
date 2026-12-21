package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.RotationState;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.api.recipe.kind.GTRecipe;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.data.recipe.GTRecipeModifiers;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.data.block.GCYMBlocks;
import com.gregtechceu.gtceu.data.block.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.GTRecipeModifiers;
import com.gregtechceu.gtceu.data.recipe.GTRecipeTypes;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.RotationState;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.data.recipe.GTRecipeModifiers;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.kind.GTRecipe;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EndgameAssemblers {
    public static GTRecipeType COSMIC_COMPONENT_RECIPES;
    public static GTRecipeType QUANTUM_CIRCUIT_RECIPES;

    public static MultiblockMachineDefinition COSMIC_COMPONENT_ASSEMBLER;
    public static MultiblockMachineDefinition QUANTUM_CIRCUIT_ASSEMBLER;
    public static MachineDefinition COSMIC_32_INPUT_BUS;

    public static void registerAll(GTRegistrate reg) {
        COSMIC_32_INPUT_BUS = reg.machine("cosmic_32_input_bus", holder -> new ItemBusPartMachine(holder, GTValues.OpV, IO.IN) {
                    @Override protected int getInventorySize() { return 32; }
                    @Override protected NotifiableItemStackHandler createInventory(Object... args) {
                        return new NotifiableItemStackHandler(this, 32, IO.IN, IO.BOTH) {
                            @Override public int getSlotLimit(int slot) { return Integer.MAX_VALUE; }
                        };
                    }
                })
                .langValue("Cosmic 32-Slot Mega Input Bus (No Stack Limit)")
                .tier(GTValues.OpV)
                .abilities(PartAbility.IMPORT_ITEMS)
                .overlayTieredHullModel("item_import_bus")
                .register();

        COSMIC_COMPONENT_RECIPES = GTRecipeTypes.register("cosmic_component_assembly", GTRecipeTypes.MULTIBLOCK)
                .setMaxIOSize(32, 4, 8, 2)
                .setEUIO(IO.IN)
                .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);

        QUANTUM_CIRCUIT_RECIPES = GTRecipeTypes.register("quantum_circuit_assembly", GTRecipeTypes.MULTIBLOCK)
                .setMaxIOSize(32, 4, 8, 2)
                .setEUIO(IO.IN)
                .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);

        COSMIC_COMPONENT_ASSEMBLER = reg.multiblock("cosmic_component_assembler", DiagnosticWorkableMultiblock::new)
                .langValue("Cosmic Component Mega-Assembler")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeTypes(COSMIC_COMPONENT_RECIPES, GTRecipeTypes.ASSEMBLER_RECIPES)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> AstroMultiblocksBuilder.loadPattern("/assets/gic/cosmic_component_assembler_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get()))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get())
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.abilities(PartAbility.MAINTENANCE, PartAbility.PARALLEL_HATCH))
                                .or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)).or(Predicates.blocks(IndustrialInfoPanels.TELEMETRY_SENSOR_HATCH.get())))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();

        QUANTUM_CIRCUIT_ASSEMBLER = reg.multiblock("quantum_circuit_assembler", DiagnosticWorkableMultiblock::new)
                .langValue("Quantum Circuit Mega-Assembler")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeTypes(QUANTUM_CIRCUIT_RECIPES, GTRecipeTypes.CIRCUIT_ASSEMBLER_RECIPES)
.recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
.appearanceBlock(GCYMBlocks.CASING_ATOMIC)
.pattern(def -> AstroMultiblocksBuilder.loadPattern("/assets/gic/quantum_circuit_assembler_shape.txt")
.where('K', Predicates.controller(Predicates.blocks(def.get())))
.where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get()))
.where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get())
.or(Predicates.autoAbilities(def.getRecipeTypes()))
.or(Predicates.abilities(PartAbility.MAINTENANCE, PartAbility.PARALLEL_HATCH))
.or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)).or(Predicates.blocks(IndustrialInfoPanels.TELEMETRY_SENSOR_HATCH.get())))
.where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
.where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
.where('L', Predicates.blocks(GTBlocks.FUSION_COIL.get()))
.where('-', Predicates.any()).build())
.workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
.register();
}
public static class DiagnosticWorkableMultiblock extends WorkableElectricMultiblockMachine {
public DiagnosticWorkableMultiblock(IMachineBlockEntity holder) { super(holder); }
@Override public void addDisplayText(List textList) {
super.addDisplayText(textList);
MultiblockDiagnostics.appendErrorInfo(this, textList);
}
}
public static void registerTestRecipes(RecipeManager rm) {
if (COSMIC_COMPONENT_RECIPES == null || QUANTUM_CIRCUIT_RECIPES == null) return;
var list = new ArrayList<RecipeHolder<?>>(rm.getRecipes());
boolean changed = false;
var idComp = ResourceLocation.fromNamespaceAndPath("gic", "cosmic_component_assembly/test_uev_motor");
if (rm.byKey(idComp).isEmpty()) {
COSMIC_COMPONENT_RECIPES.recipeBuilder(idComp)
.inputItems(new ItemStack(Items.NETHERITE_INGOT, 16))
.inputItems(new ItemStack(Items.DIAMOND_BLOCK, 8))
.inputFluids(new FluidStack(Fluids.LAVA, 4000))
.outputItems(new ItemStack(Items.BEACON, 4))
.duration(100)
.EUt(GTValues.VA[GTValues.UEV])
.save(new net.minecraft.data.recipes.RecipeOutput() {
@Override public void accept(ResourceLocation id, net.minecraft.world.item.crafting.Recipe<?> r, @Nullable net.minecraft.advancements.AdvancementHolder adv, net.neoforged.neoforge.common.conditions.ICondition... conds) {
list.add(new RecipeHolder<>(id, r));
if (r instanceof GTRecipe gtr) COSMIC_COMPONENT_RECIPES.getLookup().addRecipe(gtr);
}
@Override public net.minecraft.advancements.Advancement.Builder advancement() { return net.minecraft.advancements.Advancement.Builder.recipeAdvancement(); }
});
changed = true;
}
var idCirc = ResourceLocation.fromNamespaceAndPath("gic", "quantum_circuit_assembly/test_opv_processor");
if (rm.byKey(idCirc).isEmpty()) {
QUANTUM_CIRCUIT_RECIPES.recipeBuilder(idCirc)
.inputItems(new ItemStack(Items.NETHER_STAR, 4))
.inputItems(new ItemStack(Items.EMERALD_BLOCK, 16))
.inputFluids(new FluidStack(Fluids.WATER, 8000))
.outputItems(new ItemStack(Items.END_CRYSTAL, 16))
.duration(80)
.EUt(GTValues.VA[GTValues.UIV])
.save(new net.minecraft.data.recipes.RecipeOutput() {
@Override public void accept(ResourceLocation id, net.minecraft.world.item.crafting.Recipe<?> r, @Nullable net.minecraft.advancements.AdvancementHolder adv, net.neoforged.neoforge.common.conditions.ICondition... conds) {
list.add(new RecipeHolder<>(id, r));
if (r instanceof GTRecipe gtr) QUANTUM_CIRCUIT_RECIPES.getLookup().addRecipe(gtr);
}
@Override public net.minecraft.advancements.Advancement.Builder advancement() { return net.minecraft.advancements.Advancement.Builder.recipeAdvancement(); }
});
changed = true;
}
if (changed) rm.replaceRecipes(list);
}
}