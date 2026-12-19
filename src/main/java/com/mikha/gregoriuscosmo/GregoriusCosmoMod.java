package com.mikha.gregoriuscosmo;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;
@Mod("gic")
public class GregoriusCosmoMod {
    public GregoriusCosmoMod(IEventBus bus) {
GregoriusCosmoAddon.REGISTRATE.registerEventListeners(bus);
        bus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent ev) -> {
            if (ev.getTabKey().equals(GregoriusCosmoAddon.GIC_TAB.getKey())) {
                for (var entry : net.minecraft.core.registries.BuiltInRegistries.BLOCK.entrySet()) {
                    if (entry.getKey().location().getNamespace().equals("gic")) {
                        var item = entry.getValue().asItem();
                        if (item != net.minecraft.world.item.Items.AIR && !ev.getParentEntries().contains(new net.minecraft.world.item.ItemStack(item))) {
                            ev.accept(item);
                        }
                    }
                }
            }
        });
        bus.addListener(MESingularityBridge::registerCapabilities);
bus.addListener(EventPriority.HIGHEST, RegisterEvent.class, e -> {
if (e.getRegistryKey().equals(com.gregtechceu.gtceu.api.registry.GTRegistries.MATERIAL_REGISTRY)) AstroMaterials.register();
            if (e.getRegistryKey().equals(Registries.BLOCK)) GregoriusCosmoAddon.initMachines();
});
if (FMLEnvironment.dist == Dist.CLIENT) {
bus.addListener(AstroMultiblocksBuilder::registerRenderers);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(AstroMultiblocksBuilder::onRenderLevelStage);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(WirelessGridMultiblocks::onRenderLevelStage);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(AstroSoundsHandler::onClientTick);
}
}
}