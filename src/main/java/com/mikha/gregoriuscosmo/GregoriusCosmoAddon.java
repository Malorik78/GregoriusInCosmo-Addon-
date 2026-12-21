package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

@GTAddon("gic")
public class GregoriusCosmoAddon implements IGTAddon {
    public static final GTRegistrate REGISTRATE = GTRegistrate.create("gic");
    public static final com.tterrag.registrate.util.entry.RegistryEntry<net.minecraft.world.item.CreativeModeTab, net.minecraft.world.item.CreativeModeTab> GIC_TAB = REGISTRATE.defaultCreativeTab("main", b -> b.title(net.minecraft.network.chat.Component.translatable("itemGroup.gic.main")).icon(() -> AstroMultiblocksBuilder.QUASAR_GENERATOR.asStack())).register();

    public static GTRecipeType GREENHOUSE_RECIPES;
    public static GTRecipeType OPP_RECIPES;
    public static MultiblockMachineDefinition GREENHOUSE;
    public static MultiblockMachineDefinition ALCR;
    public static MultiblockMachineDefinition ORE_PROCESSING_PLANT;
    private static boolean initialized = false;

    public GregoriusCosmoAddon() {}

    public static void initMachines() {
        if (initialized) return;
        initialized = true;
        SpaceElevatorBuilder.registerAll(REGISTRATE);
        
                AstroMultiblocksBuilder.registerAll(REGISTRATE);
        SingularityHatches.registerAll(REGISTRATE);
        MESingularityBridge.register(REGISTRATE);
        WirelessGridMultiblocks.registerAll(REGISTRATE);
        WirelessGridParts.registerAll(REGISTRATE);
        AstroFusionMultiblocks.registerAll(REGISTRATE);
        PlanetaryCoreDrill.registerAll(REGISTRATE);
        EndgameAssemblers.registerAll(REGISTRATE);
        IndustrialInfoPanels.registerAll(REGISTRATE);
        AstroCoilsAndCasings.registerAll(REGISTRATE);
        AstroComponentsAndCircuits.registerAll(REGISTRATE);
    }

    @Override
    public GTRegistrate getRegistrate() {
        return REGISTRATE;
    }

    @Override
    public void gtInitComplete() {}
    @Override public void addRecipes(net.minecraft.data.recipes.RecipeOutput provider) { AstroRecipes.init(provider); }
    
}