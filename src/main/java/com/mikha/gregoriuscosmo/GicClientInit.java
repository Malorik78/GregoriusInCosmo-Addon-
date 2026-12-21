package com.mikha.gregoriuscosmo;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

public class GicClientInit {
    public static void init(IEventBus bus) {
        bus.addListener((RegisterMenuScreensEvent ev) -> ev.register(IndustrialInfoPanels.INFO_PANEL_MENU, IndustrialInfoPanels.InfoPanelScreen::new));
        NeoForge.EVENT_BUS.addListener(AstroMultiblocksBuilder::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(WirelessGridMultiblocks::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(PlanetaryCoreDrill::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(AstroSoundsHandler::onClientTick);
    }
}