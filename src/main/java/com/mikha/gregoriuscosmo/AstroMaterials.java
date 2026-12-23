package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.fluid.FluidBuilder;
import com.gregtechceu.gtceu.api.fluid.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.material.material.Material;
import com.gregtechceu.gtceu.api.material.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.material.material.info.MaterialIconSet;
import net.minecraft.resources.ResourceLocation;

public class AstroMaterials {
    // Базовые космические пыли, газы, жидкости и плазмы
    public static Material COSMIC_DUST, INTERSTELLAR_HYDROGEN, RIFT_ETHER, SOLAR_CORONA_PLASMA;
    public static Material POSITRON_PLASMA, HIGGS_BOSON, GRAVITON_PLASMA, TACHYON_CONDENSATE, STRANGE_MATTER;
    public static Material PROTOSTELLAR_DUST, IONIZED_STELLAR_PLASMA, RELICT_CRYO_GAS;
    public static Material NEUTRON_STAR_SHARD, SINGULARITY_CORE;
    public static Material DARK_MATTER_CONDENSATE, STABILIZED_ANTIMATTER, SINGULAR_QUASAR_FUEL, DEGENERATE_QUASAR_PLASMA;

            // 3 турбинных сплава для роторов (ZPM -> OpV) и 2 турбинные плазмы (UIV -> UXV)
    public static Material CHRONO_INCONEL;
    public static Material MAGNETO_RHENIUM_HASTELLOY;
    public static Material QUASAR_IRIDIUM_MONOCRYSTAL;
    public static Material HYPER_ARGON_PLASMA, PLANETARY_CRYO_COOLANT;
    public static Material VOID_TACHYON_PLASMA;
    // 3 ранне-средних космических сплава (HV -> IV -> ZPM)
    public static Material ORBITAL_ALUMINIDE;         // HV-EV
    public static Material ASTRO_OSMIRIDIUM_STEEL;    // IV-LuV
    public static Material QUANTUM_TRITANIUM_STEEL;   // ZPM-UV
    // 4 сквозных конструкционных сплава (UEV -> UIV -> UXV -> OpV) со всеми пластинами, гайками, шестернями, роторами и рамами
    public static Material STELLAR_SUPERALLOY;        // UEV
    public static Material GRAVITON_TITANIUM;         // UIV
    public static Material AETHER_QUARK_MATRIX;       // UXV
    public static Material COSMIC_INFINITY_ALLOY;     // OpV

    // 4 сверхпроводника (UEV -> UIV -> UXV -> OpV) с кабелями 1x..16x без потерь
    public static Material CHRONO_NEUTRONIUM_SC;      // UEV Superconductor
    public static Material TACHYON_SINGULARITY_SC;    // UIV Superconductor
    public static Material VOID_ANTIMATTER_SC;        // UXV Superconductor
    public static Material OMNIVERSAL_ABSOLUTE_SC;    // OpV Superconductor

    private static Material.Builder fullAlloy(String name, int color, MaterialIconSet iconSet, int blastTemp, int rotorSpeed, int rotorDamage, int rotorDurability) {
        return new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", name))
                .ingot().fluid()
                .color(color)
                .iconSet(iconSet)
                .blastTemp(blastTemp)
                .rotorStats(rotorSpeed, rotorDamage, 10.0f + (rotorSpeed / 100.0f), rotorDurability)
                .flags(
                        MaterialFlags.GENERATE_PLATE,
                                                MaterialFlags.GENERATE_DENSE,
                        MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_LONG_ROD,
                        MaterialFlags.GENERATE_BOLT_SCREW,
                        MaterialFlags.GENERATE_RING,
                        MaterialFlags.GENERATE_ROUND,
                        MaterialFlags.GENERATE_SPRING,
                        MaterialFlags.GENERATE_SPRING_SMALL,
                        MaterialFlags.GENERATE_GEAR,
                        MaterialFlags.GENERATE_SMALL_GEAR,
                        MaterialFlags.GENERATE_FINE_WIRE,
                        MaterialFlags.GENERATE_FOIL,
                        MaterialFlags.GENERATE_ROTOR,
                        MaterialFlags.GENERATE_FRAME
                );
    }

    private static Material.Builder superconductor(String name, int color, int tier, int amps) {
        return new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", name))
                .ingot().fluid()
                .color(color)
                .iconSet(MaterialIconSet.SHINY)
                .cableProperties(GTValues.V[tier], amps, 0, true)
                .flags(
                        MaterialFlags.GENERATE_PLATE,
                        MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_FINE_WIRE,
                        MaterialFlags.GENERATE_FOIL,
                        MaterialFlags.GENERATE_SPRING,
                        MaterialFlags.GENERATE_SPRING_SMALL
                );
    }

