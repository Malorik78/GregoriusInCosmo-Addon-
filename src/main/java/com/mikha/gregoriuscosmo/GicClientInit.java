package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.block.MaterialPipeBlock;
import com.gregtechceu.gtceu.api.item.PipeBlockItem;
import com.gregtechceu.gtceu.client.renderer.block.PipeBlockRenderer;
import com.lowdragmc.lowdraglib.client.renderer.IItemRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

public class GicClientInit {
    private static final String[] KEYS = {"wire_single","wire_double","wire_quadruple","wire_octal","wire_hex","cable_single","cable_double","cable_quadruple","cable_octal","cable_hex","pipe_tiny","pipe_small","pipe_normal","pipe_large","pipe_huge","pipe_quadruple","pipe_nonuple"};
    private static final Map<String, ModelResourceLocation> LOCS = new HashMap<>();
    static { for (String k : KEYS) LOCS.put(k, ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("gic", "block/inv/" + k))); }
    private static String keyOf(String p) {
        if (p.endsWith("_wire")) {
            if (p.endsWith("_double_wire")) return "wire_double";
            if (p.endsWith("_quadruple_wire")) return "wire_quadruple";
            if (p.endsWith("_octal_wire")) return "wire_octal";
            if (p.endsWith("_hex_wire")) return "wire_hex";
            return "wire_single";
        }
        if (p.endsWith("_cable")) {
            if (p.endsWith("_double_cable")) return "cable_double";
            if (p.endsWith("_quadruple_cable")) return "cable_quadruple";
            if (p.endsWith("_octal_cable")) return "cable_octal";
            if (p.endsWith("_hex_cable")) return "cable_hex";
            return "cable_single";
        }
        if (p.contains("_tiny_")) return "pipe_tiny";
        if (p.contains("_small_")) return "pipe_small";
        if (p.contains("_large_")) return "pipe_large";
        if (p.contains("_huge_")) return "pipe_huge";
        if (p.contains("_quadruple_")) return "pipe_quadruple";
        if (p.contains("_nonuple_")) return "pipe_nonuple";
        return "pipe_normal";
    }
    private static class GicItemPipeRenderer extends PipeBlockRenderer {
        private final PipeBlockRenderer del; private final BakedModel model;
        public GicItemPipeRenderer(PipeBlockRenderer del, BakedModel model) { super(del.getPipeModel()); this.del = del; this.model = model; }
        @Override public void renderItem(ItemStack s, ItemDisplayContext c, boolean l, PoseStack ps, MultiBufferSource b, int li, int ov, BakedModel m) {
            IItemRendererProvider.disabled.set(true);
            try { Minecraft.getInstance().getItemRenderer().render(s, c, l, ps, b, li, ov, model); } finally { IItemRendererProvider.disabled.set(false); }
        }
        @Override public List<BakedQuad> renderModel(BlockAndTintGetter l, BlockPos p, BlockState s, Direction d, RandomSource r, ModelData md, RenderType rt) { return del.renderModel(l, p, s, d, r, md, rt); }
        @Override public TextureAtlasSprite getParticleTexture() { return del.getParticleTexture(); }
        @Override public void onPrepareTextureAtlas(ResourceLocation a, Consumer<ResourceLocation> r) { del.onPrepareTextureAtlas(a, r); }
        @Override public TriState useAO() { return del.useAO(); }
    }
    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers ev) -> ev.registerBlockEntityRenderer(AstroMultiblocksBuilder.STELLAR_SPLITTER.getBlockEntityType(), StellarSplitterRenderer::new));
        bus.addListener((ModelEvent.RegisterAdditional ev) -> { for (var loc : LOCS.values()) ev.register(loc); });
        bus.addListener(EventPriority.LOWEST, (RegisterColorHandlersEvent.Item ev) -> {
            List<Item> list = new ArrayList<>();
            for (var it : BuiltInRegistries.ITEM) if (it instanceof PipeBlockItem pbi && pbi.getBlock() instanceof MaterialPipeBlock) list.add(it);
            if (!list.isEmpty()) ev.register((st, idx) -> st.getItem() instanceof PipeBlockItem pbi && pbi.getBlock() instanceof MaterialPipeBlock mpb ? (idx == 0 ? (0xFF000000 | (mpb.material.getMaterialRGB() & 0x00FFFFFF)) : (idx == 1 ? 0xFF262626 : 0xFFFFFFFF)) : 0xFFFFFFFF, list.toArray(new Item[0]));
        });
        bus.addListener(EventPriority.LOWEST, (ModelEvent.BakingCompleted ev) -> {
            var mm = Minecraft.getInstance().getModelManager(); Map<String, BakedModel> map = new HashMap<>();
            for (var e : LOCS.entrySet()) { var bm = mm.getModel(e.getValue()); if (bm != null && bm != mm.getMissingModel()) map.put(e.getKey(), bm); }
            if (map.isEmpty()) return;
            try {
                Field f = MaterialPipeBlock.class.getField("renderer"); f.setAccessible(true);
                for (var b : BuiltInRegistries.BLOCK) {
                    if (!(b instanceof MaterialPipeBlock mpb) || mpb.renderer == null || mpb.renderer instanceof GicItemPipeRenderer) continue;
                    var target = map.get(keyOf(BuiltInRegistries.BLOCK.getKey(b).getPath()));
                    if (target != null) f.set(mpb, new GicItemPipeRenderer(mpb.renderer, target));
                }
            } catch (Throwable t) { t.printStackTrace(); }
        });
        NeoForge.EVENT_BUS.addListener(AstroMultiblocksBuilder::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(WirelessGridMultiblocks::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(PlanetaryCoreDrill::onRenderLevelStage);
        NeoForge.EVENT_BUS.addListener(AstroSoundsHandler::onClientTick);
    }
}
