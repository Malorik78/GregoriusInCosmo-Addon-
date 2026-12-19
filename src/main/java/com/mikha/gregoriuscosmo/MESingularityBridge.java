package com.mikha.gregoriuscosmo;

import appeng.api.config.Actionable;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.minecraft.network.chat.Component;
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

        public static void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        if (ME_SINGULARITY_BRIDGE == null) return;
        event.registerBlockEntity(appeng.api.AECapabilities.IN_WORLD_GRID_NODE_HOST, ME_SINGULARITY_BRIDGE.getBlockEntityType(), (be, side) -> {
            if (be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof MESingularityBridgeMachine bm) return bm;
            return null;
        });
    }

    public static void register(GTRegistrate reg) {
        ME_SINGULARITY_BRIDGE = reg.machine("me_singularity_bridge", MESingularityBridgeMachine::new)
                .langValue("ME Singularity Storage Bridge")
                .tier(GTValues.UHV)
                .abilities(PartAbility.IMPORT_ITEMS, PartAbility.EXPORT_ITEMS)
                .overlayTieredHullModel("me_pattern_buffer")
                .register();
    }

    public static class MESingularityBridgeMachine extends MultiblockPartMachine implements IStorageProvider, MEStorage, appeng.api.networking.IInWorldGridNodeHost {
        private final IManagedGridNode mainNode;
                
        public MESingularityBridgeMachine(IMachineBlockEntity holder) {
            super(holder);
            this.mainNode = GridHelper.createManagedNode(this, new IGridNodeListener<MESingularityBridgeMachine>() {
                        @Override public void onSaveChanges(MESingularityBridgeMachine o, IGridNode n) {}
                    })
                    .setFlags(GridFlags.REQUIRE_CHANNEL)
                    .setExposedOnSides(java.util.EnumSet.allOf(net.minecraft.core.Direction.class))
                    .setIdlePowerUsage(16.0)
                    .addService(IStorageProvider.class, this)
                    .setVisualRepresentation(new ItemStack(holder.self().getBlockState().getBlock()));
        }

        @Override public void onLoad() { super.onLoad(); if (!isRemote()) mainNode.create(getLevel(), getPos()); }
        @Override public void onUnload() { super.onUnload(); mainNode.destroy(); }
        @Override public appeng.api.networking.IGridNode getGridNode(net.minecraft.core.Direction dir) { return mainNode.getNode(); }
        @Override public void mountInventories(IStorageMounts mounts) { mounts.mount(this, 100); }
        @Override public Component getDescription() { return Component.translatable("block.gic.me_singularity_bridge"); }

        private UUID getVaultOwner() { return getOwnerUUID() != null ? getOwnerUUID() : DEFAULT_OWNER; }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (amount <= 0 || !(getLevel() instanceof ServerLevel sl)) return 0;
            var data = SingularityStorageData.get(sl);
            int capped = (int) Math.min(amount, Integer.MAX_VALUE);
            boolean sim = mode == Actionable.SIMULATE;
            if (what instanceof AEItemKey ik) return data.insertItem(getVaultOwner(), ik.toStack(capped), sim);
            if (what instanceof AEFluidKey fk) return data.insertFluid(getVaultOwner(), new FluidStack(fk.getFluid(), capped), sim);
            return 0;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (amount <= 0 || !(getLevel() instanceof ServerLevel sl)) return 0;
            var data = SingularityStorageData.get(sl);
            int capped = (int) Math.min(amount, Integer.MAX_VALUE);
            boolean sim = mode == Actionable.SIMULATE;
            if (what instanceof AEItemKey ik) return data.extractItem(getVaultOwner(), ik.getItem(), capped, sim).getCount();
            if (what instanceof AEFluidKey fk) return data.extractFluid(getVaultOwner(), fk.getFluid(), capped, sim).getAmount();
            return 0;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            if (!(getLevel() instanceof ServerLevel sl) || !SingularityStorageData.hasActiveStorage(getVaultOwner())) return;
            var vault = SingularityStorageData.get(sl).getVault(getVaultOwner());
            var maxLong = BigInteger.valueOf(Long.MAX_VALUE);
            for (var entry : vault.items.entrySet()) {
                long amt = entry.getValue().min(maxLong).longValue();
                if (amt > 0) out.add(AEItemKey.of(entry.getKey()), amt);
            }
            for (var entry : vault.fluids.entrySet()) {
                long amt = entry.getValue().min(maxLong).longValue();
                if (amt > 0) out.add(AEFluidKey.of(entry.getKey()), amt);
            }
        }
    }
}
