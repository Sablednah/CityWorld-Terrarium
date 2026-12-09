package com.sablednah.cityworldterrarium;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import me.daddychurchill.CityWorld.api.CustomizeRows;
import net.minecraft.network.chat.Component;

/**
 * Terrarium Expanded's own settings for a CityWorld world on its Earth: the zoom (how many metres a block is) and where
 * players spawn. Terrarium offers both on its own Customize screen, which a CityWorld world never opens (it borrows the
 * Earth preset as it ships, at zoom 8); these rows put them on CityWorld's, and {@link #adjust} writes them into the
 * borrowed preset's biome source ({@code api.LandPresets}). A world without the keys keeps the preset as it is.
 */
final class EarthPreset {

    private EarthPreset() {
    }

    static final String ZOOM = "zoom", SPAWN = "spawn";
    /** The key that leaves the preset's own value. */
    static final String PRESET = "preset";
    /** Terrarium's range ({@code EarthGenConfig.MIN_ZOOM..MAX_ZOOM}), and the zoom a new world starts at here. */
    static final int MIN_ZOOM = 8, MAX_ZOOM = 12, NEW_WORLD_ZOOM = 10;
    private static final String EARTH_SOURCE = "terrarium_expanded:ecoregion_tiles";
    private static final double EQUATOR_METRES = 40_075_017.0;

    /** A spawn point: the settings key, its name on the button, and where it is. */
    record Place(String key, String name, double latitude, double longitude) {
    }

    /** Somewhere a player might like to start; each is a big city, so each is a CityWorld city on "Real towns". */
    static final List<Place> PLACES = List.of(
            new Place("london", "London", 51.5074, -0.1278),
            new Place("new_york", "New York", 40.7128, -74.0060),
            new Place("tokyo", "Tokyo", 35.6762, 139.6503),
            new Place("paris", "Paris", 48.8566, 2.3522),
            new Place("berlin", "Berlin", 52.5200, 13.4050),
            new Place("moscow", "Moscow", 55.7558, 37.6173),
            new Place("cairo", "Cairo", 30.0444, 31.2357),
            new Place("cape_town", "Cape Town", -33.9249, 18.4241),
            new Place("sydney", "Sydney", -33.8688, 151.2093),
            new Place("rio", "Rio de Janeiro", -22.9068, -43.1729),
            new Place("san_francisco", "San Francisco", 37.7749, -122.4194),
            new Place("mumbai", "Mumbai", 19.0760, 72.8777),
            new Place("singapore", "Singapore", 1.3521, 103.8198));

    static CustomizeRows.Row zoomRow() {
        List<CustomizeRows.Choice> choices = new ArrayList<>();
        for (int zoom = MIN_ZOOM; zoom <= MAX_ZOOM; zoom++)
            choices.add(new CustomizeRows.Choice(Integer.toString(zoom),
                    Component.literal(zoom + " (" + Math.round(metresPerBlock(zoom)) + " m)")));
        return new CustomizeRows.Row(ZOOM, Component.literal("Zoom"), choices, Integer.toString(NEW_WORLD_ZOOM),
                Component.literal("Terrarium's zoom: how much of the real world a block is, at the equator (less "
                        + "toward the poles). 8 is Terrarium's own default, where a real city is a few dozen blocks "
                        + "across and most become a one-district CityWorld city; at 10 a big city spreads over "
                        + "several districts, and more of each country's towns get a city of their own. Above 8 "
                        + "Terrarium downloads its map tiles as you explore, so new land is slower to appear."));
    }

    static CustomizeRows.Row spawnRow() {
        List<CustomizeRows.Choice> choices = new ArrayList<>();
        choices.add(new CustomizeRows.Choice(PRESET, Component.literal("Terrarium's")));
        for (Place place : PLACES)
            choices.add(new CustomizeRows.Choice(place.key(), Component.literal(place.name())));
        return new CustomizeRows.Row(SPAWN, Component.literal("Spawn"), choices, PRESET,
                Component.literal("Where a new world's players arrive. \"Terrarium's\" is its own spawn point, on the "
                        + "shore of Lake Victoria in Uganda."));
    }

    /** One block's width at the equator, in metres, at a zoom. */
    static double metresPerBlock(int zoom) {
        return EQUATOR_METRES / (256.0 * (1 << zoom));
    }

    /** The {@code api.LandPresets} adjuster: the rows' values into the Earth preset's biome source. */
    static boolean adjust(String presetId, JsonObject generator, Map<String, String> settings) {
        if (settings.isEmpty() || !(generator.get("biome_source") instanceof JsonObject source))
            return false;
        JsonElement type = source.get("type");
        if (type == null || !EARTH_SOURCE.equals(type.getAsString()))
            return false;
        boolean changed = false;
        String zoom = settings.get(ZOOM);
        if (zoom != null && !zoom.equals(PRESET)) {
            try {
                int z = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, Integer.parseInt(zoom.trim())));
                source.addProperty("zoom", z);
                changed = true;
            } catch (NumberFormatException e) {
                CityWorldTerrarium.LOGGER.warn("CityWorld: Terrarium: zoom {} is not a number; keeping the preset's", zoom);
            }
        }
        String spawn = settings.get(SPAWN);
        if (spawn != null && !spawn.equals(PRESET)) {
            String key = spawn.trim().toLowerCase(Locale.ROOT);
            Place place = PLACES.stream().filter(p -> p.key().equals(key)).findFirst().orElse(null);
            if (place != null) {
                source.addProperty("spawn_latitude", place.latitude());
                source.addProperty("spawn_longitude", place.longitude());
                changed = true;
            } else
                CityWorldTerrarium.LOGGER.warn("CityWorld: Terrarium: no spawn place called {}; keeping the preset's", spawn);
        }
        return changed;
    }
}
