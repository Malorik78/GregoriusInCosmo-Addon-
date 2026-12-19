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
import net.minecraft.resources.ResourceLocation;

public class AstroFusionMultiblocks {
    public static MultiblockMachineDefinition FUSION_MK4;
    public static MultiblockMachineDefinition FUSION_MK5;
    public static MultiblockMachineDefinition MEGA_FUSION_MK1;
    public static MultiblockMachineDefinition MEGA_FUSION_MK2;
    public static MultiblockMachineDefinition MEGA_FUSION_MK3;

    public static void registerAll(GTRegistrate reg) {
        FUSION_MK4 = reg.multiblock("fusion_reactor_mk4", h -> new FusionReactorMachine(h, GTValues.UEV))
                .langValue("Fusion Reactor Computer MK-IV")
                .rotationState(RotationState.ALL)
                .recipeTypes(GTRecipeTypes.FUSION_RECIPES)
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("---------------", "------CGC------", "---------------")
                        .aisle("------CGC------", "----CC---CC----", "------CGC------")
                        .aisle("----CC---CC----", "---C-------C---", "----CC---CC----")
                        .aisle("---C-------C---", "--C---------C--", "---C-------C---")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("-C-----------C-", "C-------------C", "-C-----------C-")
                        .aisle("-C-----------C-", "G-------------G", "-C-----------C-")
                        .aisle("-C-----------C-", "C-------------C", "-C-----------C-")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("---C-------C---", "--C---------C--", "---C-------C---")
                        .aisle("----CC---CC----", "---C-------C---", "----CC---CC----")
                        .aisle("------CGC------", "----CC---CC----", "------CGC------")
                        .aisle("---------------", "------CKC------", "---------------")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()).or(Predicates.abilities(PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.INPUT_ENERGY)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()).or(Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get())))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();

        FUSION_MK5 = reg.multiblock("fusion_reactor_mk5", h -> new FusionReactorMachine(h, GTValues.UIV))
                .langValue("Fusion Reactor Computer MK-V")
                .rotationState(RotationState.ALL)
                .recipeTypes(GTRecipeTypes.FUSION_RECIPES)
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("---------------", "------CGC------", "---------------")
                        .aisle("------CGC------", "----CC---CC----", "------CGC------")
                        .aisle("----CC---CC----", "---C-------C---", "----CC---CC----")
                        .aisle("---C-------C---", "--C---------C--", "---C-------C---")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("-C-----------C-", "C-------------C", "-C-----------C-")
                        .aisle("-C-----------C-", "G-------------G", "-C-----------C-")
                        .aisle("-C-----------C-", "C-------------C", "-C-----------C-")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("--C---------C--", "-C-----------C-", "--C---------C--")
                        .aisle("---C-------C---", "--C---------C--", "---C-------C---")
                        .aisle("----CC---CC----", "---C-------C---", "----CC---CC----")
                        .aisle("------CGC------", "----CC---CC----", "------CGC------")
                        .aisle("---------------", "------CKC------", "---------------")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()).or(Predicates.abilities(PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.INPUT_ENERGY)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()).or(Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get())))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();

        MEGA_FUSION_MK1 = reg.multiblock("mega_fusion_mk1", h -> new FusionReactorMachine(h, GTValues.UHV))
                .langValue("Mega Fusion Reactor MK-I")
                .rotationState(RotationState.ALL)
                .recipeTypes(GTRecipeTypes.FUSION_RECIPES)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.PERFECT_OVERCLOCK))
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> AstroMultiblocksBuilder.loadPattern("/assets/gic/mega_fusion_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()))
                        .where('H', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()).or(Predicates.abilities(PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.INPUT_ENERGY, PartAbility.PARALLEL_HATCH, PartAbility.MAINTENANCE)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();

        MEGA_FUSION_MK2 = reg.multiblock("mega_fusion_mk2", h -> new FusionReactorMachine(h, GTValues.UEV))
                .langValue("Mega Fusion Reactor MK-II")
                .rotationState(RotationState.ALL)
                .recipeTypes(GTRecipeTypes.FUSION_RECIPES)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.PERFECT_OVERCLOCK))
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> AstroMultiblocksBuilder.loadPattern("/assets/gic/mega_fusion_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()))
                        .where('H', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()).or(Predicates.abilities(PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.INPUT_ENERGY, PartAbility.PARALLEL_HATCH, PartAbility.MAINTENANCE)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();

        MEGA_FUSION_MK3 = reg.multiblock("mega_fusion_mk3", h -> new FusionReactorMachine(h, GTValues.UIV))
                .langValue("Mega Fusion Reactor MK-III")
                .rotationState(RotationState.ALL)
                .recipeTypes(GTRecipeTypes.FUSION_RECIPES)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.PERFECT_OVERCLOCK))
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> AstroMultiblocksBuilder.loadPattern("/assets/gic/mega_fusion_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()))
                        .where('H', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()).or(Predicates.abilities(PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.INPUT_ENERGY, PartAbility.PARALLEL_HATCH, PartAbility.MAINTENANCE)))
.where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
.where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
.where('-', Predicates.any()).build())
.workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
.register();
}
}