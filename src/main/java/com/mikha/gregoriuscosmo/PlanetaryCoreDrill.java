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
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.kind.GTRecipe;
import com.gregtechceu.gtceu.common.recipe.builder.GTRecipeBuilder;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PlanetaryCoreDrill {
    public static boolean ALLOW_VANILLA_DIMS_TEST = true;
    public static GTRecipeType PLANETARY_CORE_DRILLING;
    public static MultiblockMachineDefinition PLANETARY_CORE_DRILL;

    public static void registerAll(GTRegistrate reg) {
        PLANETARY_CORE_DRILLING = GTRecipeTypes.register("planetary_core_drilling", GTRecipeTypes.MULTIBLOCK)
                .setMaxIOSize(3, 9, 3, 6)
                .setEUIO(IO.IN)
                .setSlotOverlay(false, false, GuiTextures.SOLIDIFIER_OVERLAY)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);

        PLANETARY_CORE_DRILL = reg.multiblock("planetary_core_drill", PlanetaryCoreDrillMachine::new)
                .langValue("Planetary Core Drill")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeTypes(PLANETARY_CORE_DRILLING)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.PERFECT_OVERCLOCK))
                .appearanceBlock(GCYMBlocks.CASING_ATOMIC)
                .pattern(def -> AstroMultiblocksBuilder.loadPattern("/assets/gic/planetary_core_drill_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get()))
                        .where('H', Predicates.blocks(GCYMBlocks.CASING_ATOMIC.get())
                                .or(Predicates.abilities(PartAbility.IMPORT_ITEMS, PartAbility.EXPORT_ITEMS, PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.MAINTENANCE, PartAbility.PARALLEL_HATCH))
                                .or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/atomic_casing"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();
    }

    public static class PlanetaryCoreDrillLogic extends RecipeLogic {
        public PlanetaryCoreDrillLogic(PlanetaryCoreDrillMachine machine) {
            super(machine);
        }

        @Override
        public PlanetaryCoreDrillMachine getMachine() {
            return (PlanetaryCoreDrillMachine) super.getMachine();
        }

        private @Nullable GTRecipe buildCoreDrillRecipe() {
            if (!(getMachine().getLevel() instanceof ServerLevel sl)) return null;
            if (getMachine().isForbiddenDimension() || getMachine().isDuplicateOnPlanet()) return null;

            String dimPath = sl.dimension().location().getPath();
            ItemStack mainDrop = new ItemStack(Items.RAW_GOLD, 64);
            ItemStack secDrop = new ItemStack(Items.RAW_IRON, 64);
            FluidStack fluidDrop = new FluidStack(Fluids.LAVA, 16000);

            if (dimPath.contains("moon")) {
                mainDrop = new ItemStack(Items.QUARTZ, 64);
                secDrop = new ItemStack(Items.RAW_IRON, 64);
            } else if (dimPath.contains("mars")) {
                mainDrop = new ItemStack(Items.RAW_COPPER, 64);
                secDrop = new ItemStack(Items.REDSTONE, 64);
            }

            GTRecipe recipe = GTRecipeBuilder.ofRaw()
                    .duration(100)
                    .EUt(GTValues.VA[GTValues.UHV])
                    .outputItems(mainDrop)
                    .outputItems(secDrop)
                    .outputFluids(fluidDrop)
                    .build();

            if (RecipeHelper.matchContents(getMachine(), recipe).isSuccess()) {
                return recipe;
            }
            return null;
        }

        @Override
        public void findAndHandleRecipe() {
            if (!(getMachine().getLevel() instanceof ServerLevel)) return;
            this.lastRecipe = null;
            GTRecipe recipe = buildCoreDrillRecipe();
            if (recipe != null) {
                setupRecipe(recipe);
            }
        }

        @Override
        public void onRecipeFinish() {
            machine.afterWorking();
            if (lastRecipe != null) {
                RecipeHelper.handleRecipeIO(machine, lastRecipe, IO.OUT, this.chanceCaches);
            }
            GTRecipe next = buildCoreDrillRecipe();
            if (next != null) {
                setupRecipe(next);
                return;
            }
            if (suspendAfterFinish) {
                setStatus(Status.SUSPEND);
                suspendAfterFinish = false;
            } else {
                setStatus(Status.IDLE);
            }
            this.progress = 0;
            this.duration = 0;
        }
    }

    public static class PlanetaryCoreDrillMachine extends WorkableElectricMultiblockMachine {
        public static final Set<PlanetaryCoreDrillMachine> INSTANCES = Collections.newSetFromMap(new ConcurrentHashMap<>());

        public PlanetaryCoreDrillMachine(IMachineBlockEntity holder) {
            super(holder);
        }

        @Override
        protected RecipeLogic createRecipeLogic(Object... args) {
            return new PlanetaryCoreDrillLogic(this);
        }

        @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
        @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }

        public boolean isForbiddenDimension() {
            Level lvl = getLevel();
            if (lvl == null) return true;
            if (ALLOW_VANILLA_DIMS_TEST) return false;
            var key = lvl.dimension();
            return key == Level.OVERWORLD || key == Level.NETHER || key == Level.END;
        }

        public boolean isDuplicateOnPlanet() {
            Level lvl = getLevel();
            if (lvl == null) return false;
            for (var other : INSTANCES) {
                if (other != this && other.getLevel() == lvl && other.isFormed() && other.isActive()) return true;
            }
            return false;
        }

        @Override
        public void addDisplayText(List<Component> textList) {
            super.addDisplayText(textList);
            MultiblockDiagnostics.appendErrorInfo(this, textList);
            if (isForbiddenDimension()) textList.add(Component.literal("ERROR: Forbidden in Overworld / Nether / End!").withStyle(ChatFormatting.RED));
else if (isDuplicateOnPlanet()) textList.add(Component.literal("ERROR: Only 1 Planetary Core Drill per planet!").withStyle(ChatFormatting.RED));
else textList.add(Component.literal("Planet Core Link: LOCKED & READY").withStyle(ChatFormatting.AQUA));
}
}
@OnlyIn(Dist.CLIENT)
public static void onRenderLevelStage(RenderLevelStageEvent event) {
if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PlanetaryCoreDrillMachine.INSTANCES.isEmpty()) return;
var mc = Minecraft.getInstance();
if (mc.level == null) return;
PoseStack ps = event.getPoseStack();
Vec3 cam = event.getCamera().getPosition();
float time = (mc.level.getGameTime() % 24000L) + event.getPartialTick().getGameTimeDeltaPartialTick(true);
var buf = mc.renderBuffers().bufferSource();
var vcGlow = buf.getBuffer(RenderType.entityTranslucentEmissive(ResourceLocation.parse("minecraft:textures/misc/white.png")));
for (PlanetaryCoreDrillMachine m : PlanetaryCoreDrillMachine.INSTANCES) {
if (m.getLevel() != mc.level || !m.isFormed() || !m.isActive() || m.isForbiddenDimension()) continue;
var pos = m.getPos();
var back = m.getFrontFacing().getOpposite();
ps.pushPose();
ps.translate(pos.getX() + 0.5 + back.getStepX() * 10.0 - cam.x, pos.getY() + 17.0 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 10.0 - cam.z);
var mat = ps.last().pose();
float rIn = 0.55f + (float)Math.sin(time * 0.35f) * 0.08f;
float rOut = 1.25f + (float)Math.cos(time * 0.22f) * 0.16f;
float depth = -340.0f;
for (int j = 0; j != 32; j++) {
float a0 = (float)(2.0 * Math.PI * j / 32), a1 = (float)(2.0 * Math.PI * (j + 1) / 32);
float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
vcGlow.addVertex(mat, rIn*c0, 0f, rIn*s0).setColor(255,248,215,250).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rIn*c0, depth, rIn*s0).setColor(255,215,120,250).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rIn*c1, depth, rIn*s1).setColor(255,215,120,250).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rIn*c1, 0f, rIn*s1).setColor(255,248,215,250).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c0, 0f, rOut*s0).setColor(75,205,255,115).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c0, depth, rOut*s0).setColor(255,140,40,95).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c1, depth, rOut*s1).setColor(255,140,40,95).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c1, 0f, rOut*s1).setColor(75,205,255,115).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
}
ps.popPose();
}
buf.endBatch();
}
}