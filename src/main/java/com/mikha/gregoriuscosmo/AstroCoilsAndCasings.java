package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.material.material.Material;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.block.CoilBlock;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class AstroCoilsAndCasings {

    public enum AstroCoilTier implements StringRepresentable, ICoilType {
        STELLAR_SUPERALLOY("stellar_superalloy", 12600, 16, 8, 9, () -> AstroMaterials.STELLAR_SUPERALLOY, ResourceLocation.fromNamespaceAndPath("gic", "block/coil_stellar_superalloy")),
        GRAVITON_TITANIUM("graviton_titanium", 14400, 32, 16, 10, () -> AstroMaterials.GRAVITON_TITANIUM, ResourceLocation.fromNamespaceAndPath("gic", "block/coil_graviton_titanium")),
        AETHER_QUARK("aether_quark", 16200, 64, 32, 11, () -> AstroMaterials.AETHER_QUARK_MATRIX, ResourceLocation.fromNamespaceAndPath("gic", "block/coil_aether_quark")),
        COSMIC_INFINITY("cosmic_infinity", 18000, 128, 64, 12, () -> AstroMaterials.COSMIC_INFINITY_ALLOY, ResourceLocation.fromNamespaceAndPath("gic", "block/coil_cosmic_infinity"));

        private final String name;
        private final int coilTemperature;
        private final int level;
        private final int energyDiscount;
        private final int tier;
        private final Supplier<Material> material;
        private final ResourceLocation texture;

        AstroCoilTier(String name, int coilTemperature, int level, int energyDiscount, int tier, Supplier<Material> material, ResourceLocation texture) {
            this.name = name;
            this.coilTemperature = coilTemperature;
            this.level = level;
            this.energyDiscount = energyDiscount;
            this.tier = tier;
            this.material = material;
            this.texture = texture;
        }

        @Override public @NotNull String getSerializedName() { return name; }
        @Override public String getName() { return name; }
        @Override public int getCoilTemperature() { return coilTemperature; }
        @Override public int getLevel() { return level; }
        @Override public int getEnergyDiscount() { return energyDiscount; }
        @Override public int getTier() { return tier; }
        @Override public Material getMaterial() { return material.get(); }
        @Override public ResourceLocation getTexture() { return texture; }
    }

    public static BlockEntry<CoilBlock> COIL_STELLAR_SUPERALLOY;
    public static BlockEntry<CoilBlock> COIL_GRAVITON_TITANIUM;
    public static BlockEntry<CoilBlock> COIL_AETHER_QUARK;
    public static BlockEntry<CoilBlock> COIL_COSMIC_INFINITY;

    public static BlockEntry<Block> CASING_ORBITAL_TRUSS;
    public static BlockEntry<Block> CASING_ASTRO_THERMAL;
    public static BlockEntry<Block> CASING_QUANTUM_LITHOGRAPHY;
    public static BlockEntry<Block> CASING_STELLAR_CONTAINMENT;
    public static BlockEntry<Block> CASING_GRAVITON_FIELD;
    public static BlockEntry<Block> CASING_DIMENSIONAL_RIFT;
    public static BlockEntry<Block> CASING_GRAVIMETRIC_QUASAR;
    public static BlockEntry<Block> CASING_INFINITY_SINGULARITY;

    private static BlockEntry<CoilBlock> regCoil(GTRegistrate reg, String id, String lang, AstroCoilTier tier) {
        BlockEntry<CoilBlock> entry = reg.block(id, p -> new CoilBlock(p, tier))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.strength(6.0f, 12.0f).sound(SoundType.METAL).requiresCorrectToolForDrops())
                .lang(lang)
                .item(BlockItem::new)
                .build()
                .register();
        GTCEuAPI.HEATING_COILS.put(tier, entry);
        return entry;
    }

    private static BlockEntry<Block> regCasing(GTRegistrate reg, String id, String lang) {
        return reg.block(id, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.strength(8.0f, 20.0f).sound(SoundType.METAL).requiresCorrectToolForDrops())
                .lang(lang)
                .item(BlockItem::new)
                .build()
                .register();
    }

    private static boolean initialized = false;
    public static void registerAll(GTRegistrate reg) {
        if (initialized) return;
        initialized = true;
        COIL_STELLAR_SUPERALLOY = regCoil(reg, "coil_stellar_superalloy", "Stellar Superalloy Coil Block (12,600K)", AstroCoilTier.STELLAR_SUPERALLOY);
        COIL_GRAVITON_TITANIUM = regCoil(reg, "coil_graviton_titanium", "Graviton-Titanium Coil Block (14,400K)", AstroCoilTier.GRAVITON_TITANIUM);
        COIL_AETHER_QUARK = regCoil(reg, "coil_aether_quark", "Aether-Quark Coil Block (16,200K)", AstroCoilTier.AETHER_QUARK);
        COIL_COSMIC_INFINITY = regCoil(reg, "coil_cosmic_infinity", "Cosmic Infinity Coil Block (18,000K)", AstroCoilTier.COSMIC_INFINITY);

        CASING_ORBITAL_TRUSS = regCasing(reg, "casing_orbital_truss", "Orbital Truss Casing (HV-EV)");
        CASING_ASTRO_THERMAL = regCasing(reg, "casing_astro_thermal", "Astro-Thermal Containment Casing (IV-LuV)");
        CASING_QUANTUM_LITHOGRAPHY = regCasing(reg, "casing_quantum_lithography", "Quantum Lithography Casing (ZPM-UV)");
        CASING_STELLAR_CONTAINMENT = regCasing(reg, "casing_stellar_containment", "Stellar Containment Machine Casing (UEV)");
        CASING_GRAVITON_FIELD = regCasing(reg, "casing_graviton_field", "Graviton Field Machine Casing (UIV)");
        CASING_DIMENSIONAL_RIFT = regCasing(reg, "casing_dimensional_rift", "Dimensional Rift Machine Casing (UXV)");
        CASING_GRAVIMETRIC_QUASAR = regCasing(reg, "casing_gravimetric_quasar", "Gravimetric Quasar Casing (UXV-OpV)");
        CASING_INFINITY_SINGULARITY = regCasing(reg, "casing_infinity_singularity", "Infinity Singularity Machine Casing (OpV)");
    }
}