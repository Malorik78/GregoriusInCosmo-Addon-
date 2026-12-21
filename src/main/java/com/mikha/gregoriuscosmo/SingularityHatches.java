package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.PhantomFluidWidget;
import com.gregtechceu.gtceu.api.gui.widget.PhantomSlotWidget;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.api.gui.widget.TankWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.UUID;

public class SingularityHatches {
    private static final UUID DEFAULT_OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public static MachineDefinition UPLINK_ITEM_BUS;
    public static MachineDefinition UPLINK_FLUID_HATCH;
    public static MachineDefinition DOWNLINK_ITEM_BUS;
    public static MachineDefinition DOWNLINK_FLUID_HATCH;

    public static void registerAll(GTRegistrate reg) {
        UPLINK_ITEM_BUS = reg.machine("quantum_uplink_item_bus", QuantumUplinkItemBus::new)
                .langValue("Quantum Uplink Output Bus (32-Slot)")
                .tier(GTValues.UHV)
                .abilities(PartAbility.EXPORT_ITEMS)
                .overlayTieredHullModel("item_export_hatch")
                .register();

        UPLINK_FLUID_HATCH = reg.machine("quantum_uplink_fluid_hatch", QuantumUplinkFluidHatch::new)
                .langValue("Quantum Uplink Output Hatch (32-Tank)")
                .tier(GTValues.UHV)
                .abilities(PartAbility.EXPORT_FLUIDS)
                .overlayTieredHullModel("fluid_export_hatch")
                .register();

        DOWNLINK_ITEM_BUS = reg.machine("quantum_downlink_item_bus", QuantumDownlinkItemBus::new)
                .langValue("Quantum Downlink Input Bus (32-Slot)")
                .tier(GTValues.UHV)
                .abilities(PartAbility.IMPORT_ITEMS)
                .overlayTieredHullModel("item_import_hatch")
                .register();

        DOWNLINK_FLUID_HATCH = reg.machine("quantum_downlink_fluid_hatch", QuantumDownlinkFluidHatch::new)
                .langValue("Quantum Downlink Input Hatch (32-Tank)")
                .tier(GTValues.UHV)
                .abilities(PartAbility.IMPORT_FLUIDS)
                .overlayTieredHullModel("fluid_import_hatch")
                .register();
    }

    private static UUID resolveOwner(IMachineBlockEntity holder) {
        var meta = holder.getMetaMachine();
        if (meta != null && meta.getOwnerUUID() != null) return meta.getOwnerUUID();
        return DEFAULT_OWNER;
    }

