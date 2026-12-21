package com.mikha.gregoriuscosmo;

import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod("gic")
public class GregoriusCosmoMod {
    public GregoriusCosmoMod(IEventBus bus) {
        GregoriusCosmoAddon.REGISTRATE.registerEventListeners(bus);
        bus.addListener(MESingularityBridge::registerCapabilities);
        bus.addListener(IndustrialInfoPanels::registerMenu);
        bus.addListener((RegisterPayloadHandlersEvent ev) -> {
            ev.registrar("gic").playToServer(IndustrialInfoPanels.PanelConfigPayload.TYPE, IndustrialInfoPanels.PanelConfigPayload.STREAM_CODEC, IndustrialInfoPanels.PanelConfigPayload::handleServer);
        });

        bus.addListener(EventPriority.HIGHEST, RegisterEvent.class, e -> {
            if (e.getRegistryKey().equals(com.gregtechceu.gtceu.api.registry.GTRegistries.MATERIAL_REGISTRY)) AstroMaterials.register();
            if (e.getRegistryKey().equals(Registries.BLOCK)) GregoriusCosmoAddon.initMachines();
        });

        NeoForge.EVENT_BUS.addListener((ServerStartedEvent ev) -> {
            PlanetaryCoreDrill.registerEmiRecipes(ev.getServer().getRecipeManager());
            EndgameAssemblers.registerTestRecipes(ev.getServer().getRecipeManager());
            GicProgressionRecipes.registerAll(ev.getServer().getRecipeManager());
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(AstroMultiblocksBuilder::registerRenderers);
            GicClientInit.init(bus);
        }
    }
}