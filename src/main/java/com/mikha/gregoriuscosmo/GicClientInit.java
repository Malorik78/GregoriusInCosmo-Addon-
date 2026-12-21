package com.mikha.gregoriuscosmo;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

public class GicClientInit {
    public static void init(IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers ev) -> ev.registerBlockEntityRenderer(AstroMultiblocksBuilder.STELLAR_SPLITTER.getBlockEntityType(), StellarSplitterRenderer::new));
        NeoForge.EVENT_BUS.addListener(AstroMultiblocksBuilder::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(WirelessGridMultiblocks::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(PlanetaryCoreDrill::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(AstroSoundsHandler::onClientTick);
    }
}