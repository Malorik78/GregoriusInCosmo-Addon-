package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.RotationState;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.kind.GTRecipe;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.data.material.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.GTRecipeModifiers;
import com.gregtechceu.gtceu.data.recipe.GTRecipeTypes;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class SpaceElevatorBuilder {
    public static BlockEntry<Block> BASE_CASING, SUPPORT_STRUCTURE, INTERNAL_STRUCTURE, MOTOR_CASING, ELEVATOR_CABLE, SPACEPORT_FLOOR;
    public static GTRecipeType SPACE_ELEVATOR_RECIPES;
    public static MultiblockMachineDefinition SPACE_ELEVATOR;

    private static BlockEntry<Block> regBlock(GTRegistrate reg, String id) {
        return reg.block(id, Block::new).initialProperties(() -> Blocks.NETHERITE_BLOCK)
                .properties(p -> BlockBehaviour.Properties.of().strength(10f, 1200f).requiresCorrectToolForDrops())
                .simpleItem().register();
    }

    public static void registerAll(GTRegistrate reg) {
        BASE_CASING = regBlock(reg, "space_elevator_base");
        SUPPORT_STRUCTURE = regBlock(reg, "space_elevator_support");
        INTERNAL_STRUCTURE = regBlock(reg, "space_elevator_internal");
        MOTOR_CASING = regBlock(reg, "space_elevator_motor");
        ELEVATOR_CABLE = regBlock(reg, "space_elevator_cable");
        SPACEPORT_FLOOR = regBlock(reg, "spaceport_floor");

        SPACE_ELEVATOR_RECIPES = GTRecipeTypes.register("space_elevator", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(4, 6, 2, 2);

        SPACE_ELEVATOR = reg.multiblock("space_elevator", SpaceElevatorMachine::new)
                .langValue("Space Elevator")
                .recipeTypes(SPACE_ELEVATOR_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(BASE_CASING)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT)
                .pattern(def -> {
                    FactoryBlockPattern pat = FactoryBlockPattern.start();
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(SpaceElevatorBuilder.class.getResourceAsStream("/assets/gic/space_elevator_shape.txt"), StandardCharsets.UTF_8))) {
                        for (String line : br.lines().filter(l -> !l.isBlank()).toList()) pat.aisle(line.split(","));
                    } catch (Exception e) { throw new RuntimeException(e); }
                    return pat.where('K', Predicates.controller(Predicates.blocks(def.get())))
                            .where('A', Predicates.blocks(SPACEPORT_FLOOR.get()))
                            .where('B', Predicates.blocks(ELEVATOR_CABLE.get()))
                            .where('C', Predicates.blocks(MOTOR_CASING.get()))
                            .where('D', Predicates.blocks(BASE_CASING.get()).setMinGlobalLimited(80)
                                    .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                    .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                                    .or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)))
                            .where('E', Predicates.blocks(SUPPORT_STRUCTURE.get()))
                            .where('F', Predicates.blocks(INTERNAL_STRUCTURE.get()))
                            .where('H', Predicates.frames(GTMaterials.Neutronium))
                            .where('M', Predicates.blocks(BASE_CASING.get()))
                            .where('I', Predicates.blocks(INTERNAL_STRUCTURE.get()))
                            .where('X', Predicates.blocks(SUPPORT_STRUCTURE.get()))
                            .where('-', Predicates.any())
                            .build();
                })
                .workableCasingModel(ResourceLocation.parse("gic:block/space_elevator/base_casing"),
                        ResourceLocation.parse("gtceu:block/multiblock/large_chemical_reactor"))
                .register();
    }

    public static class SpaceElevatorMachine extends WorkableElectricMultiblockMachine {
        public SpaceElevatorMachine(IMachineBlockEntity holder) { super(holder); }
        @Override
        public boolean beforeWorking(GTRecipe recipe) {
            BlockPos top = getPos().above(35);
            if (getLevel() != null && !getLevel().canSeeSky(top)) return false;
            return super.beforeWorking(recipe);
        }
    }
}