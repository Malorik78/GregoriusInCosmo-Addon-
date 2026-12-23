package com.mikha.gregoriuscosmo;
import com.gregtechceu.gtceu.api.machine.RotationState;

import com.crist.celestech.astro.TipoAstro;
import com.crist.celestech.cliente.astro.AstroAnimable;
import com.crist.celestech.cliente.astro.AstroRenderer;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.data.block.GCYMBlocks;
import com.gregtechceu.gtceu.data.block.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.GTRecipeModifiers;
import com.gregtechceu.gtceu.data.recipe.GTRecipeTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class AstroMultiblocksBuilder {
    public static GTRecipeType QUASAR_GENERATOR_RECIPES, STELLAR_SPLITTER_RECIPES, NEBULA_CONDENSER_RECIPES, DARK_MATTER_EXTRACTOR_RECIPES, HADRON_COLLIDER_RECIPES, ORBITAL_SIPHON_RECIPES;
    public static MultiblockMachineDefinition QUASAR_GENERATOR, STELLAR_SPLITTER, NEBULA_CONDENSER, DARK_MATTER_EXTRACTOR, HADRON_COLLIDER, ORBITAL_SIPHON, SINGULARITY_STORAGE;
    public static FactoryBlockPattern loadPattern(String path) {
        FactoryBlockPattern pat = FactoryBlockPattern.start();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(AstroMultiblocksBuilder.class.getResourceAsStream(path), StandardCharsets.UTF_8))) {
            for (String line : br.lines().filter(l -> !l.isBlank()).toList()) pat.aisle(line.split(","));
        } catch (Exception e) { throw new RuntimeException(e); }
        return pat;
    }

    public static void registerAll(GTRegistrate reg) {
        QUASAR_GENERATOR_RECIPES = GTRecipeTypes.register("quasar_containment_generator", GTRecipeTypes.GENERATOR).setMaxIOSize(2, 2, 2, 2);
        STELLAR_SPLITTER_RECIPES = GTRecipeTypes.register("stellar_splitter", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(6, 12, 6, 8);
        NEBULA_CONDENSER_RECIPES = GTRecipeTypes.register("nebula_condenser", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(2, 4, 2, 4);
        DARK_MATTER_EXTRACTOR_RECIPES = GTRecipeTypes.register("dark_matter_extractor", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(4, 4, 4, 4);
        HADRON_COLLIDER_RECIPES = GTRecipeTypes.register("hadron_collider", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(4, 6, 4, 4);
        ORBITAL_SIPHON_RECIPES = GTRecipeTypes.register("orbital_siphon", GTRecipeTypes.MULTIBLOCK).setMaxIOSize(2, 2, 2, 4);

        QUASAR_GENERATOR = reg.multiblock("quasar_containment_generator", QuasarMachine::new)
                .langValue("Квазар-генератор в кольцах")
                .recipeTypes(QUASAR_GENERATOR_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_DIMENSIONAL_RIFT)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> loadPattern("/assets/gic/quasar_ring_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_DIMENSIONAL_RIFT.get())).where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1)).where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_DIMENSIONAL_RIFT.get()).or(Predicates.autoAbilities(def.getRecipeTypes())).or(Predicates.abilities(PartAbility.SUBSTATION_OUTPUT_ENERGY).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.OUTPUT_LASER).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2))).where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(AstroCoilsAndCasings.COIL_GRAVITON_TITANIUM.get()))
                        .where('L', Predicates.blocks(GTBlocks.FUSION_COIL.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_sturdy_hsse"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        STELLAR_SPLITTER = reg.multiblock("stellar_splitter", StellarSplitterMachine::new)
                .langValue("Звёздный инкубатор и лазерный расщепитель")
                .recipeTypes(STELLAR_SPLITTER_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_QUANTUM_LITHOGRAPHY)
                .recipeModifiers(GTRecipeModifiers.OC_NON_PERFECT)
                .pattern(def -> loadPattern("/assets/gic/stellar_splitter_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_QUANTUM_LITHOGRAPHY.get())).where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1)).where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_QUANTUM_LITHOGRAPHY.get()).or(Predicates.autoAbilities(def.getRecipeTypes())).or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2))).where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('E', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/gcym/high_temperature_smelting_casing"), ResourceLocation.parse("gtceu:block/multiblock/large_engraving_laser"))
                .hasBER(true).register();

        NEBULA_CONDENSER = reg.multiblock("nebula_condenser", NebulaCondenserMachine::new)
                .langValue("Nebula & Stardust Condenser")
                .recipeTypes(NEBULA_CONDENSER_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> loadPattern("/assets/gic/nebula_condenser_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.get()))
                        .where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.get()).or(Predicates.autoAbilities(def.getRecipeTypes())).or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GTBlocks.FUSION_COIL.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_tungstensteel"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        DARK_MATTER_EXTRACTOR = reg.multiblock("dark_matter_extractor", DarkMatterExtractorMachine::new)
                .langValue("Dark Matter & Antimatter Extractor")
                .recipeTypes(DARK_MATTER_EXTRACTOR_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> loadPattern("/assets/gic/dark_matter_extractor_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.get()))
                        .where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.get()).or(Predicates.autoAbilities(def.getRecipeTypes())).or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GTBlocks.FUSION_COIL.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_robust_tungstensteel"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        HADRON_COLLIDER = reg.multiblock("hadron_collider", HadronColliderMachine::new)
                .langValue("Large Hadron Collider")
                .recipeTypes(HADRON_COLLIDER_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> loadPattern("/assets/gic/hadron_collider_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.get()))
                        .where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_GRAVIMETRIC_QUASAR.get()).or(Predicates.autoAbilities(def.getRecipeTypes())).or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_tungstensteel"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        ORBITAL_SIPHON = reg.multiblock("orbital_siphon", OrbitalSiphonMachine::new)
                .langValue("Orbital Gas & Plasma Siphon")
                .recipeTypes(ORBITAL_SIPHON_RECIPES)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_ASTRO_THERMAL)
                .recipeModifiers(GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers.OC_PERFECT_SUBTICK)
                .pattern(def -> loadPattern("/assets/gic/orbital_siphon_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.get()))
                        .where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.get()).or(Predicates.autoAbilities(def.getRecipeTypes())).or(Predicates.abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1)).or(Predicates.abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_stable_titanium"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();

        SINGULARITY_STORAGE = reg.multiblock("singularity_storage", SingularityStorageMachine::new)
                .langValue("Singularity Storage")
                .recipeTypes(GTRecipeTypes.DUMMY_RECIPES).alwaysTryModifyRecipe(false)
                .rotationState(RotationState.NON_Y_AXIS)
                .appearanceBlock(AstroCoilsAndCasings.CASING_ASTRO_THERMAL)
                .pattern(def -> loadPattern("/assets/gic/singularity_storage_shape.txt")
                        .where('K', Predicates.controller(Predicates.blocks(def.get())))
                        .where('C', Predicates.blocks(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.get()))
                        .where('M', Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                        .where('H', Predicates.blocks(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.get()).or(Predicates.abilities(PartAbility.IMPORT_ITEMS, PartAbility.EXPORT_ITEMS, PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_FLUIDS)))
                        .where('G', Predicates.blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', Predicates.blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                        .where('L', Predicates.blocks(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()))
                        .where('-', Predicates.any()).build())
                .workableCasingModel(ResourceLocation.parse("gtceu:block/casings/solid/machine_casing_stable_titanium"), ResourceLocation.parse("gtceu:block/multiblock/fusion_reactor"))
                .hasBER(true).register();



        
    }

    public static class NebulaCondenserMachine extends WorkableElectricMultiblockMachine {
        public static final java.util.Set<NebulaCondenserMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
        public NebulaCondenserMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
        @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }
    }

            @OnlyIn(Dist.CLIENT)
    public static void onRenderLevelStage(net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
        if (event.getStage() != net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || (QuasarMachine.INSTANCES.isEmpty() && StellarSplitterMachine.INSTANCES.isEmpty() && NebulaCondenserMachine.INSTANCES.isEmpty() && DarkMatterExtractorMachine.INSTANCES.isEmpty() && HadronColliderMachine.INSTANCES.isEmpty() && OrbitalSiphonMachine.INSTANCES.isEmpty() && SingularityStorageMachine.INSTANCES.isEmpty())) return;
        var cam = event.getCamera().getPosition();
        var ps = event.getPoseStack();
        var buf = mc.renderBuffers().bufferSource();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        float time = mc.level.getGameTime() + pt;
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        com.mojang.blaze3d.systems.RenderSystem.disableCull();
        for (QuasarMachine m : QuasarMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            boolean active = m.getRecipeLogic().isWorking();
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 22.0 - cam.x, pos.getY() + 29.5 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 22.0 - cam.z);

            float rBH = active ? 6.2f : 5.5f;
            var vcSolid = buf.getBuffer(net.minecraft.client.renderer.RenderType.entitySolid(texWhite));
            int segs = 32, rings = 16;
            for (int i = 0; i < rings; i++) {
                float t0 = (float)(Math.PI * i / rings), t1 = (float)(Math.PI * (i + 1) / rings);
                float y0 = (float)Math.cos(t0) * rBH, y1 = (float)Math.cos(t1) * rBH;
                float r0 = (float)Math.sin(t0) * rBH, r1 = (float)Math.sin(t1) * rBH;
                var mat = ps.last().pose();
                for (int j = 0; j < segs; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / segs), a1 = (float)(2.0 * Math.PI * (j + 1) / segs);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcSolid.addVertex(mat, r0*c0, y0, r0*s0).setColor(2,1,6,255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(mat, r1*c0, y1, r1*s0).setColor(2,1,6,255).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(mat, r1*c1, y1, r1*s1).setColor(2,1,6,255).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(mat, r0*c1, y0, r0*s1).setColor(2,1,6,255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0).setNormal(ps.last(),0,1,0);
                }
            }

            var vcGlow = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            ps.pushPose();
            ps.mulPose(event.getCamera().rotation());
            float lR0 = rBH * 0.99f, lR1 = rBH * 1.42f, lR2 = rBH * 2.05f;
            var matL = ps.last().pose();
            int lSegs = 64;
            for (int j = 0; j < lSegs; j++) {
                float a0 = (float)(2.0 * Math.PI * j / lSegs), a1 = (float)(2.0 * Math.PI * (j + 1) / lSegs);
                float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                int r1c = active ? 255 : 240, g1c = active ? 250 : 200, b1c = active ? 230 : 255;
                int r2c = active ? 255 : 170, g2c = active ? 155 : 85,  b2c = active ? 70  : 255;
                vcGlow.addVertex(matL, lR0*c0, lR0*s0, 0f).setColor(r1c,g1c,b1c,255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matL, lR1*c0, lR1*s0, 0f).setColor(r2c,g2c,b2c,210).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matL, lR1*c1, lR1*s1, 0f).setColor(r2c,g2c,b2c,210).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matL, lR0*c1, lR0*s1, 0f).setColor(r1c,g1c,b1c,255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);

                vcGlow.addVertex(matL, lR1*c0, lR1*s0, 0f).setColor(r2c,g2c,b2c,210).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matL, lR2*c0, lR2*s0, 0f).setColor(r2c,g2c,b2c,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matL, lR2*c1, lR2*s1, 0f).setColor(r2c,g2c,b2c,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matL, lR1*c1, lR1*s1, 0f).setColor(r2c,g2c,b2c,210).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
            }
            ps.popPose();

            ps.pushPose();
            ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(22.0f));
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * (active ? 4.5f : 1.5f)));
            float[][] diskLayers = active
                ? new float[][]{{rBH*1.02f, rBH*1.55f, 255,250,235,255, 255,180,80,235}, {rBH*1.55f, rBH*2.55f, 255,170,70,225, 130,190,255,145}, {rBH*2.55f, 19.5f, 120,180,255,140, 80,120,255,0}}
                : new float[][]{{rBH*1.02f, rBH*1.55f, 255,225,255,255, 205,115,255,230}, {rBH*1.55f, rBH*2.55f, 195,95,255,220, 110,70,255,130}, {rBH*2.55f, 18.2f, 110,70,255,125, 70,40,190,0}};
            int dSegs = 72;
            for (int li = 0; li < diskLayers.length; li++) {
                float[] L = diskLayers[li];
                float ri = L[0], ro = L[1];
                var matD = ps.last().pose();
                for (int j = 0; j < dSegs; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / dSegs), a1 = (float)(2.0 * Math.PI * (j + 1) / dSegs);
                    float w0 = 0.62f + 0.38f * (float)Math.sin(a0 * (6.0f + li * 3.0f) + time * (0.18f + li * 0.07f));
                    float w1 = 0.62f + 0.38f * (float)Math.sin(a1 * (6.0f + li * 3.0f) + time * (0.18f + li * 0.07f));
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcGlow.addVertex(matD, ri*c0, 0f, ri*s0).setColor((int)(L[2]*w0),(int)(L[3]*w0),(int)(L[4]*w0),(int)L[5]).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matD, ro*c0, 0f, ro*s0).setColor((int)(L[6]*w0),(int)(L[7]*w0),(int)(L[8]*w0),(int)(L[9]*w0)).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matD, ro*c1, 0f, ro*s1).setColor((int)(L[6]*w1),(int)(L[7]*w1),(int)(L[8]*w1),(int)(L[9]*w1)).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matD, ri*c1, 0f, ri*s1).setColor((int)(L[2]*w1),(int)(L[3]*w1),(int)(L[4]*w1),(int)L[5]).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }
            ps.popPose();

            float jH = 19.6f, jR0 = active ? 1.6f : 1.25f, jR1 = active ? 3.6f : 2.6f;
            int jSegs = 24;
            var matJ = ps.last().pose();
            for (int dir : new int[]{1, -1}) {
                for (int j = 0; j < jSegs; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / jSegs + time * 0.1f), a1 = (float)(2.0 * Math.PI * (j + 1) / jSegs + time * 0.1f);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    int jr = active ? 190 : 185, jg = active ? 230 : 130, jb = 255, ja = active ? 215 : 160;
                    vcGlow.addVertex(matJ, jR0*c0, dir*rBH*0.75f, jR0*s0).setColor(jr,jg,jb,ja).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matJ, jR1*c0, dir*jH, jR1*s0).setColor(jr,jg,jb,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matJ, jR1*c1, dir*jH, jR1*s1).setColor(jr,jg,jb,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matJ, jR0*c1, dir*rBH*0.75f, jR0*s1).setColor(jr,jg,jb,ja).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }
                        for (int dir : new int[]{-1, 1}) { for (int qr : new int[]{0, 1, 2}) { float qy = dir * (18.6f - qr * 2.2f) + (float)Math.sin(time * 0.08f + qr) * 0.15f; float qIn = 2.6f + qr * 1.0f, qOut = qIn + 0.65f; var matQ = ps.last().pose(); for (int j = 0; j != 72; j++) { float a0 = (float)(2.0 * Math.PI * j / 72), a1 = (float)(2.0 * Math.PI * (j + 1) / 72); float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1); int al = 135 - qr * 25; vcGlow.addVertex(matQ, qIn*c0, qy, qIn*s0).setColor(165,135,255,al).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0); vcGlow.addVertex(matQ, qOut*c0, qy, qOut*s0).setColor(95,195,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0); vcGlow.addVertex(matQ, qOut*c1, qy, qOut*s1).setColor(95,195,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0); vcGlow.addVertex(matQ, qIn*c1, qy, qIn*s1).setColor(165,135,255,al).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0); } } }
            ps.popPose();
        }
        renderSplitters(ps, buf, cam, time, event);
        renderNebulas(ps, buf, cam, time);
        renderDarkMatter(ps, buf, cam, time, event);
        renderColliders(ps, buf, cam, time);
        renderSiphons(ps, buf, cam, time);
        renderStorages(ps, buf, cam, time, event);
        buf.endBatch();
        com.mojang.blaze3d.systems.RenderSystem.enableCull();
    }



        

    @OnlyIn(Dist.CLIENT)
    private static void renderSplitters(com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buf, net.minecraft.world.phys.Vec3 cam, float time, net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
        var mc = Minecraft.getInstance();
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        for (StellarSplitterMachine m : StellarSplitterMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            boolean active = m.getRecipeLogic().isWorking();
            double prog = active ? m.getRecipeLogic().getProgressPercent() : 0.45;
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 22.0 - cam.x, pos.getY() + 27.5 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 22.0 - cam.z);

            var vcW = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            for (int dir : new int[]{-1, 1}) {
                for (int mr : new int[]{0, 1, 2}) {
                    float ry = (dir == 1 ? (16.5f - mr * 2.8f) : (-19.5f + mr * 3.0f)) + (float)Math.sin(time * 0.08f + mr) * 0.35f;
                    float rIn = 4.6f + mr * 1.8f, rOut = rIn + 1.1f;
                    var matR = ps.last().pose();
                    for (int j = 0; j != 64; j++) {
                        float a0 = (float)(2.0 * Math.PI * j / 64), a1 = (float)(2.0 * Math.PI * (j + 1) / 64);
                        float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                        vcW.addVertex(matR, rIn*c0, ry, rIn*s0).setColor(80,210,255,205).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                        vcW.addVertex(matR, rOut*c0, ry, rOut*s0).setColor(80,210,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                        vcW.addVertex(matR, rOut*c1, ry, rOut*s1).setColor(80,210,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                        vcW.addVertex(matR, rIn*c1, ry, rIn*s1).setColor(80,210,255,205).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    }
                }
            }

            // Smooth solid plasma star core (no holes, no pixel blocks)
            float rStar = (float)(3.8 + prog * 2.4);
            var vcSolid = buf.getBuffer(net.minecraft.client.renderer.RenderType.entitySolid(texWhite));
            ps.pushPose();
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * 1.4f));
            for (int i = 0; i != 36; i++) {
                float t0 = (float)(Math.PI * i / 36), t1 = (float)(Math.PI * (i + 1) / 36);
                float y0 = (float)Math.cos(t0) * rStar, y1 = (float)Math.cos(t1) * rStar;
                float r0 = (float)Math.sin(t0) * rStar, r1 = (float)Math.sin(t1) * rStar;
                var mat = ps.last().pose();
                for (int j = 0; j != 72; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 72), a1 = (float)(2.0 * Math.PI * (j + 1) / 72);
                    float w0 = 0.72f + 0.28f * (float)Math.sin(a0 * 5.0f + t0 * 4.0f + time * 0.08f) * (float)Math.cos(a0 * 3.0f - t0 * 5.0f);
                    float w1 = 0.72f + 0.28f * (float)Math.sin(a1 * 5.0f + t0 * 4.0f + time * 0.08f) * (float)Math.cos(a1 * 3.0f - t0 * 5.0f);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcSolid.addVertex(mat, r0*c0, y0, r0*s0).setColor((int)(85*w0),(int)(145*w0),(int)(255*w0),255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(mat, r1*c0, y1, r1*s0).setColor((int)(115*w0),(int)(165*w0),(int)(255*w0),255).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(mat, r1*c1, y1, r1*s1).setColor((int)(115*w1),(int)(165*w1),(int)(255*w1),255).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(mat, r0*c1, y0, r0*s1).setColor((int)(85*w1),(int)(145*w1),(int)(255*w1),255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }
            ps.popPose();

            // Brighter smooth counter-rotating energy mask shell
            var vcW2 = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            float rMask = rStar * 1.24f;
            ps.pushPose();
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-time * 2.1f));
            ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(18.0f));
            for (int i = 0; i != 36; i++) {
                float t0 = (float)(Math.PI * i / 36), t1 = (float)(Math.PI * (i + 1) / 36);
                float y0 = (float)Math.cos(t0) * rMask, y1 = (float)Math.cos(t1) * rMask;
                float r0 = (float)Math.sin(t0) * rMask, r1 = (float)Math.sin(t1) * rMask;
                var matM = ps.last().pose();
                for (int j = 0; j != 72; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 72), a1 = (float)(2.0 * Math.PI * (j + 1) / 72);
                    float wave = 0.35f + 0.65f * Math.max(0f, (float)Math.sin(a0 * 6.0f + t0 * 5.0f - time * 0.14f));
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    int al = (int)(135 * wave);
                    vcW2.addVertex(matM, r0*c0, y0, r0*s0).setColor(175,135,255,al).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcW2.addVertex(matM, r1*c0, y1, r1*s0).setColor(110,205,255,al).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcW2.addVertex(matM, r1*c1, y1, r1*s1).setColor(110,205,255,al).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcW2.addVertex(matM, r0*c1, y0, r0*s1).setColor(175,135,255,al).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }
            ps.popPose();

            ps.pushPose();
            ps.mulPose(event.getCamera().rotation());
            float h0 = rMask * 0.98f, h1 = rMask * 1.55f;
            var matH = ps.last().pose();
            for (int j = 0; j != 64; j++) {
                float a0 = (float)(2.0 * Math.PI * j / 64), a1 = (float)(2.0 * Math.PI * (j + 1) / 64);
                float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                vcW2.addVertex(matH, h0*c0, h0*s0, 0f).setColor(160,130,255,145).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcW2.addVertex(matH, h1*c0, h1*s0, 0f).setColor(100,190,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcW2.addVertex(matH, h1*c1, h1*s1, 0f).setColor(100,190,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcW2.addVertex(matH, h0*c1, h0*s1, 0f).setColor(160,130,255,145).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
            }
            ps.popPose();

            // 6 aligned soft-glowing rotating laser beams (exact 60 deg alignment with emitters)
            float bR = 0.34f;
            for (int k = 0; k != 6; k++) {
                ps.pushPose();
                ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)(k * 60.0)));
                ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(time * 7.0f + k * 45.0f));
                var matB = ps.last().pose();
                float[][] sq = {{-bR,-bR},{-bR,bR},{bR,bR},{bR,-bR}};
                for (int side = 0; side != 4; side++) {
                    int nxt = (side + 1) % 4;
                    vcW2.addVertex(matB, 11.2f, sq[side][0], sq[side][1]).setColor(135,155,255,95).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcW2.addVertex(matB, rMask, sq[side][0]*0.32f, sq[side][1]*0.32f).setColor(195,220,255,185).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcW2.addVertex(matB, rMask, sq[nxt][0]*0.32f, sq[nxt][1]*0.32f).setColor(195,220,255,185).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcW2.addVertex(matB, 11.2f, sq[nxt][0], sq[nxt][1]).setColor(135,155,255,95).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
}
ps.popPose();
}
ps.popPose();
}
}

    @OnlyIn(Dist.CLIENT)
    private static void renderNebulas(com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buf, net.minecraft.world.phys.Vec3 cam, float time) {
        var mc = Minecraft.getInstance();
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        for (NebulaCondenserMachine m : NebulaCondenserMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            boolean active = m.getRecipeLogic().isWorking();
            float spd = active ? 0.9f : 0.35f;
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 22.0 - cam.x, pos.getY() + 13.5 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 22.0 - cam.z);

            var vc = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));

            // 1. Bottom collapse core + tilted plasma ring + compressing pulses
            float rCore = (active ? 2.5f : 2.1f) + (float)Math.sin(time * 0.12f * spd) * 0.15f;
            var vcSolid = buf.getBuffer(net.minecraft.client.renderer.RenderType.entitySolid(texWhite));
            for (int i = 0; i != 20; i++) {
                float t0 = (float)(Math.PI * i / 20), t1 = (float)(Math.PI * (i + 1) / 20);
                float y0 = (float)Math.cos(t0) * rCore, y1 = (float)Math.cos(t1) * rCore;
                float r0 = (float)Math.sin(t0) * rCore, r1 = (float)Math.sin(t1) * rCore;
                var matC = ps.last().pose();
                for (int j = 0; j != 40; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 40), a1 = (float)(2.0 * Math.PI * (j + 1) / 40);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcSolid.addVertex(matC, r0*c0, y0, r0*s0).setColor(18,12,48,255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matC, r1*c0, y1, r1*s0).setColor(28,18,72,255).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matC, r1*c1, y1, r1*s1).setColor(28,18,72,255).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matC, r0*c1, y0, r0*s1).setColor(18,12,48,255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            var vcGlow = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            ps.pushPose();
            ps.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(15.0f));
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * 2.2f * spd));
            var matD = ps.last().pose();
            for (int j = 0; j != 64; j++) {
                float a0 = (float)(2.0 * Math.PI * j / 64), a1 = (float)(2.0 * Math.PI * (j + 1) / 64);
                float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                vcGlow.addVertex(matD, (rCore*1.05f)*c0, 0f, (rCore*1.05f)*s0).setColor(180,145,255,235).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matD, (rCore*2.4f)*c0, 0f, (rCore*2.4f)*s0).setColor(95,205,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matD, (rCore*2.4f)*c1, 0f, (rCore*2.4f)*s1).setColor(95,205,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matD, (rCore*1.05f)*c1, 0f, (rCore*1.05f)*s1).setColor(180,145,255,235).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
            }
            ps.popPose();

            for (int pIdx : new int[]{0, 1, 2}) {
                float phase = ((time * 0.025f * spd) + pIdx * 0.333f) % 1.0f;
                float py = (1.0f - phase) * 9.5f;
                float prIn = rCore * 1.1f + (1.0f - phase) * 4.5f;
                float prOut = prIn + 0.55f;
                int pal = (int)(Math.sin(phase * Math.PI) * 195);
                var matP = ps.last().pose();
                for (int j = 0; j != 48; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 48), a1 = (float)(2.0 * Math.PI * (j + 1) / 48);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcGlow.addVertex(matP, prIn*c0, py, prIn*s0).setColor(135,180,255,pal).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matP, prOut*c0, py, prOut*s0).setColor(135,180,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matP, prOut*c1, py, prOut*s1).setColor(135,180,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matP, prIn*c1, py, prIn*s1).setColor(135,180,255,pal).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            // 2. Top 2-arm Spiral Galaxy in horizontal plane (y = 31.0)
            ps.pushPose();
            ps.translate(0.0, 31.0, 0.0);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * 0.9f * spd));
            var matG = ps.last().pose();
            int rSteps = 22, aSteps = 120;
            for (int ri = 0; ri != rSteps; ri++) {
                float f0 = (float)ri / rSteps, f1 = (float)(ri + 1) / rSteps;
                float rad0 = f0 * 19.2f, rad1 = f1 * 19.2f;
                for (int j = 0; j != aSteps; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / aSteps), a1 = (float)(2.0 * Math.PI * (j + 1) / aSteps);
                    float arm0 = (float)Math.pow(Math.max(0f, (float)Math.cos(2.0 * a0 - f0 * 6.8f)), 4.2);
                    float arm1 = (float)Math.pow(Math.max(0f, (float)Math.cos(2.0 * a1 - f0 * 6.8f)), 4.2);
                    float arm0b = (float)Math.pow(Math.max(0f, (float)Math.cos(2.0 * a0 - f1 * 6.8f)), 4.2);
                    float arm1b = (float)Math.pow(Math.max(0f, (float)Math.cos(2.0 * a1 - f1 * 6.8f)), 4.2);
                    float coreFade0 = Math.max(0f, 1.0f - f0 * 4.5f);
                    float coreFade1 = Math.max(0f, 1.0f - f1 * 4.5f);
                    float edgeFade0 = 1.0f - (float)Math.pow(f0, 1.6);
                    float edgeFade1 = 1.0f - (float)Math.pow(f1, 1.6);
                    int al0 = (int)(Math.min(1.0f, coreFade0 + arm0 * 0.9f) * edgeFade0 * 215);
                    int al1 = (int)(Math.min(1.0f, coreFade0 + arm1 * 0.9f) * edgeFade0 * 215);
                    int al1b = (int)(Math.min(1.0f, coreFade1 + arm1b * 0.9f) * edgeFade1 * 215);
                    int al0b = (int)(Math.min(1.0f, coreFade1 + arm0b * 0.9f) * edgeFade1 * 215);
                    int cr0 = (int)(195 - f0 * 75), cg0 = (int)(165 + f0 * 35), cb0 = 255;
                    int cr1 = (int)(195 - f1 * 75), cg1 = (int)(165 + f1 * 35), cb1 = 255;
                    vcGlow.addVertex(matG, rad0*(float)Math.cos(a0), 0f, rad0*(float)Math.sin(a0)).setColor(cr0,cg0,cb0,al0).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matG, rad1*(float)Math.cos(a0), 0f, rad1*(float)Math.sin(a0)).setColor(cr1,cg1,cb1,al0b).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matG, rad1*(float)Math.cos(a1), 0f, rad1*(float)Math.sin(a1)).setColor(cr1,cg1,cb1,al1b).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matG, rad0*(float)Math.cos(a1), 0f, rad0*(float)Math.sin(a1)).setColor(cr0,cg0,cb0,al1).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }
            ps.popPose();

            // 3. Funnel vortex streams pulled down from spiral arms into bottom core
            var matV = ps.last().pose();
            for (int vs = 0; vs != 16; vs++) {
                float f0 = (float)vs / 16, f1 = (float)(vs + 1) / 16;
                float y0 = 2.0f + f0 * 28.5f, y1 = 2.0f + f1 * 28.5f;
                float r0 = 2.2f + (float)Math.pow(f0, 0.85) * 14.5f;
                float r1 = 2.2f + (float)Math.pow(f1, 0.85) * 14.5f;
                for (int j = 0; j != 48; j++) {
float a0 = (float)(2.0 * Math.PI * j / 48) + f0 * 3.5f - time * 0.04f * spd;
float a1 = (float)(2.0 * Math.PI * (j + 1) / 48) + f0 * 3.5f - time * 0.04f * spd;
float b0 = (float)(2.0 * Math.PI * j / 48) + f1 * 3.5f - time * 0.04f * spd;
float b1 = (float)(2.0 * Math.PI * (j + 1) / 48) + f1 * 3.5f - time * 0.04f * spd;
float sw = 0.25f + 0.75f * Math.max(0f, (float)Math.sin(j * 0.5236f * 3.0f));
int al0 = (int)((105 - f0 * 60) * sw);
int al1 = (int)((105 - f1 * 60) * sw);
vcGlow.addVertex(matV, r0*(float)Math.cos(a0), y0, r0*(float)Math.sin(a0)).setColor(145,130,255,al0).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matV, r1*(float)Math.cos(b0), y1, r1*(float)Math.sin(b0)).setColor(95,205,255,al1).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matV, r1*(float)Math.cos(b1), y1, r1*(float)Math.sin(b1)).setColor(95,205,255,al1).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matV, r0*(float)Math.cos(a1), y0, r0*(float)Math.sin(a1)).setColor(145,130,255,al0).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
}
}
ps.popPose();
}
}
    
    @OnlyIn(Dist.CLIENT)
    private static void renderDarkMatter(com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buf, net.minecraft.world.phys.Vec3 cam, float time, net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
        var mc = Minecraft.getInstance();
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        for (DarkMatterExtractorMachine m : DarkMatterExtractorMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            boolean active = m.getRecipeLogic().isWorking();
            float spd = active ? 1.8f : 0.7f;
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 22.0 - cam.x, pos.getY() + 6.0 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 22.0 - cam.z);

            var vcGlow = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            var matR = ps.last().pose();
            for (int vs = 0; vs != 24; vs++) {
                float f0 = (float)vs / 24, f1 = (float)(vs + 1) / 24;
                float y0 = f0 * 32.0f, y1 = f1 * 32.0f;
                float rad0 = 2.6f - f0 * 1.4f + (float)Math.sin(f0 * 9.0f - time * 0.12f * spd) * 0.35f;
                float rad1 = 2.6f - f1 * 1.4f + (float)Math.sin(f1 * 9.0f - time * 0.12f * spd) * 0.35f;
                for (int j = 0; j != 48; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 48) + f0 * 5.0f - time * 0.08f * spd;
                    float a1 = (float)(2.0 * Math.PI * (j + 1) / 48) + f0 * 5.0f - time * 0.08f * spd;
                    float b0 = (float)(2.0 * Math.PI * j / 48) + f1 * 5.0f - time * 0.08f * spd;
                    float b1 = (float)(2.0 * Math.PI * (j + 1) / 48) + f1 * 5.0f - time * 0.08f * spd;
                    float rib = (float)Math.pow(Math.max(0f, (float)Math.cos(3.0 * (2.0 * Math.PI * j / 48) - f0 * 6.0f)), 2.0);
                    int al = (int)(45 + rib * 155);
                    vcGlow.addVertex(matR, rad0*(float)Math.cos(a0), y0, rad0*(float)Math.sin(a0)).setColor(115,55,235,al).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matR, rad1*(float)Math.cos(b0), y1, rad1*(float)Math.sin(b0)).setColor(75,165,255,al).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matR, rad1*(float)Math.cos(b1), y1, rad1*(float)Math.sin(b1)).setColor(75,165,255,al).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matR, rad0*(float)Math.cos(a1), y0, rad0*(float)Math.sin(a1)).setColor(115,55,235,al).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            for (int wIdx : new int[]{0, 1, 2, 3, 4}) {
                float ph = ((time * 0.022f * spd) + wIdx * 0.2f) % 1.0f;
                float wy = ph * 30.0f;
                float wr0 = 6.2f - ph * 4.4f, wr1 = wr0 + 0.75f;
                int wal = (int)(Math.sin(ph * Math.PI) * 205);
                var matW = ps.last().pose();
                for (int j = 0; j != 56; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 56), a1 = (float)(2.0 * Math.PI * (j + 1) / 56);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcGlow.addVertex(matW, wr0*c0, wy, wr0*s0).setColor(145,110,255,wal).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matW, wr1*c0, wy, wr1*s0).setColor(85,205,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matW, wr1*c1, wy, wr1*s1).setColor(85,205,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matW, wr0*c1, wy, wr0*s1).setColor(145,110,255,wal).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            ps.translate(0.0, 32.5, 0.0);
            float rAM = active ? 2.9f : 2.4f;
            var vcSolid = buf.getBuffer(net.minecraft.client.renderer.RenderType.entitySolid(texWhite));
            for (int i = 0; i != 24; i++) {
                float t0 = (float)(Math.PI * i / 24), t1 = (float)(Math.PI * (i + 1) / 24);
                float y0 = (float)Math.cos(t0) * rAM, y1 = (float)Math.cos(t1) * rAM;
                float r0 = (float)Math.sin(t0) * rAM, r1 = (float)Math.sin(t1) * rAM;
                var matS = ps.last().pose();
                for (int j = 0; j != 48; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 48), a1 = (float)(2.0 * Math.PI * (j + 1) / 48);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcSolid.addVertex(matS, r0*c0, y0, r0*s0).setColor(12,6,32,255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matS, r1*c0, y1, r1*s0).setColor(22,10,55,255).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matS, r1*c1, y1, r1*s1).setColor(22,10,55,255).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matS, r0*c1, y0, r0*s1).setColor(12,6,32,255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            var vcHalo = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            ps.mulPose(event.getCamera().rotation());
            var matH = ps.last().pose();
            for (int j = 0; j != 64; j++) {
                float a0 = (float)(2.0 * Math.PI * j / 64), a1 = (float)(2.0 * Math.PI * (j + 1) / 64);
                float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                vcHalo.addVertex(matH, (rAM*0.98f)*c0, (rAM*0.98f)*s0, 0f).setColor(135,215,255,235).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcHalo.addVertex(matH, (rAM*1.85f)*c0, (rAM*1.85f)*s0, 0f).setColor(150,85,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcHalo.addVertex(matH, (rAM*1.85f)*c1, (rAM*1.85f)*s1, 0f).setColor(150,85,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcHalo.addVertex(matH, (rAM*0.98f)*c1, (rAM*0.98f)*s1, 0f).setColor(135,215,255,235).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
            }
            ps.popPose();
        }
    }
    
    @OnlyIn(Dist.CLIENT)
    private static void renderColliders(com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buf, net.minecraft.world.phys.Vec3 cam, float time) {
        var mc = Minecraft.getInstance();
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        for (HadronColliderMachine m : HadronColliderMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            boolean active = m.getRecipeLogic().isWorking();
            float spd = active ? 0.14f : 0.055f;
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 22.0 - cam.x, pos.getY() + 8.0 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 22.0 - cam.z);

            var vc = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            var mat = ps.last().pose();
            float rRing = 19.0f;

            // 1. Two counter-rotating particle beams (4 bunches each with glowing tails)
            for (int dir : new int[]{1, -1}) {
                for (int b = 0; b != 4; b++) {
                    double headAng = dir * time * spd + b * (Math.PI / 2.0);
                    int tailSteps = 18;
                    for (int ts = 0; ts != tailSteps; ts++) {
                        double a0 = headAng - dir * ts * 0.045;
                        double a1 = headAng - dir * (ts + 1) * 0.045;
                        float fade = 1.0f - (float)ts / tailSteps;
                        float rad = 0.22f + fade * 0.35f;
                        int al = (int)(fade * fade * 235);
                        int cr = dir == 1 ? 185 : 95;
                        int cg = dir == 1 ? 115 : 210;
                        int cb = 255;
                        float x0 = (float)(Math.cos(a0) * rRing), z0 = (float)(Math.sin(a0) * rRing);
                        float x1 = (float)(Math.cos(a1) * rRing), z1 = (float)(Math.sin(a1) * rRing);
                        vc.addVertex(mat, x0, -rad, z0).setColor(cr,cg,cb,al).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                        vc.addVertex(mat, x1, -rad*0.8f, z1).setColor(cr,cg,cb,(int)(al*0.85f)).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                        vc.addVertex(mat, x1,  rad*0.8f, z1).setColor(cr,cg,cb,(int)(al*0.85f)).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                        vc.addVertex(mat, x0,  rad, z0).setColor(cr,cg,cb,al).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    }
                }
            }

            // 2. Collision flashes & boson shockwaves in 4 detector halls (N/S/E/W)
            float pulse = (float)Math.pow(Math.abs(Math.cos(time * spd * 2.0)), 6.0);
            float shockR = 0.7f + (1.0f - pulse) * 2.4f;
            int flashAl = (int)(80 + pulse * 175);
            for (int d = 0; d != 4; d++) {
                double dAng = d * (Math.PI / 2.0);
                float dx = (float)(Math.cos(dAng) * rRing);
                float dz = (float)(Math.sin(dAng) * rRing);
                ps.pushPose();
                ps.translate(dx, 0.0f, dz);
                var matD = ps.last().pose();
                for (int j = 0; j != 32; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 32), a1 = (float)(2.0 * Math.PI * (j + 1) / 32);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vc.addVertex(matD, 0.25f*c0, 0f, 0.25f*s0).setColor(235,245,255,flashAl).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vc.addVertex(matD, shockR*c0, 0f, shockR*s0).setColor(150,120,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vc.addVertex(matD, shockR*c1, 0f, shockR*s1).setColor(150,120,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vc.addVertex(matD, 0.25f*c1, 0f, 0.25f*s1).setColor(235,245,255,flashAl).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
                ps.popPose();
            }
            ps.popPose();
        }
    }
    

    @OnlyIn(Dist.CLIENT)
    private static void renderSiphons(com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buf, net.minecraft.world.phys.Vec3 cam, float time) {
        var mc = Minecraft.getInstance();
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        for (OrbitalSiphonMachine m : OrbitalSiphonMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            boolean active = m.getRecipeLogic().isWorking();
            float spd = active ? 4.5f : 1.8f;
            Direction front = m.getFrontFacing();
            Direction back = front.getOpposite();
            Direction shootDir = front.getCounterClockWise();
            var pos = m.getPos();
            double cx = pos.getX() + 0.5 + back.getStepX() * 9.0 - cam.x;
            double cy = pos.getY() + 0.5 - cam.y;
            double cz = pos.getZ() + 0.5 + back.getStepZ() * 9.0 - cam.z;
            ps.pushPose();
            ps.translate(cx, cy, cz);
            float yaw = switch (shootDir) { case EAST -> 0f; case NORTH -> 90f; case WEST -> 180f; default -> -90f; };
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw));

                        // 1. Heavy metallic 8-blade GT-style turbine rotor (3D nose cone + 8 wide pitched steel blades)
            ps.pushPose();
            ps.translate(-14.0f, 0f, 0f);
            ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(time * spd * 2.0f));
            var vcSolid = buf.getBuffer(net.minecraft.client.renderer.RenderType.entitySolid(texWhite));
            var matT = ps.last().pose();
            for (int b = 0; b != 8; b++) {
                double a0 = b * (Math.PI / 4.0) - 0.22;
                double a1 = b * (Math.PI / 4.0) + 0.22;
                float y0i = (float)Math.cos(a0) * 2.45f, z0i = (float)Math.sin(a0) * 2.45f;
                float y1i = (float)Math.cos(a1) * 2.45f, z1i = (float)Math.sin(a1) * 2.45f;
                float y0o = (float)Math.cos(a0 + 0.34) * 6.35f, z0o = (float)Math.sin(a0 + 0.34) * 6.35f;
                float y1o = (float)Math.cos(a1 + 0.34) * 6.35f, z1o = (float)Math.sin(a1 + 0.34) * 6.35f;
                vcSolid.addVertex(matT, -0.65f, y0i, z0i).setColor(52,58,74,255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcSolid.addVertex(matT,  0.65f, y0o, z0o).setColor(96,108,132,255).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcSolid.addVertex(matT,  0.65f, y1o, z1o).setColor(72,80,100,255).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcSolid.addVertex(matT, -0.65f, y1i, z1i).setColor(38,42,54,255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
            }
            ps.popPose();

            // 2. Beacon-like infinite plasma beam (-20.0 -> +340.0 blocks) with bright inner core & wide outer aura
            var vcGlow = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(time * spd * 3.5f));
            var matB = ps.last().pose();
            float rCore = active ? 0.85f : 0.62f;
            float rAura = rCore * 2.15f;
            float[][] sqC = {{-rCore,-rCore},{-rCore,rCore},{rCore,rCore},{rCore,-rCore}};
            float[][] sqA = {{-rAura,-rAura},{-rAura,rAura},{rAura,rAura},{rAura,-rAura}};
            for (int side = 0; side != 4; side++) {
                int nxt = (side + 1) % 4;
                vcGlow.addVertex(matB, -5.5f, sqC[side][0], sqC[side][1]).setColor(105,45,215,210).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matB, 340.0f, sqC[side][0], sqC[side][1]).setColor(85,35,195,195).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matB, 340.0f, sqC[nxt][0], sqC[nxt][1]).setColor(85,35,195,195).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matB, -5.5f, sqC[nxt][0], sqC[nxt][1]).setColor(105,45,215,210).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matB, 22.5f, sqA[side][0], sqA[side][1]).setColor(125,115,255,95).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matB, 340.0f, sqA[side][0], sqA[side][1]).setColor(100,195,255,70).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matB, 340.0f, sqA[nxt][0], sqA[nxt][1]).setColor(100,195,255,70).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
