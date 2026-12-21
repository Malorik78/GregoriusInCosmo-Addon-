package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public class MultiblockDiagnostics {
    public static void appendErrorInfo(MultiblockControllerMachine ctrl, List<Component> textList) {
        if (ctrl == null || ctrl.isFormed() || ctrl.isRemote()) return;
        try {
            var err = ctrl.getMultiblockState().error;
            if (err != null) {
                var pos = err.getPos();
                var info = err.getErrorInfo();
                if (info != null) {
                    textList.add(Component.literal("Missing/Invalid: ").withStyle(ChatFormatting.YELLOW).append(info));
                }
                if (pos != null) {
                    textList.add(Component.literal("At Coords: X=" + pos.getX() + " Y=" + pos.getY() + " Z=" + pos.getZ()).withStyle(ChatFormatting.GOLD));
                }
            }
        } catch (Throwable ignored) {}
    }
}