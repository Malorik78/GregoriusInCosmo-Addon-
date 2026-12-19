package com.mikha.gregoriuscosmo;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@OnlyIn(Dist.CLIENT)
public class AstroSoundsHandler {
    public static void onClientTick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        long t = mc.level.getGameTime();
        var pPos = mc.player.position();

        // 1. Quasar Generator (moved Beacon + Conduit harmonic hum here)
        for (var m : AstroMultiblocksBuilder.QuasarMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction b = m.getFrontFacing().getOpposite();
            double cx = m.getPos().getX() + 0.5 + b.getStepX() * 22.0;
            double cy = m.getPos().getY() + 29.5;
            double cz = m.getPos().getZ() + 0.5 + b.getStepZ() * 22.0;
            if (pPos.distanceToSqr(cx, cy, cz) > 10000.0) continue;
            boolean act = m.getRecipeLogic().isWorking();
            if (t % 70 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, act ? 3.8f : 2.8f, act ? 0.68f : 0.55f, false);
            if (t % 50 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.BLOCKS, act ? 3.4f : 2.4f, 0.6f, false);
        }

        // 2. Stellar Splitter (moved Portal + Heartbeat deep pulse here)
        for (var m : AstroMultiblocksBuilder.StellarSplitterMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction b = m.getFrontFacing().getOpposite();
            double cx = m.getPos().getX() + 0.5 + b.getStepX() * 22.0;
            double cy = m.getPos().getY() + 27.5;
            double cz = m.getPos().getZ() + 0.5 + b.getStepZ() * 22.0;
            if (pPos.distanceToSqr(cx, cy, cz) > 10000.0) continue;
            boolean act = m.getRecipeLogic().isWorking();
            if (t % 75 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, act ? 3.8f : 2.8f, act ? 0.52f : 0.45f, false);
            if (t % 40 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, act ? 3.2f : 2.2f, 0.5f, false);
        }

        // 3. Nebula Condenser (kept Conduit ambient, wider range)
        for (var m : AstroMultiblocksBuilder.NebulaCondenserMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction b = m.getFrontFacing().getOpposite();
            double cx = m.getPos().getX() + 0.5 + b.getStepX() * 22.0;
            double cy = m.getPos().getY() + 24.0;
            double cz = m.getPos().getZ() + 0.5 + b.getStepZ() * 22.0;
            if (pPos.distanceToSqr(cx, cy, cz) > 10000.0) continue;
            boolean act = m.getRecipeLogic().isWorking();
            if (t % 80 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.CONDUIT_AMBIENT, SoundSource.BLOCKS, act ? 3.8f : 2.8f, 0.58f, false);
        }

        // 4. Dark Matter Extractor (removed "pyn" frame fill, pure Anchor hum)
        for (var m : AstroMultiblocksBuilder.DarkMatterExtractorMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction b = m.getFrontFacing().getOpposite();
            double cx = m.getPos().getX() + 0.5 + b.getStepX() * 22.0;
            double cy = m.getPos().getY() + 26.0;
            double cz = m.getPos().getZ() + 0.5 + b.getStepZ() * 22.0;
            if (pPos.distanceToSqr(cx, cy, cz) > 10000.0) continue;
            boolean act = m.getRecipeLogic().isWorking();
            if (t % 75 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.RESPAWN_ANCHOR_AMBIENT, SoundSource.BLOCKS, act ? 3.8f : 2.8f, 0.5f, false);
        }

        // 5. Hadron Collider (kept Beacon + Amethyst chimes, wider range)
        for (var m : AstroMultiblocksBuilder.HadronColliderMachine.INSTANCES) {
            if (m.getLevel() != mc.level || !m.isFormed()) continue;
            Direction b = m.getFrontFacing().getOpposite();
            double cx = m.getPos().getX() + 0.5 + b.getStepX() * 22.0;
            double cy = m.getPos().getY() + 8.0;
            double cz = m.getPos().getZ() + 0.5 + b.getStepZ() * 22.0;
            if (pPos.distanceToSqr(cx, cy, cz) > 10000.0) continue;
            boolean act = m.getRecipeLogic().isWorking();
            if (t % 65 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, act ? 3.6f : 2.6f, act ? 0.85f : 0.72f, false);
            if (t % 22 == 0) mc.level.playLocalSound(cx, cy, cz, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, act ? 2.6f : 1.6f, act ? 0.65f : 0.55f, false);
        }
    }
}