vcGlow.addVertex(matB, 22.5f, sqA[nxt][0], sqA[nxt][1]).setColor(125,115,255,95).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
}
ps.popPose();
}
}
    
    
    @OnlyIn(Dist.CLIENT)
    private static void renderStorages(com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buf, net.minecraft.world.phys.Vec3 cam, float time, net.neoforged.neoforge.client.event.RenderLevelStageEvent event) {
        var mc = Minecraft.getInstance();
        var texWhite = ResourceLocation.parse("minecraft:textures/misc/white.png");
        for (SingularityStorageMachine m : SingularityStorageMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction back = m.getFrontFacing().getOpposite();
            var pos = m.getPos();
            ps.pushPose();
            ps.translate(pos.getX() + 0.5 + back.getStepX() * 7.0 - cam.x, pos.getY() + 8.8 - cam.y, pos.getZ() + 0.5 + back.getStepZ() * 7.0 - cam.z);

            float rCore = 1.6f + (float)Math.sin(time * 0.08f) * 0.06f;
            var vcSolid = buf.getBuffer(net.minecraft.client.renderer.RenderType.entitySolid(texWhite));
            for (int i = 0; i != 24; i++) {
                float t0 = (float)(Math.PI * i / 24), t1 = (float)(Math.PI * (i + 1) / 24);
                float y0 = (float)Math.cos(t0) * rCore, y1 = (float)Math.cos(t1) * rCore;
                float r0 = (float)Math.sin(t0) * rCore, r1 = (float)Math.sin(t1) * rCore;
                var matS = ps.last().pose();
                for (int j = 0; j != 48; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 48), a1 = (float)(2.0 * Math.PI * (j + 1) / 48);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcSolid.addVertex(matS, r0*c0, y0, r0*s0).setColor(8,4,22,255).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matS, r1*c0, y1, r1*s0).setColor(16,8,42,255).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matS, r1*c1, y1, r1*s1).setColor(16,8,42,255).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcSolid.addVertex(matS, r0*c1, y0, r0*s1).setColor(8,4,22,255).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            var vcGlow = buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucentEmissive(texWhite));
            var matB = ps.last().pose();
            // Lower magnetic support rings under singularity
            float[][] supRings = {{-4.8f, 2.3f, 0.22f}, {-3.1f, 1.85f, 0.18f}};
            for (float[] sr : supRings) {
                float ry = sr[0], rr = sr[1], rw = sr[2];
                for (int j = 0; j != 48; j++) {
                    float a0 = (float)(2.0 * Math.PI * j / 48), a1 = (float)(2.0 * Math.PI * (j + 1) / 48);
                    float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                    vcGlow.addVertex(matB, (rr-rw)*c0, ry, (rr-rw)*s0).setColor(85,205,255,195).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matB, (rr+rw)*c0, ry, (rr+rw)*s0).setColor(125,135,255,40).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matB, (rr+rw)*c1, ry, (rr+rw)*s1).setColor(125,135,255,40).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                    vcGlow.addVertex(matB, (rr-rw)*c1, ry, (rr-rw)*s1).setColor(85,205,255,195).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                }
            }

            // 6 containment beams stopping cleanly on the outer shell of the sphere
            for (int c = 0; c != 6; c++) {
                double ang = c * (Math.PI / 3.0);
                float tx = (float)(Math.cos(ang) * 3.6f);
                float tz = (float)(Math.sin(ang) * 3.6f);
                float ty = 5.8f;
                float ex = (float)(Math.cos(ang) * (rCore * 0.88f));
                float ez = (float)(Math.sin(ang) * (rCore * 0.88f));
                float ey = rCore * 0.72f;
                float ox = (float)(-Math.sin(ang) * 0.11f);
                float oz = (float)(Math.cos(ang) * 0.11f);
                int al = (int)(135 + 85 * Math.sin(time * 0.12f + c));
                vcGlow.addVertex(matB, tx - ox, ty, tz - oz).setColor(110,210,255,al).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matB, ex - ox*0.6f, ey, ez - oz*0.6f).setColor(150,95,255,220).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matB, ex + ox*0.6f, ey, ez + oz*0.6f).setColor(150,95,255,220).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
                vcGlow.addVertex(matB, tx + ox, ty, tz + oz).setColor(110,210,255,al).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,1,0);
            }

            // Soft volumetric halo outside the sphere (no hard pink ring)
            ps.mulPose(event.getCamera().rotation());
            var matH = ps.last().pose();
            for (int j = 0; j != 64; j++) {
                float a0 = (float)(2.0 * Math.PI * j / 64), a1 = (float)(2.0 * Math.PI * (j + 1) / 64);
                float c0 = (float)Math.cos(a0), s0 = (float)Math.sin(a0), c1 = (float)Math.cos(a1), s1 = (float)Math.sin(a1);
                vcGlow.addVertex(matH, (rCore*1.03f)*c0, (rCore*1.03f)*s0, 0f).setColor(135,110,255,175).setUv(0,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matH, (rCore*1.55f)*c0, (rCore*1.55f)*s0, 0f).setColor(85,195,255,0).setUv(0,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matH, (rCore*1.55f)*c1, (rCore*1.55f)*s1, 0f).setColor(85,195,255,0).setUv(1,1).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
                vcGlow.addVertex(matH, (rCore*1.03f)*c1, (rCore*1.03f)*s1, 0f).setColor(135,110,255,175).setUv(1,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(ps.last(),0,0,1);
            }
            ps.popPose();
        }
    }
    @OnlyIn(Dist.CLIENT)
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    

    }

    public static class DarkMatterExtractorMachine extends WorkableElectricMultiblockMachine {
        public static final java.util.Set<DarkMatterExtractorMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
        public DarkMatterExtractorMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
        @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }
    

    }

    public static class HadronColliderMachine extends WorkableElectricMultiblockMachine {
        public static final java.util.Set<HadronColliderMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
        public HadronColliderMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
        @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }
    


    }

    public static class OrbitalSiphonMachine extends WorkableElectricMultiblockMachine {
        public static final java.util.Set<OrbitalSiphonMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
        private com.gregtechceu.gtceu.api.machine.TickableSubscription beamSub;
        public OrbitalSiphonMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public void onLoad() {
            super.onLoad();
            INSTANCES.add(this);
            if (!isRemote()) beamSub = subscribeServerTick(beamSub, this::tickLaserBeam);
        }
        @Override public void onUnload() {
            super.onUnload();
            INSTANCES.remove(this);
            if (beamSub != null) { beamSub.unsubscribe(); beamSub = null; }
        }
        private void tickLaserBeam() {
            if (!isFormed() || getLevel() == null || getOffsetTimer() % 4 != 0) return;
            var lvl = getLevel();
            Direction front = getFrontFacing();
            Direction back = front.getOpposite();
            Direction shoot = front.getCounterClockWise();
            double cx = getPos().getX() + 0.5 + back.getStepX() * 9.0;
            double cy = getPos().getY() + 0.5;
            double cz = getPos().getZ() + 0.5 + back.getStepZ() * 9.0;
            for (int step = 24; step != 118; step++) {
                double bx = cx + shoot.getStepX() * step;
                double by = cy;
                double bz = cz + shoot.getStepZ() * step;
                var box = new net.minecraft.world.phys.AABB(bx - 1.4, by - 1.4, bz - 1.4, bx + 1.4, by + 1.4, bz + 1.4);
                for (var ent : lvl.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, box)) {
                    ent.igniteForSeconds(5);
                    ent.hurt(lvl.damageSources().fellOutOfWorld(), 100.0f);
                }
                for (int ox : new int[]{-1, 0, 1}) {
                    for (int oy : new int[]{-1, 0, 1}) {
                        for (int oz : new int[]{-1, 0, 1}) {
                            var bp = net.minecraft.core.BlockPos.containing(bx + ox, by + oy, bz + oz);
                            var st = lvl.getBlockState(bp);
                            if (!st.isAir() && st.getDestroySpeed(lvl, bp) >= 0f && !st.is(AstroCoilsAndCasings.CASING_ASTRO_THERMAL.get()) && !st.is(GCYMBlocks.CASING_LASER_SAFE_ENGRAVING.get()) && !st.is(GTBlocks.FUSION_GLASS.get()) && !st.is(GTBlocks.SUPERCONDUCTING_COIL.get()) && !st.is(GTBlocks.FUSION_COIL.get())) {
                                lvl.removeBlock(bp, false);
                            }
                        }
                    }
                }
            }
        }
    


    }

        public static class SingularityStorageMachine extends com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine implements com.gregtechceu.gtceu.api.machine.feature.IUIMachine {
        public static final java.util.Set<SingularityStorageMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
        public SingularityStorageMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
        @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }
        @Override
        public com.lowdragmc.lowdraglib.gui.modular.ModularUI createUI(net.minecraft.world.entity.player.Player player) {
            var root = new com.lowdragmc.lowdraglib.gui.widget.WidgetGroup(0, 0, 216, 120);
            root.setBackground(com.gregtechceu.gtceu.api.gui.GuiTextures.BACKGROUND);
            root.addWidget(new com.lowdragmc.lowdraglib.gui.widget.LabelWidget(10, 8, "Singularity Storage Core"));
            var textPanel = new com.lowdragmc.lowdraglib.gui.widget.WidgetGroup(8, 24, 200, 86);
            textPanel.setBackground(com.gregtechceu.gtceu.api.gui.GuiTextures.DISPLAY);
            textPanel.addWidget(new com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget(8, 8, list -> {
                if (!isFormed()) {
                    list.add(net.minecraft.network.chat.Component.literal("Structure: NOT FORMED").withStyle(net.minecraft.ChatFormatting.RED)); MultiblockDiagnostics.appendErrorInfo(this, list);
                    return;
                }
                list.add(net.minecraft.network.chat.Component.literal("Status: SINGULARITY STABILIZED").withStyle(net.minecraft.ChatFormatting.AQUA));
                if (getLevel() instanceof net.minecraft.server.level.ServerLevel sl) {
                    var owner = getOwnerUUID() != null ? getOwnerUUID() : java.util.UUID.fromString("00000000-0000-0000-0000-000000000001");
                    var v = SingularityStorageData.get(sl).getVault(owner);
                    java.math.BigInteger totalItems = java.math.BigInteger.ZERO;
                    for (var amt : v.items.values()) totalItems = totalItems.add(amt);
                    java.math.BigInteger totalMb = java.math.BigInteger.ZERO;
                    for (var amt : v.fluids.values()) totalMb = totalMb.add(amt);
                    java.math.BigInteger totalBuckets = totalMb.divide(java.math.BigInteger.valueOf(1000L));
                    list.add(net.minecraft.network.chat.Component.literal("Types: " + v.items.size() + " Items | " + v.fluids.size() + " Fluids").withStyle(net.minecraft.ChatFormatting.GRAY));
                    list.add(net.minecraft.network.chat.Component.literal("Total Items: " + WirelessGridParts.formatUnits(totalItems)).withStyle(net.minecraft.ChatFormatting.WHITE));
                    list.add(net.minecraft.network.chat.Component.literal("Total Fluids: " + WirelessGridParts.formatUnits(totalBuckets) + " Buckets").withStyle(net.minecraft.ChatFormatting.GOLD));
                }
            }));
            root.addWidget(textPanel);
            return new com.lowdragmc.lowdraglib.gui.modular.ModularUI(216, 120, this, player).widget(root);
        }
    }

    public static class QuasarMachine extends WorkableElectricMultiblockMachine {
        public static final java.util.Set<QuasarMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
        public QuasarMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); }
        @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); }
    }
    public static class StellarSplitterMachine extends WorkableElectricMultiblockMachine { public static final java.util.Set<StellarSplitterMachine> INSTANCES = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>()); public StellarSplitterMachine(IMachineBlockEntity holder) { super(holder); } @Override public void onLoad() { super.onLoad(); INSTANCES.add(this); } @Override public void onUnload() { super.onUnload(); INSTANCES.remove(this); } }
    }