    public static class QuantumUplinkItemBus extends ItemBusPartMachine {
        private TickableSubscription sub;
        public QuantumUplinkItemBus(IMachineBlockEntity holder) { super(holder, GTValues.UHV, IO.OUT); this.getInventory().addChangedListener(() -> { if (!isRemote()) flushToStorage(); }); }
        @Override protected int getInventorySize() { return 32; }
        @Override public void onLoad() {
            super.onLoad();
            if (!isRemote()) sub = subscribeServerTick(sub, this::syncToVault);
        }
        @Override public void onUnload() {
            super.onUnload();
            if (sub != null) { sub.unsubscribe(); sub = null; }
        }
        private void syncToVault() {
            if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
            var data = SingularityStorageData.get(sl);
            UUID owner = resolveOwner(holder);
            var inv = getInventory().storage;
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack st = inv.getStackInSlot(i);
                if (!st.isEmpty() && SingularityStorageData.isItemAllowed(st)) {
                    int moved = data.insertItem(owner, st, false);
                    if (moved > 0) inv.extractItem(i, moved, false);
                }
            }
        }
    }

    public static class QuantumUplinkFluidHatch extends FluidHatchPartMachine {
        private TickableSubscription sub;
        public QuantumUplinkFluidHatch(IMachineBlockEntity holder) { super(holder, GTValues.UHV, IO.OUT, 256000, 32); }
        @Override public void onLoad() {
            super.onLoad();
            if (!isRemote()) sub = subscribeServerTick(sub, this::syncToVault);
        }
        @Override public void onUnload() {
            super.onUnload();
            if (sub != null) { sub.unsubscribe(); sub = null; }
        }
        private void syncToVault() {
            if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
            var data = SingularityStorageData.get(sl);
            UUID owner = resolveOwner(holder);
            for (int i = 0; i < tank.getTanks(); i++) {
                FluidStack fs = tank.getFluidInTank(i);
                if (!fs.isEmpty()) {
                    int moved = data.insertFluid(owner, fs, false);
                    if (moved > 0) tank.drainInternal(new FluidStack(fs.getFluid(), moved), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
    }

    public static class QuantumDownlinkItemBus extends ItemBusPartMachine {
        protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(QuantumDownlinkItemBus.class, ItemBusPartMachine.MANAGED_FIELD_HOLDER);
        @Persisted public final CustomItemStackHandler ghostFilters = new CustomItemStackHandler(32);
        private TickableSubscription sub;

        public QuantumDownlinkItemBus(IMachineBlockEntity holder) { super(holder, GTValues.UHV, IO.IN); }
        @Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }
        @Override protected int getInventorySize() { return 32; }

        @Override public void onLoad() {
            super.onLoad();
            if (!isRemote()) sub = subscribeServerTick(sub, this::pullFromVault);
        }
        @Override public void onUnload() {
            super.onUnload();
            if (sub != null) { sub.unsubscribe(); sub = null; }
        }

        private void pullFromVault() {
            if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
            var data = SingularityStorageData.get(sl);
            UUID owner = resolveOwner(holder);
            var inv = getInventory().storage;
            for (int i = 0; i < 32; i++) {
                ItemStack filter = ghostFilters.getStackInSlot(i);
                if (filter.isEmpty()) continue;
                ItemStack cur = inv.getStackInSlot(i);
                if (!cur.isEmpty() && !ItemStack.isSameItemSameComponents(cur, filter)) continue;
                int space = filter.getMaxStackSize() - cur.getCount();
                if (space <= 0) continue;
                ItemStack pulled = data.extractItem(owner, filter.getItem(), space, false);
                if (!pulled.isEmpty()) inv.insertItem(i, pulled, false);
            }
        }

        @Override
        public Widget createUIWidget() {
            var group = new WidgetGroup(0, 0, 176, 166);
            group.addWidget(new LabelWidget(6, 4, "Filter (Top) -> Buffer (Bottom)"));
            for (int i = 0; i < 32; i++) {
                int col = i % 8, row = i / 8;
                group.addWidget(new PhantomSlotWidget(ghostFilters, i, 16 + col * 18, 16 + row * 18).setBackgroundTexture(GuiTextures.SLOT));
                group.addWidget(new SlotWidget(getInventory().storage, i, 16 + col * 18, 92 + row * 18, true, true).setBackgroundTexture(GuiTextures.SLOT));
            }
            return group;
        }
    }

    public static class QuantumDownlinkFluidHatch extends FluidHatchPartMachine {
        protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(QuantumDownlinkFluidHatch.class, FluidHatchPartMachine.MANAGED_FIELD_HOLDER);
        @Persisted public final CustomFluidTank[] ghostTanks = new CustomFluidTank[32];
        private TickableSubscription sub;

        public QuantumDownlinkFluidHatch(IMachineBlockEntity holder) {
            super(holder, GTValues.UHV, IO.IN, 256000, 32);
            for (int i = 0; i < 32; i++) ghostTanks[i] = new CustomFluidTank(1000);
        }
        @Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }

        @Override public void onLoad() {
            super.onLoad();
            if (!isRemote()) sub = subscribeServerTick(sub, this::pullFromVault);
        }
        @Override public void onUnload() {
            super.onUnload();
            if (sub != null) { sub.unsubscribe(); sub = null; }
        }

        private void pullFromVault() {
if (getOffsetTimer() % 10 != 0 || !(getLevel() instanceof ServerLevel sl)) return;
var data = SingularityStorageData.get(sl);
UUID owner = resolveOwner(holder);
for (int i = 0; i < 32; i++) {
FluidStack filter = ghostTanks[i].getFluid();
if (filter.isEmpty()) continue;
FluidStack cur = tank.getFluidInTank(i);
if (!cur.isEmpty() && !cur.is(filter.getFluid())) continue;
int space = 256000 - cur.getAmount();
if (space <= 0) continue;
FluidStack pulled = data.extractFluid(owner, filter.getFluid(), space, false);
if (!pulled.isEmpty()) tank.fillInternal(pulled, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
}
}
@Override
public Widget createUIWidget() {
var group = new WidgetGroup(0, 0, 176, 166);
group.addWidget(new LabelWidget(6, 4, "Fluid Filter (Top) -> Tanks (Bottom)"));
for (int i = 0; i < 32; i++) {
final int idx = i; int col = idx % 8, row = idx / 8; group.addWidget(new PhantomFluidWidget(ghostTanks[idx], 0, 16 + col * 18, 16 + row * 18, 18, 18, () -> ghostTanks[idx].getFluid(), fs -> ghostTanks[idx].setFluid(fs)).setBackground(GuiTextures.FLUID_SLOT));
group.addWidget(new TankWidget(tank.getStorages()[i], 16 + col * 18, 92 + row * 18, true, true).setBackground(GuiTextures.FLUID_SLOT));
}
return group;
}
}
}