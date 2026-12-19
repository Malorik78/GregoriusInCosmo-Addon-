package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WirelessGridData extends SavedData {
    private static final String DATA_NAME = "gic_wireless_grid";

    public enum NodeType { MONUMENT, DIFFUSER, HATCH_CONSUMER, CABLE_TAP }

    public static class GridNodeInfo {
        public final String id;
        public final NodeType type;
        public final ResourceLocation dim;
        public final BlockPos pos;
        public int inputTier = GTValues.OpV;
        public int outputTier = GTValues.OpV;
        public int maxAmps = 64;
        public boolean enabled = true;
        public String parentId = "";
        public transient long usedAmpsThisTick = 0;

        public GridNodeInfo(String id, NodeType type, ResourceLocation dim, BlockPos pos) {
            this.id = id;
            this.type = type;
            this.dim = dim;
            this.pos = pos;
        }

        public long getEffectiveMaxAmps(Map<String, GridNodeInfo> allNodes) {
            if (!enabled) return 0;
            if (type == NodeType.MONUMENT) return 64;
            if (type == NodeType.DIFFUSER) {
                int stepDown = Math.max(0, inputTier - outputTier);
                long mult = 1L << Math.min(20, stepDown * 2);
                long baseIn = 64L;
                if (!parentId.isEmpty() && allNodes.containsKey(parentId)) {
                    GridNodeInfo p = allNodes.get(parentId);
                    baseIn = Math.min(64L, p.getEffectiveMaxAmps(allNodes));
                }
                return baseIn * mult;
            }
            return maxAmps;
        }
    }

    public static class PlayerGrid {
        public BigInteger storedEU = BigInteger.ZERO;
        public final Map<String, GridNodeInfo> nodes = new ConcurrentHashMap<>();
        public final Set<ResourceLocation> activeMonuments = ConcurrentHashMap.newKeySet();
        public final Set<ResourceLocation> activeTransmitters = ConcurrentHashMap.newKeySet();
        public final Set<ResourceLocation> activeReceivers = ConcurrentHashMap.newKeySet();
        public transient long lastTickIn = 0;
        public transient long lastTickOut = 0;
        public transient long accumIn = 0;
        public transient long accumOut = 0;
        public transient long lastGameTime = -1;
    }

    private final Map<UUID, PlayerGrid> grids = new ConcurrentHashMap<>();

    public static WirelessGridData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(WirelessGridData::new, WirelessGridData::load),
                DATA_NAME
        );
    }

    public PlayerGrid getGrid(UUID owner) {
        return grids.computeIfAbsent(owner, k -> new PlayerGrid());
    }

    public void tickAccount(UUID owner, long gameTime) {
        PlayerGrid g = getGrid(owner);
        if (g.lastGameTime != gameTime) {
            g.lastTickIn = g.accumIn;
            g.lastTickOut = g.accumOut;
            g.accumIn = 0;
            g.accumOut = 0;
            g.lastGameTime = gameTime;
            for (var n : g.nodes.values()) n.usedAmpsThisTick = 0;
        }
    }

    public boolean canAccessDimension(UUID owner, ResourceLocation dim) {
        PlayerGrid g = getGrid(owner);
        if (g.activeMonuments.contains(dim)) return true;
        return !g.activeMonuments.isEmpty() && !g.activeTransmitters.isEmpty() && g.activeReceivers.contains(dim);
    }

    public void addEnergy(UUID owner, ResourceLocation dim, long gameTime, long eu) {
        if (eu <= 0 || !canAccessDimension(owner, dim)) return;
        tickAccount(owner, gameTime);
        PlayerGrid g = getGrid(owner);
        g.storedEU = g.storedEU.add(BigInteger.valueOf(eu));
        g.accumIn += eu;
        setDirty();
    }

    public long drawEnergy(UUID owner, ResourceLocation dim, long gameTime, String sourceNodeId, int reqTier, long reqAmps) {
        if (reqAmps <= 0 || !canAccessDimension(owner, dim)) return 0;
        tickAccount(owner, gameTime);
        PlayerGrid g = getGrid(owner);
        if (g.storedEU.signum() <= 0) return 0;

        long allowedAmps = reqAmps;
        if (!sourceNodeId.isEmpty() && g.nodes.containsKey(sourceNodeId)) {
            GridNodeInfo src = g.nodes.get(sourceNodeId);
            if (!src.enabled || src.outputTier != reqTier) return 0;
            long cap = src.getEffectiveMaxAmps(g.nodes);
            long free = Math.max(0, cap - src.usedAmpsThisTick);
            allowedAmps = Math.min(allowedAmps, free);
            if (allowedAmps <= 0) return 0;
            src.usedAmpsThisTick += allowedAmps;
        }

        long euPerAmp = GTValues.V[Math.max(0, Math.min(GTValues.OpV, reqTier))];
        BigInteger totalReq = BigInteger.valueOf(euPerAmp).multiply(BigInteger.valueOf(allowedAmps));
        long taken = g.storedEU.min(totalReq).longValue();
        if (taken > 0) {
            g.storedEU = g.storedEU.subtract(BigInteger.valueOf(taken));
            g.accumOut += taken;
            setDirty();
        }
        return taken;
    }

    public GridNodeInfo registerOrUpdateNode(UUID owner, String id, NodeType type, ResourceLocation dim, BlockPos pos) {
        PlayerGrid g = getGrid(owner);
        GridNodeInfo info = g.nodes.computeIfAbsent(id, k -> new GridNodeInfo(id, type, dim, pos));
        setDirty();
        return info;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (var entry : grids.entrySet()) {
            CompoundTag gTag = new CompoundTag();
            gTag.putUUID("Owner", entry.getKey());
            gTag.putString("EU", entry.getValue().storedEU.toString());
            ListTag nList = new ListTag();
            for (var n : entry.getValue().nodes.values()) {
                CompoundTag nt = new CompoundTag();
                nt.putString("Id", n.id);
                nt.putString("Type", n.type.name());
                nt.putString("Dim", n.dim.toString());
                nt.putLong("Pos", n.pos.asLong());
                nt.putInt("InTier", n.inputTier);
                nt.putInt("OutTier", n.outputTier);
                nt.putInt("Amps", n.maxAmps);
                nt.putBoolean("On", n.enabled);
                nt.putString("Parent", n.parentId);
                nList.add(nt);
            }
            gTag.put("Nodes", nList);
            list.add(gTag);
        }
        tag.put("Grids", list);
        return tag;
    }

    public static WirelessGridData load(CompoundTag tag, HolderLookup.Provider registries) {
        WirelessGridData data = new WirelessGridData();
        ListTag list = tag.getList("Grids", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag gTag = list.getCompound(i);
            UUID owner = gTag.getUUID("Owner");
            PlayerGrid g = data.getGrid(owner);
            g.storedEU = new BigInteger(gTag.getString("EU"));
            ListTag nList = gTag.getList("Nodes", Tag.TAG_COMPOUND);
            for (int j = 0; j < nList.size(); j++) {
                CompoundTag nt = nList.getCompound(j);
                GridNodeInfo info = new GridNodeInfo(
                        nt.getString("Id"),
                        NodeType.valueOf(nt.getString("Type")),
                        ResourceLocation.parse(nt.getString("Dim")),
                        BlockPos.of(nt.getLong("Pos"))
                );
                info.inputTier = nt.getInt("InTier");
                info.outputTier = nt.getInt("OutTier");
                info.maxAmps = nt.getInt("Amps");
                info.enabled = nt.getBoolean("On");
                info.parentId = nt.getString("Parent");
                g.nodes.put(info.id, info);
            }
        }
        return data;
    }
}