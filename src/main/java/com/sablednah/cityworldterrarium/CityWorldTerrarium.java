package com.sablednah.cityworldterrarium;

import java.util.List;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.daddychurchill.CityWorld.api.CitySettlements;
import me.daddychurchill.CityWorld.api.CustomizeRows;
import me.daddychurchill.CityWorld.api.LandPresets;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Component;

/**
 * CityWorld: Terrarium — CityWorld's vanilla-land cities on Terrarium Expanded's Earth at the real world's towns.
 * Three hooks, all CityWorld's public API: a settlement map ({@link EarthSettlements}, through
 * {@code api.CitySettlements}); rows on the Customize screen ({@code api.CustomizeRows}) that write the {@code cities},
 * {@code zoom} and {@code spawn} settings into the world it makes; and the Earth preset adjusted to those
 * ({@link EarthPreset}, through {@code api.LandPresets}).
 */
public final class CityWorldTerrarium implements ModInitializer {

    public static final String MOD_ID = "cityworld_terrarium";
    static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        CitySettlements.register(EarthSettlements::forLand);
        LandPresets.register(MOD_ID, EarthPreset::adjust);
        CustomizeRows.register(new CustomizeRows.Group(MOD_ID, Component.literal("Real-world places (Terrarium)"),
                List.of(new CustomizeRows.Row("cities", Component.literal("Real towns"), List.of(
                        new CustomizeRows.Choice(EarthSettlements.Pick.TOWNS.key(), Component.literal("Cities and towns")),
                        new CustomizeRows.Choice(EarthSettlements.Pick.VILLAGES.key(), Component.literal("Down to villages")),
                        new CustomizeRows.Choice(EarthSettlements.Pick.CITIES.key(), Component.literal("Big cities only")),
                        new CustomizeRows.Choice(EarthSettlements.Pick.OFF.key(), Component.literal("Off"))),
                        EarthSettlements.Pick.TOWNS.key(),
                        Component.literal("Terrarium Expanded's Earth on vanilla land: each city spacing's biggest real "
                                + "place becomes its city, sized by how far it spreads, with towers where the real "
                                + "city's centre is and houses in its suburbs. \"Cities and towns\": dense towns and "
                                + "up; \"Down to villages\": a village too, where a spacing has nothing bigger; "
                                + "\"Big cities only\": urban centres. Off: cities are placed as usual.")),
                        EarthPreset.zoomRow(), EarthPreset.spawnRow()),
                shown -> shown.vanillaLand() && shown.packPreset().startsWith("terrarium_expanded:")));
        LOGGER.info("CityWorld: Terrarium loaded");
    }
}