    public static void register() {
        // 1. Космические пыли и жидкости
        COSMIC_DUST = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "cosmic_dust"))
                .dust().color(0x6D5ACF).iconSet(MaterialIconSet.FINE).buildAndRegister();
        INTERSTELLAR_HYDROGEN = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "interstellar_hydrogen"))
                .gas().color(0x52A8FF).buildAndRegister();
        RIFT_ETHER = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "rift_ether"))
                .liquid().color(0x8B42FF).buildAndRegister();
        SOLAR_CORONA_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "solar_corona_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0xFF9E3D).buildAndRegister();

        POSITRON_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "positron_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0x4EE2FF).buildAndRegister();
        HIGGS_BOSON = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "higgs_boson"))
                .dust().color(0xD875FF).iconSet(MaterialIconSet.SHINY).buildAndRegister();
        GRAVITON_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "graviton_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0x6C4BFF).buildAndRegister();
        TACHYON_CONDENSATE = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "tachyon_condensate"))
                .liquid().color(0x2EF2C8).buildAndRegister();
        STRANGE_MATTER = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "strange_matter"))
                .dust().color(0x3B1D7A).iconSet(MaterialIconSet.NETHERSTAR).buildAndRegister();

        PROTOSTELLAR_DUST = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "protostellar_dust"))
                .dust().color(0x9A8CFF).iconSet(MaterialIconSet.BRIGHT).buildAndRegister();
        IONIZED_STELLAR_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "ionized_stellar_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0x5CC8FF).buildAndRegister();
        RELICT_CRYO_GAS = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "relict_cryo_gas"))
                .gas().color(0x88E5FF).buildAndRegister();

        NEUTRON_STAR_SHARD = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "neutron_star_shard"))
                .dust().color(0xB8E0FF).iconSet(MaterialIconSet.METALLIC).buildAndRegister();
        SINGULARITY_CORE = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "singularity_core"))
                .dust().color(0x1D0E42).iconSet(MaterialIconSet.NETHERSTAR).buildAndRegister();

        DARK_MATTER_CONDENSATE = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "dark_matter_condensate"))
                .liquid().color(0x2B145E).buildAndRegister();
        STABILIZED_ANTIMATTER = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "stabilized_antimatter"))
                .liquid().color(0x5B2EFF).buildAndRegister();
        SINGULAR_QUASAR_FUEL = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "singular_quasar_fuel"))
                .liquid().color(0x9C4DFF).buildAndRegister();
        DEGENERATE_QUASAR_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "degenerate_quasar_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0x472878).buildAndRegister();

                // 0. 3 ранне-средних космических сплава (HV -> IV -> ZPM)
        ORBITAL_ALUMINIDE = fullAlloy("orbital_aluminide", 0xB8D0E8, MaterialIconSet.METALLIC, 1800, 450, 8, 64000)
                .buildAndRegister();
        ASTRO_OSMIRIDIUM_STEEL = fullAlloy("astro_osmiridium_steel", 0xC89646, MaterialIconSet.SHINY, 3600, 750, 12, 128000)
                .buildAndRegister();
        QUANTUM_TRITANIUM_STEEL = fullAlloy("quantum_tritanium_steel", 0x4B6EB8, MaterialIconSet.BRIGHT, 5400, 1000, 15, 192000)
                .buildAndRegister();
        // 2. 4 Конструкционных сплава (UEV -> UIV -> UXV -> OpV) со всеми пластинами, гайками, шестернями, роторами и рамами
        STELLAR_SUPERALLOY = fullAlloy("stellar_superalloy", 0x7C6BFF, MaterialIconSet.SHINY, 11800, 1200, 18, 256000)
                .buildAndRegister();
        GRAVITON_TITANIUM = fullAlloy("graviton_titanium", 0x45B6FF, MaterialIconSet.METALLIC, 13600, 1600, 24, 512000)
                .buildAndRegister();
        AETHER_QUARK_MATRIX = fullAlloy("aether_quark_matrix", 0xC852FF, MaterialIconSet.BRIGHT, 15400, 2200, 32, 1024000)
                .buildAndRegister();
        COSMIC_INFINITY_ALLOY = fullAlloy("cosmic_infinity_alloy", 0xFFCC4D, MaterialIconSet.NETHERSTAR, 17800, 3200, 48, 2048000)
                .buildAndRegister();

                // 4. Турбинные сплавы для роторов и плазмы энергетической прогрессии
        CHRONO_INCONEL = fullAlloy("chrono_inconel", 0x62C49A, MaterialIconSet.SHINY, 6800, 1600, 22, 512000)
                .buildAndRegister();
        MAGNETO_RHENIUM_HASTELLOY = fullAlloy("magneto_rhenium_hastelloy", 0x9F7AEA, MaterialIconSet.BRIGHT, 13200, 2100, 34, 1536000)
                .buildAndRegister();
        QUASAR_IRIDIUM_MONOCRYSTAL = fullAlloy("quasar_iridium_monocrystal", 0xF6AD55, MaterialIconSet.NETHERSTAR, 17400, 2600, 52, 4096000)
                .buildAndRegister();

        HYPER_ARGON_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "hyper_argon_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0x805AD5).buildAndRegister();
        PLANETARY_CRYO_COOLANT = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "planetary_cryo_coolant")).liquid().color(0x38E8FF).buildAndRegister();
        VOID_TACHYON_PLASMA = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "void_tachyon_plasma"))
                .fluid(FluidStorageKeys.PLASMA, new FluidBuilder()).color(0x38B2AC).buildAndRegister();
        // 3. 4 Сверхпроводника (UEV -> UIV -> UXV -> OpV) с кабелями 1x, 2x, 4x, 8x, 16x без потерь
        CHRONO_NEUTRONIUM_SC = superconductor("chrono_neutronium_superconductor", 0x5CE1E6, GTValues.UEV, 16)
                .buildAndRegister();
        TACHYON_SINGULARITY_SC = superconductor("tachyon_singularity_superconductor", 0x2EF2A0, GTValues.UIV, 16)
                .buildAndRegister();
        VOID_ANTIMATTER_SC = superconductor("void_antimatter_superconductor", 0x9B4DFF, GTValues.UXV, 16)
                .buildAndRegister();
        OMNIVERSAL_ABSOLUTE_SC = superconductor("omniversal_absolute_superconductor", 0xFFD966, GTValues.OpV, 64)
                .buildAndRegister();
    }
}
