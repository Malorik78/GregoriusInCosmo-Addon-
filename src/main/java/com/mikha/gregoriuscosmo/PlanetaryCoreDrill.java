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
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.common.recipe.builder.GTRecipeBuilder;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PlanetaryCoreDrill {
    public static boolean ALLOW_VANILLA_DIMS_TEST = true;
    public static GTRecipeType PLANETARY_CORE_DRILLING;
    public static MultiblockMachineDefinition PLANETARY_CORE_DRILL;

    public record PlanetYield(String dimKey, String label, List<ItemStack> items, List<FluidStack> fluids) {}
    public static final Map<String, PlanetYield> PLANET_YIELDS = new LinkedHashMap<>();

    static {
        PLANET_YIELDS.put("overworld", new PlanetYield("overworld", "Overworld (Test Core)",
                List.of(new ItemStack(Items.RAW_GOLD, 64), new ItemStack(Items.RAW_IRON, 64), new ItemStack(Items.DIAMOND, 16)),
                List.of(new FluidStack(Fluids.LAVA, 16000))));
        PLANET_YIELDS.put("moon", new PlanetYield("moon", "Moon (Lunar Crust)",
                List.of(new ItemStack(Items.QUARTZ, 64), new ItemStack(Items.RAW_IRON, 64), new ItemStack(Items.GLOWSTONE_DUST, 32)),
                List.of(new FluidStack(Fluids.LAVA, 8000))));
        PLANET_YIELDS.put("mars", new PlanetYield("mars", "Mars (Ferric Core)",
                List.of(new ItemStack(Items.RAW_COPPER, 64), new ItemStack(Items.REDSTONE, 64), new ItemStack(Items.RAW_IRON, 64)),
                List.of(new FluidStack(Fluids.LAVA, 12000))));
    }

    public static PlanetYield getYieldForDimension(String dimPath) {
        for (var entry : PLANET_YIELDS.entrySet()) {
            if (dimPath.contains(entry.getKey())) return entry.getValue();
        }
        return PLANET_YIELDS.get("overworld");
    }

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
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_ORBITAL_TRUSS.get()))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_ORBITAL_TRUSS.get())
                                .or(Predicates.abilities(PartAbility.IMPORT_ITEMS, PartAbility.EXPORT_ITEMS, PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS, PartAbility.MAINTENANCE, PartAbility.PARALLEL_HATCH))
                                .or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)).or(Predicates.blocks(IndustrialInfoPanels.TELEMETRY_SENSOR_HATCH.get())))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_clean_stainless_steel"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();
    }

    public static void registerEmiRecipes(net.minecraft.world.item.crafting.RecipeManager rm) { if (PLANETARY_CORE_DRILLING == null) return;
        var list = new ArrayList<net.minecraft.world.item.crafting.RecipeHolder<?>>(rm.getRecipes());
        boolean changed = false;
        for (var py : PLANET_YIELDS.values()) {
            var rid = ResourceLocation.fromNamespaceAndPath("gic", "planetary_core_drilling/" + py.dimKey());
            if (rm.byKey(rid).isPresent()) continue;
            var b = PLANETARY_CORE_DRILLING.recipeBuilder(rid)
                    .duration(200)
                    .EUt(GTValues.VA[GTValues.HV]);
            for (var it : py.items()) b.outputItems(it.copy());
            for (var fl : py.fluids()) b.outputFluids(fl.copy());
            b.save(new net.minecraft.data.recipes.RecipeOutput() {
                @Override public void accept(ResourceLocation id, net.minecraft.world.item.crafting.Recipe<?> r, @Nullable net.minecraft.advancements.AdvancementHolder adv, net.neoforged.neoforge.common.conditions.ICondition... conds) {
                    list.add(new net.minecraft.world.item.crafting.RecipeHolder<>(id, r));
                    if (r instanceof GTRecipe gtr) PLANETARY_CORE_DRILLING.getLookup().addRecipe(gtr);
                }
                @Override public net.minecraft.advancements.Advancement.Builder advancement() { return net.minecraft.advancements.Advancement.Builder.recipeAdvancement(); }
            });
            changed = true;
        }
        if (changed) rm.replaceRecipes(list);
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
            var m = getMachine();
            if (!(m.getLevel() instanceof ServerLevel sl)) return null;
            if (m.isForbiddenDimension() || m.isDuplicateOnPlanet()) return null;

            long maxV = m.getMaxVoltage();
            if (maxV < GTValues.V[GTValues.UHV]) return null;

            if (!m.shaftBored) {
                GTRecipe boreStep = GTRecipeBuilder.ofRaw()
                        .duration(40)
                        .EUt(GTValues.VA[GTValues.HV])
                        .build();
                ModifierFunction ocBore = GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.PERFECT_OVERCLOCK).getModifier(m, boreStep); if (ocBore != null) boreStep = ocBore.apply(boreStep);
                if (RecipeHelper.matchContents(m, boreStep).isSuccess()) return boreStep;
                return null;
            }

            PlanetYield py = getYieldForDimension(sl.dimension().location().getPath());
            var rb = GTRecipeBuilder.ofRaw()
                    .duration(200)
                    .EUt(GTValues.VA[GTValues.HV]);
            for (var it : py.items()) rb.outputItems(it.copy());
            for (var fl : py.fluids()) rb.outputFluids(fl.copy());

            GTRecipe recipe = applyOverclockAndParallel(m, rb.build());
            if (RecipeHelper.matchContents(m, recipe).isSuccess()) {
                return recipe;
            }
            return null;
        }

        private GTRecipe applyOverclockAndParallel(PlanetaryCoreDrillMachine m, GTRecipe base) {
            GTRecipe res = base;
            ModifierFunction parallelFn = GTRecipeModifiers.PARALLEL_HATCH.getModifier(m, res);
            if (parallelFn != null) res = parallelFn.apply(res);
            ModifierFunction ocFn = GTRecipeModifiers.ELECTRIC_OVERCLOCK.apply(OverclockingLogic.PERFECT_OVERCLOCK).getModifier(m, res);
            if (ocFn != null) res = ocFn.apply(res);
            return res;
        }

        @Override
        public void serverTick() { super.serverTick(); getMachine().beamActive = isWorking(); }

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
var m = getMachine();
machine.afterWorking();
if (!m.shaftBored) {
m.boreShaftStep();
} else if (lastRecipe != null) {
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
protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(PlanetaryCoreDrillMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);
public static final Set<PlanetaryCoreDrillMachine> INSTANCES = Collections.newSetFromMap(new ConcurrentHashMap<>());
@Persisted @DescSynced public boolean shaftBored = false;
        @DescSynced public boolean beamActive = false;
@Persisted @DescSynced public int currentBoreY = Integer.MIN_VALUE;
public PlanetaryCoreDrillMachine(IMachineBlockEntity holder) {
super(holder);
}
@Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }
@Override
protected RecipeLogic createRecipeLogic(Object... args) {
return new PlanetaryCoreDrillLogic(this);
}
@Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
@Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }
public BlockPos getShaftCenterTop() {
var back = getFrontFacing().getOpposite();
return getPos().offset(back.getStepX() * 10, -2, back.getStepZ() * 10);
}
public void boreShaftStep() {
if (!(getLevel() instanceof ServerLevel sl)) return;
BlockPos top = getShaftCenterTop();
int minY = sl.getMinBuildHeight();
if (currentBoreY == Integer.MIN_VALUE || currentBoreY > top.getY()) {
currentBoreY = top.getY();
}
int targetY = Math.max(minY, currentBoreY - 16);
boolean hitBedrock = false;
for (int y = currentBoreY; y >= targetY; y--) {
for (int dx = -1; dx <= 1; dx++) {
for (int dz = -1; dz <= 1; dz++) {
BlockPos bp = new BlockPos(top.getX() + dx, y, top.getZ() + dz);
var state = sl.getBlockState(bp);
if (state.is(Blocks.BEDROCK)) {
hitBedrock = true;
} else if (!state.isAir()) {
sl.setBlock(bp, Blocks.AIR.defaultBlockState(), 3);
}
}
}
if (hitBedrock) break;
}
currentBoreY = targetY - 1;
if (hitBedrock || currentBoreY <= minY + 5) {
shaftBored = true;
}
}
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
if (isForbiddenDimension()) {
textList.add(Component.literal("ERROR: Forbidden in Overworld / Nether / End!").withStyle(ChatFormatting.RED));
} else if (isDuplicateOnPlanet()) {
textList.add(Component.literal("ERROR: Only 1 Planetary Core Drill per planet!").withStyle(ChatFormatting.RED));
} else if (!shaftBored) {
int yShow = (currentBoreY == Integer.MIN_VALUE) ? getPos().getY() - 2 : currentBoreY;
textList.add(Component.literal("Phase 1: Boring Shaft to Bedrock (Y=" + yShow + ")").withStyle(ChatFormatting.GOLD));
} else {
String dimPath = getLevel() != null ? getLevel().dimension().location().getPath() : "overworld";
PlanetYield py = getYieldForDimension(dimPath);
textList.add(Component.literal("Phase 2: Core Extraction [" + py.label() + "]").withStyle(ChatFormatting.AQUA));
}
}
}
@OnlyIn(Dist.CLIENT)
public static void onRenderLevelStage(RenderLevelStageEvent event) {
if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || PlanetaryCoreDrillMachine.INSTANCES.isEmpty()) return;
var mc = Minecraft.getInstance();
if (mc.level == null) return;
PoseStack ps = event.getPoseStack();
Vec3 cam = event.getCamera().getPosition();
float time = (mc.level.getGameTime() % 24000L) + event.getPartialTick().getGameTimeDeltaPartialTick(true);
var buf = mc.renderBuffers().bufferSource();
var vcGlow = buf.getBuffer(RenderType.entityTranslucentEmissive(ResourceLocation.parse("minecraft:textures/misc/white.png")));
for (PlanetaryCoreDrillMachine m : PlanetaryCoreDrillMachine.INSTANCES) {
if (m.getLevel() == null || !m.getLevel().dimension().equals(mc.level.dimension())) continue;
if (!m.isFormed() || !m.beamActive || m.isForbiddenDimension()) continue;
var pos = m.getPos();
var back = m.getFrontFacing().getOpposite();
ps.pushPose();
ps.translate(pos.getX() + 0.5 + back.getStepX() * 10.0 - cam.x, pos.getY() + 23.0 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 10.0 - cam.z);
var mat = ps.last().pose();
float rIn = 0.65f + (float)Math.sin(time * 0.35f) * 0.10f;
float rOut = 1.45f + (float)Math.cos(time * 0.22f) * 0.18f;
float depth = -360.0f;
for (int j = 0; j < 32; j++) {
float a0 = (float)(2.0 * Math.PI * j / 32), a1 = (float)(2.0 * Math.PI * (j + 1) / 32);
float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
vcGlow.addVertex(mat, rIn*c0, 0f, rIn*s0).setColor(255,250,220,255).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rIn*c0, depth, rIn*s0).setColor(255,205,100,255).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rIn*c1, depth, rIn*s1).setColor(255,205,100,255).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rIn*c1, 0f, rIn*s1).setColor(255,250,220,255).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c0, 0f, rOut*s0).setColor(60,210,255,145).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c0, depth, rOut*s0).setColor(255,120,30,120).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c1, depth, rOut*s1).setColor(255,120,30,120).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, rOut*c1, 0f, rOut*s1).setColor(60,210,255,145).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
}
ps.popPose();
}
buf.endBatch();
}
}