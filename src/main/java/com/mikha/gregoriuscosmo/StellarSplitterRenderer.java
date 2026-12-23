package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class StellarSplitterRenderer implements BlockEntityRenderer<BlockEntity> {

    public StellarSplitterRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public boolean shouldRenderOffScreen(BlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(BlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (!(be instanceof IMachineBlockEntity mbe)) return;
        if (!(mbe.getMetaMachine() instanceof AstroMultiblocksBuilder.StellarSplitterMachine splitter)) return;
        if (!splitter.isFormed() || !splitter.isActive()) return;

        float time = (be.getLevel() != null ? be.getLevel().getGameTime() : 0L) + partialTick;
        float rawProg = (float) splitter.recipeLogic.getProgressPercent(); float progress = (rawProg <= 0.01f) ? (float)((time % 100.0f) / 100.0f) : rawProg;
        Direction facing = splitter.getFrontFacing();

        // Смещаем центр рендера внутрь колец Звёздного Инкубатора (на 5 блоков назад от лицевой панели и на 4 блока вверх)
        ps.pushPose();
        ps.translate(0.5 - facing.getStepX() * 5.0, 4.5, 0.5 - facing.getStepZ() * 5.0);

        VertexConsumer vc = buf.getBuffer(RenderType.lightning());

        // Фаза 1 (0..85%): рост и разгорание протозвезды; Фаза 2 (85..100%): сжатие ядра под ударом лазеров
        float starScale;
        if (progress < 0.85f) {
            float t = progress / 0.85f;
            starScale = 0.25f + t * 1.35f + (float) Math.sin(time * 0.18f) * 0.06f;
        } else {
            float t = (progress - 0.85f) / 0.15f;
            starScale = Math.max(0.35f, 1.60f * (1.0f - t * 0.65f)) + (float) Math.sin(time * 0.65f) * 0.12f;
        }

        // Цвет переходит от холодного голубого (накачка газа) к яркому золотисто-белому (термоядерное зажигание)
        float heat = Math.min(1.0f, progress / 0.85f);
        float rCore = 0.35f + heat * 0.65f;
        float gCore = 0.75f + heat * 0.25f;
        float bCore = 1.0f - heat * 0.35f;

        // Внутреннее плотное ядро протозвезды
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(time * 2.2f));
        ps.mulPose(Axis.XP.rotationDegrees(time * 1.5f));
        ps.scale(starScale * 0.65f, starScale * 0.65f, starScale * 0.65f);
        drawOctahedron(vc, ps.last().pose(), 1.0f, 1.0f, 1.0f, 0.95f);
        ps.popPose();

        // Внешняя светящаяся корона звезды
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-time * 1.4f));
        ps.mulPose(Axis.ZP.rotationDegrees(time * 1.8f));
        ps.scale(starScale, starScale, starScale);
        drawOctahedron(vc, ps.last().pose(), rCore, gCore, bCore, 0.55f);
        ps.popPose();

        // Фаза 2 (85..100%): 6 мощных фокусирующих лазерных лучей из колец в центр звезды!
        if (progress >= 0.85f) {
            float laserPulse = 0.09f + (float) Math.abs(Math.sin(time * 0.8f)) * 0.06f;
            float dist = 3.8f;
            float[][] emitters = {
                { 0f,  dist, 0f },
                { 0f, -dist, 0f },
                { dist * 0.866f,  dist * 0.5f, 0f },
                {-dist * 0.866f,  dist * 0.5f, 0f },
                { dist * 0.866f, -dist * 0.5f, 0f },
                {-dist * 0.866f, -dist * 0.5f, 0f }
            };

            ps.pushPose();
            float rotY = switch (facing) {
                case EAST, WEST -> 90f;
                default -> 0f;
            };
            ps.mulPose(Axis.YP.rotationDegrees(rotY));
            Matrix4f mat = ps.last().pose();
            for (float[] e : emitters) {
                drawBeam(vc, mat, e[0], e[1], e[2], 0f, 0f, 0f, laserPulse, 0.25f, 0.95f, 1.0f, 0.92f);
            }
            ps.popPose();
        }

        ps.popPose();
    }

    private static void drawOctahedron(VertexConsumer vc, Matrix4f mat, float r, float g, float b, float a) {
        float[][] v = {
            { 0f,  1f,  0f}, { 0f, -1f,  0f},
            { 1f,  0f,  0f}, {-1f,  0f,  0f},
            { 0f,  0f,  1f}, { 0f,  0f, -1f}
        };
        int[][] faces = {
            {0, 4, 2}, {0, 2, 5}, {0, 5, 3}, {0, 3, 4},
            {1, 2, 4}, {1, 5, 2}, {1, 3, 5}, {1, 4, 3}
        };
        for (int[] f : faces) {
            vc.addVertex(mat, v[f[0]][0], v[f[0]][1], v[f[0]][2]).setColor(r, g, b, a);
            vc.addVertex(mat, v[f[1]][0], v[f[1]][1], v[f[1]][2]).setColor(r, g, b, a);
            vc.addVertex(mat, v[f[2]][0], v[f[2]][1], v[f[2]][2]).setColor(r, g, b, a);
            vc.addVertex(mat, v[f[2]][0], v[f[2]][1], v[f[2]][2]).setColor(r, g, b, a);
        }
    }

    private static void drawBeam(VertexConsumer vc, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float w, float r, float g, float b, float a) {
        vc.addVertex(mat, x1 - w, y1, z1 - w).setColor(r, g, b, a);
        vc.addVertex(mat, x1 + w, y1, z1 + w).setColor(r, g, b, a);
        vc.addVertex(mat, x2 + w, y2, z2 + w).setColor(r, g, b, a);
        vc.addVertex(mat, x2 - w, y2, z2 - w).setColor(r, g, b, a);

        vc.addVertex(mat, x1, y1 - w, z1 + w).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1 + w, z1 - w).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2 + w, z2 - w).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2 - w, z2 + w).setColor(r, g, b, a);
    }
}