package com.mikha.gregoriuscosmo;
import com.gregtechceu.gtceu.api.machine.RotationState;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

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
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WirelessGridMultiblocks {
    private static final UUID DEFAULT_OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public static MachineDefinition TRANSMITTER_BEACON_HATCH;
    public static MachineDefinition RECEIVER_BEACON_HATCH;

    public static MultiblockMachineDefinition ENERGY_MONUMENT;
    public static MultiblockMachineDefinition ENERGY_DIFFUSER_CUBE;
    public static MultiblockMachineDefinition DIMENSIONAL_TRANSMITTER;
    public static MultiblockMachineDefinition DIMENSIONAL_RECEIVER;

    public static void registerAll(GTRegistrate reg) {
        TRANSMITTER_BEACON_HATCH = reg.machine("transmitter_beacon_hatch", TransmitterBeaconHatch::new)
                .langValue("Dimensional Transmitter Beacon Hatch")
                .tier(GTValues.UHV)
                .overlayTieredHullModel("laser_target_hatch")
                .register();

        RECEIVER_BEACON_HATCH = reg.machine("receiver_beacon_hatch", ReceiverBeaconHatch::new)
                .langValue("Dimensional Receiver Beacon Hatch")
                .tier(GTValues.UHV)
                .overlayTieredHullModel("laser_source_hatch")
                .register();

        ENERGY_MONUMENT = reg.multiblock("energy_monument", EnergyMonumentMachine::new)
                .langValue("Quantum Energy Monument")
                .recipeTypes(GTRecipeTypes.DUMMY_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(() -> AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get())
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("CCCCC", "CGGGC", "CGGGC", "CGGGC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .aisle("CFFFC", "G---G", "G---G", "G---G", "G---G", "G---G", "G---G", "CFFFC")
                        .aisle("CFFFC", "G---G", "G---G", "G---G", "G---G", "G---G", "G---G", "CFFFC")
                        .aisle("CFFFC", "G---G", "G---G", "G---G", "G---G", "G---G", "G---G", "CFFFC")
                        .aisle("CCKCC", "CGMGC", "CGGGC", "CGGGC", "CGGGC", "CGGGC", "CGGGC", "CCCCC")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get()))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(AstroCoilsAndCasings.COIL_STELLAR_SUPERALLOY.get()))
                        .where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                        .where('-', Predicates.any())
                        .build())
                .workableCasingModel(ResourceLocation.parse("gic:block/casing_stellar_containment"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        ENERGY_DIFFUSER_CUBE = reg.multiblock("energy_diffuser_cube", EnergyDiffuserMachine::new)
                .langValue("Energy Diffuser & Step-Down Cube")
                .recipeTypes(GTRecipeTypes.DUMMY_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(() -> AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get())
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("CCC", "CGC", "CCC")
                        .aisle("CFC", "G-G", "CFC")
                        .aisle("CKC", "CGC", "CCC")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get()))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(AstroCoilsAndCasings.COIL_STELLAR_SUPERALLOY.get()))
                        .where('-', Predicates.any())
                        .build())
                .workableCasingModel(ResourceLocation.parse("gic:block/casing_stellar_containment"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        DIMENSIONAL_TRANSMITTER = reg.multiblock("dimensional_transmitter", DimensionalTransmitterMachine::new)
                .langValue("Dimensional Transmitter Rack")
                .recipeTypes(GTRecipeTypes.DUMMY_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(() -> AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get())
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("C", "F", "G", "F", "C")
                        .aisle("K", "T", "G", "F", "C")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get()))
                        .where('F', Predicates.blocks(AstroCoilsAndCasings.COIL_STELLAR_SUPERALLOY.get()))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('T', Predicates.blocks(TRANSMITTER_BEACON_HATCH.get()).setExactLimit(1))
                        .build())
                .workableCasingModel(ResourceLocation.parse("gic:block/casing_stellar_containment"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();

        DIMENSIONAL_RECEIVER = reg.multiblock("dimensional_receiver", DimensionalReceiverMachine::new)
                .langValue("Dimensional Receiver Rack")
                .recipeTypes(GTRecipeTypes.DUMMY_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(() -> AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get())
                .pattern(def -> FactoryBlockPattern.start()
                        .aisle("C", "F", "G", "F", "C")
                        .aisle("K", "R", "G", "F", "C")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_STELLAR_CONTAINMENT.get()))
                        .where('F', Predicates.blocks(AstroCoilsAndCasings.COIL_STELLAR_SUPERALLOY.get()))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('R', Predicates.blocks(RECEIVER_BEACON_HATCH.get()).setExactLimit(1))
                        .build())
                .workableCasingModel(ResourceLocation.parse("gic:block/casing_stellar_containment"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .register();
    }

    public static class TransmitterBeaconHatch extends MultiblockPartMachine {
        public TransmitterBeaconHatch(IMachineBlockEntity holder) { super(holder); }
    }

    public static class ReceiverBeaconHatch extends MultiblockPartMachine {
        public ReceiverBeaconHatch(IMachineBlockEntity holder) { super(holder); }
    }

    public static class EnergyMonumentMachine extends MultiblockControllerMachine implements IUIMachine {
        public static final Set<EnergyMonumentMachine> INSTANCES = Collections.newSetFromMap(new ConcurrentHashMap<>());
        private TickableSubscription sub;

        public EnergyMonumentMachine(IMachineBlockEntity holder) { super(holder); }

        @Override public void onLoad() {
            super.onLoad();
            INSTANCES.add(this);
            if (!isRemote()) sub = subscribeServerTick(sub, this::syncState);
        }

        @Override public void onUnload() {
            super.onUnload();
            INSTANCES.remove(this);
            if (sub != null) { sub.unsubscribe(); sub = null; }
            if (getLevel() instanceof ServerLevel sl) {
                UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
WirelessGridData.get(sl).getGrid(owner).activeMonuments.remove(sl.dimension().location());
}
}
private void syncState() {
if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
var gd = WirelessGridData.get(sl);
var grid = gd.getGrid(owner);
ResourceLocation dim = sl.dimension().location();
String id = "MON_" + dim.getPath() + "_" + getPos().toShortString().replace(" ", "");
if (isFormed()) {
grid.activeMonuments.add(dim);
gd.registerOrUpdateNode(owner, id, WirelessGridData.NodeType.MONUMENT, dim, getPos());
} else {
grid.activeMonuments.remove(dim);
}
}
@Override
public ModularUI createUI(Player player) {
var root = new WidgetGroup(0, 0, 220, 140);
root.setBackground(GuiTextures.BACKGROUND);
root.addWidget(new LabelWidget(10, 8, "Quantum Energy Monument (64A Out)"));
var panel = new WidgetGroup(8, 24, 204, 108);
panel.setBackground(GuiTextures.DISPLAY);
panel.addWidget(new ComponentPanelWidget(6, 6, list -> {
if (!isFormed()) {
list.add(Component.literal("Structure: NOT FORMED").withStyle(ChatFormatting.RED));
return;
}
list.add(Component.literal("Status: ACTIVE (64A Output Cap)").withStyle(ChatFormatting.AQUA));
if (getLevel() instanceof ServerLevel sl) {
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
var grid = WirelessGridData.get(sl).getGrid(owner);
list.add(Component.literal("Stored: " + WirelessGridParts.formatUnits(grid.storedEU) + "EU").withStyle(ChatFormatting.GOLD));
list.add(Component.literal("In: +" + WirelessGridParts.formatUnits(grid.lastTickIn) + "EU/t | Out: -" + WirelessGridParts.formatUnits(grid.lastTickOut) + "EU/t").withStyle(ChatFormatting.GREEN));
list.add(Component.literal("Dim Bridge: " + (!grid.activeTransmitters.isEmpty() ? "ONLINE" : "LOCAL ONLY")).withStyle(ChatFormatting.LIGHT_PURPLE));
}
}));
root.addWidget(panel);
return new ModularUI(220, 140, this, player).widget(root);
}
}
public static class EnergyDiffuserMachine extends MultiblockControllerMachine implements IUIMachine {
public static final Set<EnergyDiffuserMachine> INSTANCES = Collections.newSetFromMap(new ConcurrentHashMap<>());
protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(EnergyDiffuserMachine.class, MultiblockControllerMachine.MANAGED_FIELD_HOLDER);
@Persisted public int inputTier = GTValues.OpV;
@Persisted public int outputTier = GTValues.UXV;
@Persisted public String parentNodeId = "";
private TickableSubscription sub;
public EnergyDiffuserMachine(IMachineBlockEntity holder) { super(holder); }
@Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }
@Override public void onLoad() {
super.onLoad();
INSTANCES.add(this);
if (!isRemote()) sub = subscribeServerTick(sub, this::syncState);
}
@Override public void onUnload() {
super.onUnload();
INSTANCES.remove(this);
if (sub != null) { sub.unsubscribe(); sub = null; }
}
public String getNodeId() {
String dimPath = getLevel() != null ? getLevel().dimension().location().getPath() : "world";
return "CUBE_" + dimPath + "_" + getPos().toShortString().replace(" ", "");
}
private void syncState() {
if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl) || !isFormed()) return;
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
var gd = WirelessGridData.get(sl);
var info = gd.registerOrUpdateNode(owner, getNodeId(), WirelessGridData.NodeType.DIFFUSER, sl.dimension().location(), getPos());
info.inputTier = this.inputTier;
info.outputTier = this.outputTier;
info.parentId = this.parentNodeId;
}
@Override
public ModularUI createUI(Player player) {
var root = new WidgetGroup(0, 0, 230, 165);
root.setBackground(GuiTextures.BACKGROUND);
root.addWidget(new LabelWidget(10, 8, "Energy Diffuser Cube (x4 Amps/Tier)"));
var panel = new WidgetGroup(8, 24, 214, 76);
panel.setBackground(GuiTextures.DISPLAY);
panel.addWidget(new ComponentPanelWidget(6, 6, list -> {
if (!isFormed()) {
list.add(Component.literal("Structure: NOT FORMED").withStyle(ChatFormatting.RED));
return;
}
int step = Math.max(0, inputTier - outputTier);
long mult = 1L << Math.min(20, step * 2);
long cap = 64L * mult;
list.add(Component.literal("ID: " + getNodeId()).withStyle(ChatFormatting.YELLOW));
list.add(Component.literal("In Tier: " + GTValues.VN[inputTier] + " -> Out Tier: " + GTValues.VN[outputTier]).withStyle(ChatFormatting.AQUA));
list.add(Component.literal("Step-Down x" + mult + " => Max Capacity: " + cap + " A").withStyle(ChatFormatting.GREEN));
}));
root.addWidget(panel);
root.addWidget(new ButtonWidget(10, 106, 98, 18, GuiTextures.BUTTON, cd -> {
inputTier = (inputTier + 1) > GTValues.OpV ? GTValues.LV : inputTier + 1;
if (outputTier > inputTier) outputTier = inputTier;
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("In Tier +")));
root.addWidget(new ButtonWidget(122, 106, 98, 18, GuiTextures.BUTTON, cd -> {
outputTier = (outputTier - 1) < GTValues.LV ? inputTier : outputTier - 1;
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Out Tier -")));
root.addWidget(new ButtonWidget(10, 130, 210, 18, GuiTextures.BUTTON, cd -> {
if (getLevel() instanceof ServerLevel sl) {
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
var keys = new ArrayList<>(WirelessGridData.get(sl).getGrid(owner).nodes.keySet());
keys.remove(getNodeId());
if (keys.isEmpty()) parentNodeId = "";
else {
int idx = keys.indexOf(parentNodeId);
parentNodeId = (idx + 1 >= keys.size()) ? "" : keys.get(idx + 1);
}
}
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Cycle Source Node (Monument/Cube)")));
return new ModularUI(230, 165, this, player).widget(root);
}
}
public static class DimensionalTransmitterMachine extends MultiblockControllerMachine {
private TickableSubscription sub;
public DimensionalTransmitterMachine(IMachineBlockEntity holder) { super(holder); }
@Override public void onLoad() { super.onLoad(); if (!isRemote()) sub = subscribeServerTick(sub, this::tickRack); }
@Override public void onUnload() {
super.onUnload();
if (sub != null) { sub.unsubscribe(); sub = null; }
if (getLevel() instanceof ServerLevel sl) {
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
WirelessGridData.get(sl).getGrid(owner).activeTransmitters.remove(sl.dimension().location());
}
}
private void tickRack() {
if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
var set = WirelessGridData.get(sl).getGrid(owner).activeTransmitters;
if (isFormed()) set.add(sl.dimension().location()); else set.remove(sl.dimension().location());
}
}
public static class DimensionalReceiverMachine extends MultiblockControllerMachine {
private TickableSubscription sub;
public DimensionalReceiverMachine(IMachineBlockEntity holder) { super(holder); }
@Override public void onLoad() { super.onLoad(); if (!isRemote()) sub = subscribeServerTick(sub, this::tickRack); }
@Override public void onUnload() {
super.onUnload();
if (sub != null) { sub.unsubscribe(); sub = null; }
if (getLevel() instanceof ServerLevel sl) {
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
WirelessGridData.get(sl).getGrid(owner).activeReceivers.remove(sl.dimension().location());
}
}
private void tickRack() {
if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
UUID owner = getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER;
var set = WirelessGridData.get(sl).getGrid(owner).activeReceivers;
if (isFormed()) set.add(sl.dimension().location()); else set.remove(sl.dimension().location());
}
}
@OnlyIn(Dist.CLIENT)
public static void onRenderLevelStage(RenderLevelStageEvent event) {
if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
if (EnergyMonumentMachine.INSTANCES.isEmpty() && EnergyDiffuserMachine.INSTANCES.isEmpty()) return;
var mc = Minecraft.getInstance();
if (mc.level == null) return;
PoseStack ps = event.getPoseStack();
Vec3 cam = event.getCamera().getPosition();
float time = (mc.level.getGameTime() % 24000L) + event.getPartialTick().getGameTimeDeltaPartialTick(true);
var buf = mc.renderBuffers().bufferSource();
var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
var vcGlow = buf.getBuffer(RenderType.entityTranslucentEmissive(texWhite));
                        for (EnergyMonumentMachine m : EnergyMonumentMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 2.0 - cam.x, pos.getY() + 4.0 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 2.0 - cam.z);
            var mat = ps.last().pose();

            // 1. Upper and lower golden-amber emitter toroids
            float[] capsY = {2.55f, -2.55f};
            for (float cy : capsY) {
                for (int j = 0; j != 48; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 48), a1 = (float)(2.0 * Math.PI * (j + 1) / 48);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcGlow.addVertex(mat, 0.55f*c0, cy, 0.55f*s0).setColor(255,185,45,235).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(mat, 1.05f*c0, cy, 1.05f*s0).setColor(255,120,20,65).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(mat, 1.05f*c1, cy, 1.05f*s1).setColor(255,120,20,65).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(mat, 0.55f*c1, cy, 0.55f*s1).setColor(255,185,45,235).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            // 2. Central white-hot plasma arc core
            float rCore = 0.22f + (float)Math.sin(time * 0.28f) * 0.04f;
            for (int j = 0; j != 24; j++) {
                float a0 = (float)(2.0 * Math.PI * j / 24), a1 = (float)(2.0 * Math.PI * (j + 1) / 24);
                float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                vcGlow.addVertex(mat, rCore*c0, -2.55f, rCore*s0).setColor(220,245,255,245).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(mat, rCore*c0,  2.55f, rCore*s0).setColor(220,245,255,245).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(mat, rCore*c1,  2.55f, rCore*s1).setColor(220,245,255,245).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(mat, rCore*c1, -2.55f, rCore*s1).setColor(220,245,255,245).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
            }

            // 3. 4 Jagged High-Voltage Electric Arcs jumping between upper and lower emitters
            int stepTick = (int)(time * 0.5f);
            for (int arc = 0; arc != 4; arc++) {
                double baseAng = arc * (Math.PI / 2.0) + Math.sin(stepTick * 1.37 + arc * 2.1) * 0.65;
                float prevX = (float)Math.cos(baseAng) * 0.85f;
                float prevZ = (float)Math.sin(baseAng) * 0.85f;
                float prevY = -2.50f;
                int segs = 6;
                for (int s = 1; s <= segs; s++) {
                    float t = (float)s / segs;
                    float ny = -2.50f + t * 5.00f;
                    float jitter = (s == segs) ? 0f : 0.42f * (float)Math.sin(t * Math.PI);
                    double jAng = baseAng + Math.sin(stepTick * 3.1 + s * 4.7 + arc) * 1.4;
                    float rad = 0.85f + jitter * (float)Math.cos(stepTick * 2.3 + s * 3.1);
                    float nx = (float)Math.cos(jAng) * rad;
                    float nz = (float)Math.sin(jAng) * rad;
                    float ox = -(float)Math.sin(jAng) * 0.055f;
                    float oz =  (float)Math.cos(jAng) * 0.055f;
                    vcGlow.addVertex(mat, prevX - ox, prevY, prevZ - oz).setColor(70,185,255,235).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(mat, nx - ox, ny, nz - oz).setColor(235,250,255,255).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(mat, nx + ox, ny, nz + oz).setColor(235,250,255,255).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(mat, prevX + ox, prevY, prevZ + oz).setColor(70,185,255,235).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    prevX = nx; prevY = ny; prevZ = nz;
                }
            }
            ps.popPose();
        }

        for (EnergyDiffuserMachine d : EnergyDiffuserMachine.INSTANCES) {
if (d.getLevel() != mc.level || !d.isFormed()) continue;
Direction back = d.getFrontFacing().getOpposite();
var pos = d.getPos();
ps.pushPose();
ps.translate(pos.getX() + 0.5 + back.getStepX() * 1.0 - cam.x, pos.getY() + 1.5 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 1.0 - cam.z);
ps.mulPose(Axis.YP.rotationDegrees(time * 3.0f));
ps.mulPose(Axis.XP.rotationDegrees(35.0f));
var mat = ps.last().pose();
float r = 0.42f;
float[][] pts = {{0,r,0},{r,0,0},{0,0,r},{-r,0,0},{0,0,-r},{0,-r,0}};
int[][] tris = {{0,1,2},{0,2,3},{0,3,4},{0,4,1},{5,2,1},{5,3,2},{5,4,3},{5,1,4}};
for (int[] t : tris) {
vcGlow.addVertex(mat, pts[t[0]][0], pts[t[0]][1], pts[t[0]][2]).setColor(110,220,255,215).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, pts[t[1]][0], pts[t[1]][1], pts[t[1]][2]).setColor(145,100,255,180).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, pts[t[2]][0], pts[t[2]][1], pts[t[2]][2]).setColor(145,100,255,180).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(mat, pts[t[0]][0], pts[t[0]][1], pts[t[0]][2]).setColor(110,220,255,215).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
}
ps.popPose();
}
buf.endBatch();
}
}
