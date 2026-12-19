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
        public static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.item.CreativeModeTab> GIC_CREATIVE_TABS =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, "gic");
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.item.CreativeModeTab, net.minecraft.world.item.CreativeModeTab> GIC_MAIN_TAB =
            GIC_CREATIVE_TABS.register("main", () -> net.minecraft.world.item.CreativeModeTab.builder()
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup.gic.main"))
                    .icon(() -> AstroMultiblocksBuilder.QUASAR_GENERATOR.asStack())
                    .displayItems((params, out) -> {
                        for (var entry : net.minecraft.core.registries.BuiltInRegistries.BLOCK.entrySet()) {
                            if (entry.getKey().location().getNamespace().equals("gic")) {
                                out.accept(entry.getValue().asItem());
                            }
                        }
                    })
                    .build());
    public GregoriusCosmoMod(IEventBus bus) {
        GIC_CREATIVE_TABS.register(bus);
GregoriusCosmoAddon.REGISTRATE.registerEventListeners(bus);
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