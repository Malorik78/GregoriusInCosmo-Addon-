package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MESingularityBridge {
    private static final UUID DEFAULT_OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static MachineDefinition ME_SINGULARITY_BRIDGE;

    public static void register(GTRegistrate reg) {
        ME_SINGULARITY_BRIDGE = reg.machine("me_singularity_bridge", MESingularityBridgeMachine::new)
                .langValue("ME Singularity Storage Bridge")
                .tier(GTValues.UHV)
                .abilities(PartAbility.IMPORT_ITEMS, PartAbility.EXPORT_ITEMS)
                .overlayTieredHullModel("me_pattern_buffer")
                .register();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        if (ME_SINGULARITY_BRIDGE == null) return;
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ME_SINGULARITY_BRIDGE.getBlockEntityType(), (be, side) -> {
            if (be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof MESingularityBridgeMachine bm) return bm.itemView;
            return null;
        });
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ME_SINGULARITY_BRIDGE.getBlockEntityType(), (be, side) -> {
            if (be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof MESingularityBridgeMachine bm) return bm.fluidView;
            return null;
        });
    }

    public static class MESingularityBridgeMachine extends MultiblockPartMachine {
        public final IItemHandler itemView = new VaultItemHandler();
        public final IFluidHandler fluidView = new VaultFluidHandler();

        public MESingularityBridgeMachine(IMachineBlockEntity holder) { super(holder); }

        private UUID getVaultOwner() { return getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER; }

        private class VaultItemHandler implements IItemHandler {
            private List<net.minecraft.world.item.Item> keys() {
                if (!isFormed() || !(getLevel() instanceof ServerLevel sl) || !SingularityStorageData.hasActiveStorage(getVaultOwner())) return List.of();
                return new ArrayList<>(SingularityStorageData.get(sl).getVault(getVaultOwner()).items.keySet());
            }
            @Override public int getSlots() { return keys().size() + 1; }
            @Override public ItemStack getStackInSlot(int slot) {
                if (!(getLevel() instanceof ServerLevel sl)) return ItemStack.EMPTY;
                var list = keys();
                if (slot < 0 || slot >= list.size()) return ItemStack.EMPTY;
                net.minecraft.world.item.Item it = list.get(slot);
                BigInteger cnt = SingularityStorageData.get(sl).getVault(getVaultOwner()).items.getOrDefault(it, BigInteger.ZERO);
                int show = cnt.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
                return show > 0 ? new ItemStack(it, show) : ItemStack.EMPTY;
            }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (!isFormed() || !(getLevel() instanceof ServerLevel sl) || !SingularityStorageData.isItemAllowed(stack)) return stack;
                int accepted = SingularityStorageData.get(sl).insertItem(getVaultOwner(), stack, simulate);
                if (accepted >= stack.getCount()) return ItemStack.EMPTY;
                ItemStack rem = stack.copy(); rem.shrink(accepted); return rem;
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (!(getLevel() instanceof ServerLevel sl)) return ItemStack.EMPTY;
                var list = keys();
                if (slot < 0 || slot >= list.size()) return ItemStack.EMPTY;
                return SingularityStorageData.get(sl).extractItem(getVaultOwner(), list.get(slot), amount, simulate);
            }
            @Override public int getSlotLimit(int slot) { return Integer.MAX_VALUE; }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return SingularityStorageData.isItemAllowed(stack); }
        }

        private class VaultFluidHandler implements IFluidHandler {
            private List<Fluid> keys() {
                if (!isFormed() || !(getLevel() instanceof ServerLevel sl) || !SingularityStorageData.hasActiveStorage(getVaultOwner())) return List.of();
                return new ArrayList<>(SingularityStorageData.get(sl).getVault(getVaultOwner()).fluids.keySet());
            }
            @Override public int getTanks() { return keys().size() + 1; }
            @Override public FluidStack getFluidInTank(int tank) {
                if (!(getLevel() instanceof ServerLevel sl)) return FluidStack.EMPTY;
                var list = keys();
                if (tank < 0 || tank >= list.size()) return FluidStack.EMPTY;
                Fluid fl = list.get(tank);
                BigInteger amt = SingularityStorageData.get(sl).getVault(getVaultOwner()).fluids.getOrDefault(fl, BigInteger.ZERO);
                int show = amt.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
                return show > 0 ? new FluidStack(fl, show) : FluidStack.EMPTY;
            }
            @Override public int getTankCapacity(int tank) { return Integer.MAX_VALUE; }
            @Override public boolean isFluidValid(int tank, FluidStack stack) { return true; }
            @Override public int fill(FluidStack resource, FluidAction action) {
                if (!isFormed() || !(getLevel() instanceof ServerLevel sl) || resource.isEmpty()) return 0;
                return SingularityStorageData.get(sl).insertFluid(getVaultOwner(), resource, action.simulate());
            }
            @Override public FluidStack drain(FluidStack resource, FluidAction action) {
                if (!(getLevel() instanceof ServerLevel sl) || resource.isEmpty()) return FluidStack.EMPTY;
                return SingularityStorageData.get(sl).extractFluid(getVaultOwner(), resource.getFluid(), resource.getAmount(), action.simulate());
            }
            @Override public FluidStack drain(int maxDrain, FluidAction action) {
                if (!(getLevel() instanceof ServerLevel sl) || maxDrain <= 0) return FluidStack.EMPTY;
                var list = keys();
                if (list.isEmpty()) return FluidStack.EMPTY;
                return SingularityStorageData.get(sl).extractFluid(getVaultOwner(), list.get(0), maxDrain, action.simulate());
            }
        }
    }
}