package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.world.item.Item;

import java.util.LinkedHashMap;
import java.util.Map;

public class AstroComponentsAndCircuits {
    public static final Map<String, ItemEntry<Item>> ITEMS = new LinkedHashMap<>();

    private static ItemEntry<Item> regItem(GTRegistrate reg, String id, String lang) {
        ItemEntry<Item> entry = reg.item(id, Item::new).lang(lang).register();
        ITEMS.put(id, entry);
        return entry;
    }

    public static void registerAll(GTRegistrate reg) {
        String[][] tiers = {
            {"uev", "UEV", "Stellar"},
            {"uiv", "UIV", "Graviton"},
            {"uxv", "UXV", "Aether"},
            {"opv", "OpV", "Cosmic Infinity"}
        };

        // 1. 20 микросхем и печатных плат (UEV -> UIV -> UXV -> OpV)
        String[][] circuitGrades = {
            {"circuit_board", "Quantum Circuit Board"},
            {"processor", "Processor"},
            {"assembly", "Processor Assembly"},
            {"supercomputer", "Processor Supercomputer"},
            {"mainframe", "Processor Mainframe"}
        };

        for (String[] t : tiers) {
            String prefix = t[2].toLowerCase().replace(" ", "_");
            for (String[] g : circuitGrades) {
                regItem(reg, prefix + "_" + g[0], t[2] + " " + g[1] + " (" + t[1] + ")");
            }
        }

        // 2. 4 тира Планетарных Буровых Головок (UEV..OpV) + Орбитальные предметы Космического Лифта
        for (String[] t : tiers) {
            regItem(reg, t[0] + "_core_drill_head", t[2] + " Planetary Core Drill Head (" + t[1] + ")");
        }
        regItem(reg, "orbital_supply_capsule", "Orbital Supply Capsule");
        regItem(reg, "orbital_telemetry_drive", "Orbital Telemetry Data Drive");
        regItem(reg, "exotic_star_core", "Exotic Star Core");
        regItem(reg, "dimensional_blueprint", "Dimensional Singularity Blueprint");
    }
}