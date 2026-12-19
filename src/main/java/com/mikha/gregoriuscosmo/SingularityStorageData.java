package com.mikha.gregoriuscosmo;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.fluids.FluidStack;

import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SingularityStorageData extends SavedData {
    private static final String DATA_NAME = "gic_singularity_storage";

    public static class NetworkVault {
        public final Map<Item, BigInteger> items = new ConcurrentHashMap<>();
        public final Map<Fluid, BigInteger> fluids = new ConcurrentHashMap<>();
    }

    private final Map<UUID, NetworkVault> vaults = new ConcurrentHashMap<>();

    public static SingularityStorageData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(SingularityStorageData::new, SingularityStorageData::load),
                DATA_NAME
        );
    }

    public NetworkVault getVault(UUID owner) {
        return vaults.computeIfAbsent(owner, k -> new NetworkVault());
    }

        public static boolean hasActiveStorage(UUID owner) {
        for (var m : AstroMultiblocksBuilder.SingularityStorageMachine.INSTANCES) {
            if (m.isFormed()) {
                UUID mOwner = m.getOwnerUUID() != null ? m.getOwnerUUID() : UUID.fromString("00000000-0000-0000-0000-000000000001");
                if (mOwner.equals(owner)) return true;
            }
        }
        return false;
    }
    public static boolean isItemAllowed(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.getMaxStackSize() <= 1) return false;
        if (stack.isDamageableItem()) return false;
        return stack.getComponentsPatch().isEmpty();
    }

    public int insertItem(UUID owner, ItemStack stack, boolean simulate) {
        if (!isItemAllowed(stack) || !hasActiveStorage(owner)) return 0;
        if (!simulate) {
            NetworkVault v = getVault(owner);
            v.items.merge(stack.getItem(), BigInteger.valueOf(stack.getCount()), BigInteger::add);
            setDirty();
        }
        return stack.getCount();
    }

    public ItemStack extractItem(UUID owner, Item item, int maxAmount, boolean simulate) {
        if (maxAmount <= 0 || !hasActiveStorage(owner)) return ItemStack.EMPTY;
        NetworkVault v = getVault(owner);
        BigInteger stored = v.items.getOrDefault(item, BigInteger.ZERO);
        if (stored.signum() <= 0) return ItemStack.EMPTY;
        int toExtract = stored.min(BigInteger.valueOf(maxAmount)).intValue();
        if (!simulate) {
            BigInteger left = stored.subtract(BigInteger.valueOf(toExtract));
            if (left.signum() <= 0) v.items.remove(item);
            else v.items.put(item, left);
            setDirty();
        }
        return new ItemStack(item, toExtract);
    }

    public int insertFluid(UUID owner, FluidStack stack, boolean simulate) {
        if (stack.isEmpty() || !stack.getComponentsPatch().isEmpty() || !hasActiveStorage(owner)) return 0;
        if (!simulate) {
            NetworkVault v = getVault(owner);
            v.fluids.merge(stack.getFluid(), BigInteger.valueOf(stack.getAmount()), BigInteger::add);
            setDirty();
        }
        return stack.getAmount();
    }

    public FluidStack extractFluid(UUID owner, Fluid fluid, int maxAmount, boolean simulate) {
        if (maxAmount <= 0 || !hasActiveStorage(owner)) return FluidStack.EMPTY;
        NetworkVault v = getVault(owner);
        BigInteger stored = v.fluids.getOrDefault(fluid, BigInteger.ZERO);
        if (stored.signum() <= 0) return FluidStack.EMPTY;
        int toExtract = stored.min(BigInteger.valueOf(maxAmount)).intValue();
        if (!simulate) {
            BigInteger left = stored.subtract(BigInteger.valueOf(toExtract));
            if (left.signum() <= 0) v.fluids.remove(fluid);
            else v.fluids.put(fluid, left);
            setDirty();
        }
        return new FluidStack(fluid, toExtract);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (var entry : vaults.entrySet()) {
            CompoundTag vTag = new CompoundTag();
            vTag.putUUID("Owner", entry.getKey());
            CompoundTag iTag = new CompoundTag();
            for (var ie : entry.getValue().items.entrySet()) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(ie.getKey());
                iTag.putString(id.toString(), ie.getValue().toString());
            }
            vTag.put("Items", iTag);
            CompoundTag fTag = new CompoundTag();
            for (var fe : entry.getValue().fluids.entrySet()) {
                ResourceLocation id = BuiltInRegistries.FLUID.getKey(fe.getKey());
                fTag.putString(id.toString(), fe.getValue().toString());
            }
            vTag.put("Fluids", fTag);
            list.add(vTag);
        }
        tag.put("Vaults", list);
        return tag;
    }

    public static SingularityStorageData load(CompoundTag tag, HolderLookup.Provider registries) {
        SingularityStorageData data = new SingularityStorageData();
        ListTag list = tag.getList("Vaults", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag vTag = list.getCompound(i);
            UUID owner = vTag.getUUID("Owner");
            NetworkVault vault = data.getVault(owner);
            CompoundTag iTag = vTag.getCompound("Items");
            for (String key : iTag.getAllKeys()) {
                BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(key))
                        .ifPresent(item -> vault.items.put(item, new BigInteger(iTag.getString(key))));
            }
            CompoundTag fTag = vTag.getCompound("Fluids");
            for (String key : fTag.getAllKeys()) {
                BuiltInRegistries.FLUID.getOptional(ResourceLocation.parse(key))
                        .ifPresent(fluid -> vault.fluids.put(fluid, new BigInteger(fTag.getString(key))));
            }
        }
        return data;
    }
}