package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.material.material.Material;
import com.gregtechceu.gtceu.api.material.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.fluid.FluidBuilder;
import com.gregtechceu.gtceu.api.fluid.store.FluidStorageKeys;
import net.minecraft.resources.ResourceLocation;

public class AstroMaterials {
    public static Material COSMIC_DUST, INTERSTELLAR_HYDROGEN, RIFT_ETHER, SOLAR_CORONA_PLASMA;
    public static Material POSITRON_PLASMA, HIGGS_BOSON, GRAVITON_PLASMA, TACHYON_CONDENSATE, STRANGE_MATTER;
    public static Material PROTOSTELLAR_DUST, IONIZED_STELLAR_PLASMA, RELICT_CRYO_GAS;
    public static Material NEUTRON_STAR_SHARD, STELLAR_SUPERALLOY, SINGULARITY_CORE;
    public static Material DARK_MATTER_CONDENSATE, STABILIZED_ANTIMATTER, SINGULAR_QUASAR_FUEL, DEGENERATE_QUASAR_PLASMA;

    public static void register() {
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
        STELLAR_SUPERALLOY = new Material.Builder(ResourceLocation.fromNamespaceAndPath("gic", "stellar_superalloy"))
                .ingot().dust().color(0x7C6BFF).iconSet(MaterialIconSet.SHINY).buildAndRegister();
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
    }
}