package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.RotationState;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.data.block.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.GTRecipeModifiers;
import com.gregtechceu.gtceu.data.recipe.GTRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

@GTAddon("gic")
public class GregoriusCosmoAddon implements IGTAddon {
    public static final GTRegistrate REGISTRATE = GTRegistrate.create("gic");
    public static final com.tterrag.registrate.util.entry.RegistryEntry<net.minecraft.world.item.CreativeModeTab, net.minecraft.world.item.CreativeModeTab> GIC_TAB = REGISTRATE.defaultCreativeTab("main", b -> b.title(net.minecraft.network.chat.Component.translatable("itemGroup.gic.main")).icon(() -> AstroMultiblocksBuilder.QUASAR_GENERATOR.asStack())).register();

    public static GTRecipeType GREENHOUSE_RECIPES;
    public static MultiblockMachineDefinition GREENHOUSE;
    private static boolean initialized = false;

    public GregoriusCosmoAddon() {}

    public static void initMachines() {
        if (initialized) return;
        initialized = true;

        GREENHOUSE_RECIPES = GTRecipeTypes.register("electric_greenhouse", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(4, 6, 2, 2);

        GREENHOUSE = REGISTRATE.multiblock("electric_greenhouse", WorkableElectricMultiblockMachine::new)
                .langValue("Electric Greenhouse")
                .recipeTypes(GREENHOUSE_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(GTBlocks.CASING_STAINLESS_CLEAN)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_NON_PERFECT)
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .aisle("CDDDC", "G---G", "G---G", "G---G", "CGGGC")
                        .aisle("CDDDC", "G-S-G", "G---G", "G---G", "CGLGC")
                        .aisle("CDDDC", "G---G", "G---G", "G---G", "CGGGC")
                        .aisle("CCKCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()).setMinGlobalLimited(20)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                                .or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)))
                        .where('G', Predicates.blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('D', Predicates.blockTag(BlockTags.DIRT))
                        .where('S', Predicates.blocks(Blocks.OAK_SAPLING))
                        .where('L', Predicates.blocks(Blocks.GLOWSTONE))
                        .where('-', Predicates.any())
                        .build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_clean_stainless_steel"),
                        ResourceLocation.parse("gtceu:block/multiblock/large_chemical_reactor"))
                .register();

        SpaceElevatorBuilder.registerAll(REGISTRATE);
        AstroMultiblocksBuilder.registerAll(REGISTRATE);
        SingularityHatches.registerAll(REGISTRATE);
        MESingularityBridge.register(REGISTRATE);
        WirelessGridMultiblocks.registerAll(REGISTRATE);
        WirelessGridParts.registerAll(REGISTRATE);
        AstroFusionMultiblocks.registerAll(REGISTRATE);
        PlanetaryCoreDrill.registerAll(REGISTRATE);
        EndgameAssemblers.registerAll(REGISTRATE);
        AstroComponentsAndCircuits.registerAll(REGISTRATE);
    }

    @Override
    public GTRegistrate getRegistrate() { return REGISTRATE; }
    @Override
    public void gtInitComplete() {}
    @Override
    public void addRecipes(net.minecraft.data.recipes.RecipeOutput provider) { AstroRecipes.init(provider); }
}