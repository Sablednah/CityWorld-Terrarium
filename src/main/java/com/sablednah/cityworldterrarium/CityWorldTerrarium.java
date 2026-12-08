package com.sablednah.cityworldterrarium;

import java.util.List;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.daddychurchill.CityWorld.api.CitySettlements;
import me.daddychurchill.CityWorld.api.CustomizeRows;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.common.Mod;

/**
 * CityWorld: Terrarium — CityWorld's vanilla-land cities on Terrarium Expanded's Earth at the real world's towns.
 * Two hooks, both CityWorld's public API: a settlement map ({@link EarthSettlements}, through
 * {@code api.CitySettlements}) and a row on the Customize screen ({@code api.CustomizeRows}) that writes the
 * {@code cities} setting into the world it makes.
 */
@Mod(CityWorldTerrarium.MOD_ID)
public final class CityWorldTerrarium {

    public static final String MOD_ID = "cityworld_terrarium";
    static final Logger LOGGER = LogUtils.getLogger();

    public CityWorldTerrarium() {
        CitySettlements.register(EarthSettlements::forLand);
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
                                + "\"Big cities only\": urban centres. Off: cities are placed as usual."))),
                shown -> shown.vanillaLand() && shown.packPreset().startsWith("terrarium_expanded:")));
        LOGGER.info("CityWorld: Terrarium loaded");
    }
}
