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
        WirelessGridMultiblocks.registerAll(REGISTRATE);
        WirelessGridParts.registerAll(REGISTRATE);
        SingularityHatches.registerAll(REGISTRATE);
        if (net.neoforged.fml.ModList.get().isLoaded("ae2")) MESingularityBridge.register(REGISTRATE);

        GREENHOUSE_RECIPES = GTRecipeTypes.register("greenhouse", GTRecipeTypes.MULTIBLOCK)
                .setMaxIOSize(3, 4, 1, 0);
        OPP_RECIPES = GTRecipeTypes.register("ore_processing_plant", GTRecipeTypes.MULTIBLOCK)
                .setMaxIOSize(2, 6, 1, 0);

        GREENHOUSE = REGISTRATE
                .multiblock("greenhouse", WorkableElectricMultiblockMachine::new)
                .langValue("Р­Р»РµРєС‚СЂРёС‡РµСЃРєР°СЏ С‚РµРїР»РёС†Р°")
                .recipeTypes(GREENHOUSE_RECIPES)
                .appearanceBlock(GTBlocks.CASING_STEEL_SOLID)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("CCC", "CCC", "CGC", "CGC", "CCC")
                        .aisle("CCC", "FPF", "G#G", "GIG", "CGC")
                        .aisle("CCC", "CMC", "GSG", "GLG", "COC")
                        .aisle("CCC", "FPF", "G#G", "GIG", "CGC")
                        .aisle("CCC", "CKC", "CGC", "CGC", "CCC")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('M', Predicates.blockTag(BlockTags.DIRT))
                        .where('G', Predicates.blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('S', Predicates.blockTag(BlockTags.SAPLINGS))
                        .where('I', Predicates.blocks(Blocks.GLOWSTONE).or(Predicates.blocks(Blocks.SHROOMLIGHT)))
                        .where('F', Predicates.blocks(GTBlocks.FIREBOX_STEEL.get()))
                        .where('P', Predicates.blocks(GTBlocks.CASING_STEEL_PIPE.get()))
                        .where('L', Predicates.blocks(GTBlocks.FILTER_CASING.get()))
                        .where('C', Predicates.blocks(GTBlocks.CASING_STEEL_SOLID.get()).setMinGlobalLimited(21)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                                .or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)))
                        .where('O', Predicates.abilities(PartAbility.MUFFLER).setExactLimit(1))
                        .where('#', Predicates.air())
                        .build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_solid_steel"),
                        ResourceLocation.parse("gtceu:block/multiblock/implosion_compressor"))
                .register();

        ALCR = REGISTRATE
                .multiblock("advanced_large_chemical_reactor", WorkableElectricMultiblockMachine::new)
                .langValue("РЈР»СѓС‡С€РµРЅРЅС‹Р№ Р±РѕР»СЊС€РѕР№ С…РёРјРёС‡РµСЃРєРёР№ СЂРµР°РєС‚РѕСЂ")
                .recipeTypes(GTRecipeTypes.LARGE_CHEMICAL_RECIPES)
                .appearanceBlock(GTBlocks.CASING_PTFE_INERT)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .aisle("CCCCC", "G###G", "G#P#G", "G###G", "CCCCC")
                        .aisle("CCCCC", "G#P#G", "GPCPG", "G#P#G", "CCCCC")
                        .aisle("CCCCC", "G###G", "G#P#G", "G###G", "CCCCC")
                        .aisle("CCKCC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('G', Predicates.blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('P', Predicates.blocks(GTBlocks.CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                        .where('C', Predicates.blocks(GTBlocks.CASING_PTFE_INERT.get()).setMinGlobalLimited(40)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                                .or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)))
                        .where('#', Predicates.air())
                        .build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_inert_ptfe"),
                        ResourceLocation.parse("gtceu:block/multiblock/large_chemical_reactor"))
                .register();

        ORE_PROCESSING_PLANT = REGISTRATE
                .multiblock("ore_processing_plant", WorkableElectricMultiblockMachine::new)
                .langValue("РџСЂРѕРјС‹С€Р»РµРЅРЅС‹Р№ СЂСѓРґРѕРїРµСЂРµСЂР°Р±Р°С‚С‹РІР°СЋС‰РёР№ Р·Р°РІРѕРґ")
                .recipeTypes(OPP_RECIPES)
                .appearanceBlock(GCYMBlocks.CASING_SECURE_MACERATION)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("CCCCC", "CCCCC", "CGGGC", "CGGGC", "CCCCC")
                        .aisle("CCCCC", "CWWWC", "G#M#G", "G#M#G", "CCCCC")
                        .aisle("CCCCC", "CWWWC", "GM#MG", "GM#MG", "CCCCC")
                        .aisle("CCCCC", "CWWWC", "G#M#G", "G#M#G", "CCCCC")
                        .aisle("CCKCC", "CCCCC", "CGGGC", "CGGGC", "CCCCC")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('G', Predicates.blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('W', Predicates.blocks(GTBlocks.CASING_TUNGSTENSTEEL_PIPE.get()))
                        .where('M', Predicates.blocks(GCYMBlocks.CRUSHING_WHEELS.get()))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_SECURE_MACERATION.get()).setMinGlobalLimited(45)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                                .or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)))
                        .where('#', Predicates.air())
                        .build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/secure_maceration_casing"),
                        ResourceLocation.parse("gtceu:block/multiblock/gcym/large_maceration_tower"))
                .register();
    }

    @Override
    public GTRegistrate getRegistrate() {
        return REGISTRATE;
    }

    @Override
    public void gtInitComplete() {}
    @Override public void addRecipes(net.minecraft.data.recipes.RecipeOutput provider) { AstroRecipes.init(provider); }
    
}