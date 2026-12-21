package com.mikha.gregoriuscosmo;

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
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class WirelessGridParts {
    private static final UUID DEFAULT_OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final int[] AMP_STEPS = {1, 2, 4, 16, 64};
    private static final String[] SUFFIXES = {"", "K", "M", "G", "T", "P", "E", "Z", "Y"};

    public static MachineDefinition WIRELESS_DYNAMO_HATCH;
    public static MachineDefinition WIRELESS_ENERGY_HATCH;
    public static MachineDefinition WIRELESS_CABLE_TAP;
    public static MachineDefinition GRID_CONTROL_TERMINAL;

    public static String formatUnits(BigInteger val) {
        if (val == null || val.signum() == 0) return "0";
        BigDecimal d = new BigDecimal(val);
        int idx = 0;
        BigDecimal thousand = BigDecimal.valueOf(1000);
        while (d.abs().compareTo(thousand) >= 0 && idx < SUFFIXES.length - 1) {
            d = d.divide(thousand, 2, RoundingMode.HALF_UP);
            idx++;
        }
        if (idx == 0) return val.toString();
        return String.format(Locale.US, "%.2f %s", d.doubleValue(), SUFFIXES[idx]);
    }

    public static String formatUnits(long val) {
        return formatUnits(BigInteger.valueOf(val));
    }

    public static void registerAll(GTRegistrate reg) {
        WIRELESS_DYNAMO_HATCH = reg.machine("wireless_dynamo_hatch", WirelessDynamoHatch::new)
                .langValue("Wireless Dynamo Hatch (Unlimited In)")
                .tier(GTValues.OpV)
                .abilities(PartAbility.OUTPUT_ENERGY)
                .overlayTieredHullModel("energy_output_hatch_64a")
                .register();

        WIRELESS_ENERGY_HATCH = reg.machine("wireless_energy_hatch", WirelessEnergyHatch::new)
                .langValue("Universal Wireless Energy Hatch (Configurable)")
                .tier(GTValues.OpV)
                .abilities(PartAbility.INPUT_ENERGY)
                .overlayTieredHullModel("energy_input_hatch_64a")
                .register();

        WIRELESS_CABLE_TAP = reg.machine("wireless_cable_tap", WirelessCableTapMachine::new)
                .langValue("Wireless Cable Transformer Tap (Configurable)")
                .tier(GTValues.OpV)
                .overlayTieredHullModel("energy_output_hatch_16a")
                .register();

        GRID_CONTROL_TERMINAL = reg.machine("grid_control_terminal", GridControlTerminalMachine::new)
                .langValue("Wireless Energy Grid Terminal")
                .tier(GTValues.UHV)
                .overlayTieredHullModel("computer_monitor_cover")
                .register();
    }

    private static UUID ownerOf(IMachineBlockEntity holder) {
        var m = holder.getMetaMachine();
        return (m != null && m.getOwnerUUID() != null) ? m.getOwnerUUID() : DEFAULT_OWNER;
    }

    public static class WirelessDynamoHatch extends TieredIOPartMachine {
        public final NotifiableEnergyContainer energyContainer;
        private TickableSubscription sub;

        public WirelessDynamoHatch(IMachineBlockEntity holder) {
            super(holder, GTValues.OpV, IO.OUT);
            long cap = GTValues.V[GTValues.OpV] * 64L;
            this.energyContainer = NotifiableEnergyContainer.emitterContainer(this, cap * 16L, GTValues.V[GTValues.OpV], 64L);
            this.energyContainer.setSideOutputCondition(s -> false);
        }

        @Override public void onLoad() { super.onLoad(); if (!isRemote()) sub = subscribeServerTick(sub, this::pushToCloud); }
        @Override public void onUnload() { super.onUnload(); if (sub != null) { sub.unsubscribe(); sub = null; } if (!isRemote() && forcedChunk != null && getLevel() instanceof ServerLevel sl) { sl.setChunkForced(forcedChunk.x, forcedChunk.z, false); forcedChunk = null; } }

        private void pushToCloud() {
            if (!(getLevel() instanceof ServerLevel sl)) return;
            long stored = energyContainer.getEnergyStored();
            if (stored > 0) {
                long drained = energyContainer.removeEnergy(stored);
                if (drained > 0) {
                    WirelessGridData.get(sl).addEnergy(ownerOf(holder), sl.dimension().location(), sl.getGameTime(), drained);
                }
            }
        }
    }

    public static class WirelessEnergyHatch extends TieredIOPartMachine implements IUIMachine {
        private net.minecraft.world.level.ChunkPos forcedChunk = null;
        protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(WirelessEnergyHatch.class, TieredIOPartMachine.MANAGED_FIELD_HOLDER);
        public final NotifiableEnergyContainer energyContainer;
        @Persisted public int selectedTier = GTValues.UHV;
        @Persisted public int selectedAmps = 16;
        @Persisted public String sourceNodeId = "";
        private TickableSubscription sub;

        public WirelessEnergyHatch(IMachineBlockEntity holder) {
            super(holder, GTValues.OpV, IO.IN);
            long v = GTValues.V[selectedTier];
            this.energyContainer = NotifiableEnergyContainer.receiverContainer(this, v * selectedAmps * 16L, v, selectedAmps);
            this.energyContainer.setSideInputCondition(s -> false);
        }

        public void applyConfigToContainer() {
            long v = GTValues.V[selectedTier];
            long newCap = v * (long) selectedAmps * 16L;
            energyContainer.resetBasicInfo(newCap, v, selectedAmps, 0L, 0L);
            if (energyContainer.getEnergyStored() > newCap) {
                energyContainer.setEnergyStored(newCap);
            }
            for (var ctrl : getControllers()) {
                ctrl.onStructureFormed();
            }
        }

        @Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }
        @Override public void onLoad() {
            super.onLoad();
            applyConfigToContainer();
            if (!isRemote() && getLevel() instanceof ServerLevel sl) {
                forcedChunk = new net.minecraft.world.level.ChunkPos(getPos());
                sl.setChunkForced(forcedChunk.x, forcedChunk.z, true);
                sub = subscribeServerTick(sub, this::pullFromCloud);
            }
        }
        @Override public void onUnload() { super.onUnload(); if (sub != null) { sub.unsubscribe(); sub = null; } if (!isRemote() && forcedChunk != null && getLevel() instanceof ServerLevel sl) { sl.setChunkForced(forcedChunk.x, forcedChunk.z, false); forcedChunk = null; } }

        private void pullFromCloud() {
            if (!(getLevel() instanceof ServerLevel sl)) return;
            long v = GTValues.V[selectedTier];
            long targetCap = v * (long) selectedAmps * 16L;
            if (energyContainer.getEnergyCapacity() != targetCap || energyContainer.getInputVoltage() != v || energyContainer.getInputAmperage() != selectedAmps) {
                applyConfigToContainer();
            }
            long need = Math.max(0, targetCap - energyContainer.getEnergyStored());
            if (need <= 0) return;
            long ampsToDraw = Math.min(selectedAmps, (need + v - 1) / v);
            if (ampsToDraw <= 0) return;
            long pulled = WirelessGridData.get(sl).drawEnergy(ownerOf(holder), sl.dimension().location(), sl.getGameTime(), sourceNodeId, selectedTier, ampsToDraw);
            if (pulled > 0) energyContainer.addEnergy(pulled);
        }

        @Override
        public ModularUI createUI(Player player) {
            var root = new WidgetGroup(0, 0, 220, 155);
            root.setBackground(GuiTextures.BACKGROUND);
            root.addWidget(new LabelWidget(10, 8, "Wireless Energy Hatch Config"));
            var panel = new WidgetGroup(8, 24, 204, 66);
            panel.setBackground(GuiTextures.DISPLAY);
panel.addWidget(new ComponentPanelWidget(6, 6, list -> {
list.add(Component.literal("Voltage: " + GTValues.VN[selectedTier] + " (" + formatUnits(GTValues.V[selectedTier]) + "EU/t)").withStyle(ChatFormatting.AQUA));
list.add(Component.literal("Amperage: " + selectedAmps + " A (" + formatUnits(GTValues.V[selectedTier] * selectedAmps) + "EU/t)").withStyle(ChatFormatting.GREEN));
list.add(Component.literal("Source: " + (sourceNodeId.isEmpty() ? "Direct Monument (64A)" : sourceNodeId)).withStyle(ChatFormatting.YELLOW));
}));
root.addWidget(panel);
root.addWidget(new ButtonWidget(10, 96, 96, 18, GuiTextures.BUTTON, cd -> {
selectedTier = (selectedTier + 1) > GTValues.OpV ? GTValues.LV : selectedTier + 1;
applyConfigToContainer();
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Tier +")));
root.addWidget(new ButtonWidget(114, 96, 96, 18, GuiTextures.BUTTON, cd -> {
int idx = 0;
for (int i = 0; i < AMP_STEPS.length; i++) if (AMP_STEPS[i] == selectedAmps) idx = i;
selectedAmps = AMP_STEPS[(idx + 1) % AMP_STEPS.length];
applyConfigToContainer();
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Amps +")));
root.addWidget(new ButtonWidget(10, 120, 200, 18, GuiTextures.BUTTON, cd -> {
if (getLevel() instanceof ServerLevel sl) {
var keys = new ArrayList<>(WirelessGridData.get(sl).getGrid(ownerOf(holder)).nodes.keySet());
if (keys.isEmpty()) sourceNodeId = "";
else {
int idx = keys.indexOf(sourceNodeId);
sourceNodeId = (idx + 1 >= keys.size()) ? "" : keys.get(idx + 1);
}
}
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Select Cube / Monument")));
return new ModularUI(220, 155, this, player).widget(root);
}
}
public static class WirelessCableTapMachine extends TieredEnergyMachine implements IUIMachine {
protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(WirelessCableTapMachine.class, TieredEnergyMachine.MANAGED_FIELD_HOLDER);
@Persisted public int selectedTier = GTValues.IV;
@Persisted public int selectedAmps = 4;
@Persisted public boolean inputMode = false;
@Persisted public String sourceNodeId = "";
private TickableSubscription sub;
public WirelessCableTapMachine(IMachineBlockEntity holder) {
super(holder, GTValues.OpV);
}
@Override protected NotifiableEnergyContainer createEnergyContainer(Object... args) {
long maxV = GTValues.V[GTValues.OpV];
var c = new NotifiableEnergyContainer(this, maxV * 64L * 16L, maxV, 64L, maxV, 64L);
c.setSideOutputCondition(s -> !inputMode);
c.setSideInputCondition(s -> inputMode);
return c;
}
@Override public boolean isEnergyEmitter() { return !inputMode; }
@Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }
@Override public void onLoad() { super.onLoad(); if (!isRemote()) sub = subscribeServerTick(sub, this::syncCables); }
@Override public void onUnload() { super.onUnload(); if (sub != null) { sub.unsubscribe(); sub = null; } if (!isRemote() && forcedChunk != null && getLevel() instanceof ServerLevel sl) { sl.setChunkForced(forcedChunk.x, forcedChunk.z, false); forcedChunk = null; } }
private void syncCables() {
if (!(getLevel() instanceof ServerLevel sl)) return;
long vTier = GTValues.V[selectedTier];
energyContainer.resetBasicInfo(vTier * selectedAmps * 16L, inputMode ? vTier : 0L, inputMode ? selectedAmps : 0L, inputMode ? 0L : vTier, inputMode ? 0L : selectedAmps);
if (inputMode) {
long stored = energyContainer.getEnergyStored();
if (stored > 0) {
long drained = energyContainer.removeEnergy(stored);
if (drained > 0) WirelessGridData.get(sl).addEnergy(ownerOf(holder), sl.dimension().location(), sl.getGameTime(), drained);
}
} else {
long targetCap = vTier * (long) selectedAmps * 16L;
long need = Math.max(0, targetCap - energyContainer.getEnergyStored());
if (need > 0) {
long ampsToDraw = Math.min(selectedAmps, (need + vTier - 1) / vTier);
long pulled = WirelessGridData.get(sl).drawEnergy(ownerOf(holder), sl.dimension().location(), sl.getGameTime(), sourceNodeId, selectedTier, ampsToDraw);
if (pulled > 0) energyContainer.addEnergy(pulled);
}
}
}
@Override
public ModularUI createUI(Player player) {
var root = new WidgetGroup(0, 0, 220, 175);
root.setBackground(GuiTextures.BACKGROUND);
root.addWidget(new LabelWidget(10, 8, "Wireless Cable Transformer Tap"));
var panel = new WidgetGroup(8, 24, 204, 66);
panel.setBackground(GuiTextures.DISPLAY);
panel.addWidget(new ComponentPanelWidget(6, 6, list -> {
list.add(Component.literal("Mode: " + (inputMode ? "INPUT (Cable -> Cloud)" : "OUTPUT (Cloud -> Cable)")).withStyle(inputMode ? ChatFormatting.GOLD : ChatFormatting.GREEN));
list.add(Component.literal("Voltage: " + GTValues.VN[selectedTier] + " | Amps: " + selectedAmps + "A (" + formatUnits(GTValues.V[selectedTier] * selectedAmps) + "EU/t)").withStyle(ChatFormatting.AQUA));
list.add(Component.literal("Source: " + (sourceNodeId.isEmpty() ? "Direct Monument" : sourceNodeId)).withStyle(ChatFormatting.YELLOW));
}));
root.addWidget(panel);
root.addWidget(new ButtonWidget(10, 96, 96, 18, GuiTextures.BUTTON, cd -> {
selectedTier = (selectedTier + 1) > GTValues.OpV ? GTValues.LV : selectedTier + 1;
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Tier +")));
root.addWidget(new ButtonWidget(114, 96, 96, 18, GuiTextures.BUTTON, cd -> {
int idx = 0;
for (int i = 0; i < AMP_STEPS.length; i++) if (AMP_STEPS[i] == selectedAmps) idx = i;
selectedAmps = AMP_STEPS[(idx + 1) % AMP_STEPS.length];
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Amps +")));
root.addWidget(new ButtonWidget(10, 118, 200, 18, GuiTextures.BUTTON, cd -> {
inputMode = !inputMode;
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Toggle Mode (Output / Input)")));
root.addWidget(new ButtonWidget(10, 140, 200, 18, GuiTextures.BUTTON, cd -> {
if (getLevel() instanceof ServerLevel sl) {
var keys = new ArrayList<>(WirelessGridData.get(sl).getGrid(ownerOf(holder)).nodes.keySet());
if (keys.isEmpty()) sourceNodeId = "";
else {
int idx = keys.indexOf(sourceNodeId);
sourceNodeId = (idx + 1 >= keys.size()) ? "" : keys.get(idx + 1);
}
}
}).setButtonTexture(GuiTextures.BUTTON, new TextTexture("Select Cube / Monument")));
return new ModularUI(220, 175, this, player).widget(root);
}
}
public static class GridControlTerminalMachine extends com.gregtechceu.gtceu.api.machine.MetaMachine implements IUIMachine {
public GridControlTerminalMachine(IMachineBlockEntity holder) { super(holder); }
@Override
public ModularUI createUI(Player player) {
var root = new WidgetGroup(0, 0, 240, 175);
root.setBackground(GuiTextures.BACKGROUND);
root.addWidget(new LabelWidget(10, 8, "Wireless Energy Grid Dispatcher"));
var scroll = new DraggableScrollableWidgetGroup(8, 24, 224, 142);
scroll.setBackground(GuiTextures.DISPLAY);
scroll.addWidget(new ComponentPanelWidget(6, 6, list -> {
if (getLevel() instanceof ServerLevel sl) {
var grid = WirelessGridData.get(sl).getGrid(ownerOf(holder));
list.add(Component.literal("Stored: " + formatUnits(grid.storedEU) + "EU").withStyle(ChatFormatting.GOLD));
list.add(Component.literal("In: +" + formatUnits(grid.lastTickIn) + " | Out: -" + formatUnits(grid.lastTickOut) + "EU/t").withStyle(ChatFormatting.GREEN));
list.add(Component.literal("Monuments: " + grid.activeMonuments.size() + " | Dim TX/RX: " + grid.activeTransmitters.size() + "/" + grid.activeReceivers.size()).withStyle(ChatFormatting.AQUA));
list.add(Component.literal("--- Active Grid Nodes ---").withStyle(ChatFormatting.GRAY));
for (var n : grid.nodes.values()) {
long cap = n.getEffectiveMaxAmps(grid.nodes);
list.add(Component.literal("• " + n.id + " [" + GTValues.VN[n.outputTier] + "] " + n.usedAmpsThisTick + "/" + cap + "A").withStyle(ChatFormatting.WHITE));
}
}
}));
root.addWidget(scroll);
return new ModularUI(240, 175, this, player).widget(root);
}
}
}