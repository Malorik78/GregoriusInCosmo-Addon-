package com.mikha.gregoriuscosmo;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod("gic")
public class GregoriusCosmoMod {
    public GregoriusCosmoMod(IEventBus bus) {
        GregoriusCosmoAddon.initMachines();
        GregoriusCosmoAddon.REGISTRATE.registerEventListeners(bus);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent ev) -> PlanetaryCoreDrill.registerEmiRecipes(ev.getServer().getRecipeManager()));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForge.EVENT_BUS.addListener(AstroMultiblocksBuilder::onRenderLevelStage);
            NeoForge.EVENT_BUS.addListener(WirelessGridMultiblocks::onRenderLevelStage);
            NeoForge.EVENT_BUS.addListener(PlanetaryCoreDrill::onRenderLevelStage);
            NeoForge.EVENT_BUS.addListener(AstroSoundsHandler::onClientTick);
        }
    }
}