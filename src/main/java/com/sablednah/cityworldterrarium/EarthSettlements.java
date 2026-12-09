package com.sablednah.cityworldterrarium;

import java.util.Locale;

import me.daddychurchill.CityWorld.api.CitySettlements;
import me.daddychurchill.CityWorld.api.CitySettlements.Settlement;
import net.minecraft.world.level.biome.BiomeSource;

/**
 * The settlement map for Terrarium Expanded's Earth: a block is turned into a latitude and longitude the way
 * Terrarium lays its Earth out (Web Mercator, one block a pixel at the world's zoom: {@code EarthProjection}), and
 * looked up in the GHS settlement grid ({@link SettlementGrid}). Read from the biome source by name, so no
 * compile-time dependency on Terrarium and any version of it whose Earth answers {@code zoom()} works.
 */
final class EarthSettlements implements CitySettlements.SettlementMap {

    static final String EARTH = "com.github.intplex.earth.biome.EcoregionBiomeSource";

    /** The {@code cities} setting: which places become a city of their own. */
    enum Pick {
        OFF(null), VILLAGES(Settlement.VILLAGE), TOWNS(Settlement.TOWN), CITIES(Settlement.CITY);

        final Settlement smallest;

        Pick(Settlement smallest) {
            this.smallest = smallest;
        }

        String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        /**
         * The setting's value. Absent (a world made without the Customize row: a server, a datapack) is TOWNS on a new
         * world and OFF on one made before this add-on could exist, whose cities would otherwise all move; unknown is
         * the same.
         */
        static Pick of(String value, boolean newWorld) {
            if (value != null)
                for (Pick p : values())
                    if (p.key().equals(value.trim().toLowerCase(Locale.ROOT)))
                        return p;
            return newWorld ? TOWNS : OFF;
        }
    }

    private static final Settlement[] LADDER = Settlement.values();

    private final SettlementGrid grid;
    private final double span, half;
    private final Settlement smallest;

    EarthSettlements(SettlementGrid grid, int zoom, Settlement smallest) {
        this.grid = grid;
        this.span = 256.0 * (1L << zoom);
        this.half = span / 2;
        this.smallest = smallest;
    }

    /** The map for a world's land, or null: not Terrarium's Earth, or the setting off. */
    static EarthSettlements forLand(CitySettlements.Land land) {
        BiomeSource source = land.biomes();
        if (source == null || !source.getClass().getName().equals(EARTH))
            return null;
        Pick pick = Pick.of(land.addon(CityWorldTerrarium.MOD_ID).get("cities"), land.isNew());
        if (pick == Pick.OFF)
            return null;
        int zoom;
        try {
            zoom = (Integer) source.getClass().getMethod("zoom").invoke(source);
        } catch (ReflectiveOperationException | RuntimeException e) {
            CityWorldTerrarium.LOGGER.warn("CityWorld: Terrarium could not read the Earth's zoom ({}); cities are rolled "
                    + "as usual", e.toString());
            return null;
        }
        if (zoom < 0 || zoom > 20)
            return null;
        EarthSettlements map = new EarthSettlements(SettlementGrid.get(), zoom, pick.smallest);
        CityWorldTerrarium.LOGGER.info("CityWorld: Terrarium: cities follow the real world's settlements on this Earth "
                + "(zoom {}, {} and bigger are cities; {} map tiles)", zoom, pick.key(), map.grid.storedTiles());
        map.checkAgainstTerrarium(source, zoom);
        return map;
    }

    @Override
    public Settlement at(int blockX, int blockZ) {
        double px = blockX + 0.5 + half, py = blockZ + 0.5 + half;
        if (px < 0 || py < 0 || px >= span || py >= span)
            return Settlement.NONE;
        double longitude = px / span * 360.0 - 180.0;
        double latitude = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * py / span))));
        int found = grid.classAt(latitude, longitude);
        return found > 0 && found < LADDER.length ? LADDER[found] : Settlement.NONE;
    }

    /** A city's radius for its name, at the least: a one-district city at a low zoom still finds its town. */
    private static final int NAME_REACH_MIN = 48;

    /**
     * The real place a city is named after: of the places within twice the city's radius of its centre (GeoNames,
     * {@link PlaceIndex}), the one whose population counts most, a place counting less the farther out it is
     * (population / (1 + (distance / radius)^2)): London's city is London and not Westminster, and a town whose
     * listed point is off the densest ground CityWorld centred it on still names it (Gainsborough, 83 blocks out at
     * zoom 12, read "Canal Street" when only the radius was searched).
     */
    @Override
    public String placeName(int centreX, int centreZ, int radius) {
        double r = Math.max(NAME_REACH_MIN, radius), reach = 2 * r;
        double[] a = toGeo(centreX - reach, centreZ - reach), b = toGeo(centreX + reach, centreZ + reach);
        if (a == null || b == null)
            return null;
        return PlaceIndex.get().best(Math.min(a[0], b[0]), Math.max(a[0], b[0]), Math.min(a[1], b[1]),
                Math.max(a[1], b[1]), this::toBlock, (x, z) -> {
                    double d2 = ((x - centreX) * (x - centreX) + (z - centreZ) * (z - centreZ)) / (r * r);
                    return d2 > 4 ? 0 : 1 / (1 + d2);
                }, false, null);
    }

    /**
     * A district's real name: the most populous place whose point lies in its square, neighbourhoods included
     * (Brent, Salford), but not its city's own name; the square the city's own place lies in keeps the city's
     * name (null). Each place lies in one square, so names one district.
     */
    @Override
    public String districtName(int minX, int minZ, int maxX, int maxZ, String city) {
        double[] a = toGeo(minX, minZ), b = toGeo(maxX + 1, maxZ + 1);
        if (a == null || b == null)
            return null;
        return PlaceIndex.get().best(Math.min(a[0], b[0]), Math.max(a[0], b[0]), Math.min(a[1], b[1]),
                Math.max(a[1], b[1]), this::toBlock,
                (x, z) -> x >= minX && x < maxX + 1 && z >= minZ && z < maxZ + 1 ? 1 : 0, true, city);
    }

    /** A block's latitude and longitude, or null off the map (clamped to it near the edge). */
    private double[] toGeo(double blockX, double blockZ) {
        double px = Math.max(0, Math.min(span - 1, blockX + half)), py = Math.max(0, Math.min(span - 1, blockZ + half));
        return new double[] { Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * py / span)))),
                px / span * 360.0 - 180.0 };
    }

    /** Where a latitude and longitude fall in the world, in blocks ({x, z}). */
    private double[] toBlock(double latitude, double longitude) {
        double x = (longitude + 180.0) / 360.0 * span - half;
        double phi = Math.toRadians(Math.max(-85.05, Math.min(85.05, latitude)));
        double z = (0.5 - Math.log(Math.tan(Math.PI / 4 + phi / 2)) / (2 * Math.PI)) * span - half;
        return new double[] { x, z };
    }

    @Override
    public Settlement smallestCity() {
        return smallest;
    }

    /** The data's 1 km pixel in blocks, at the equator (zoom 8: under 2 blocks; zoom 12: 26). */
    @Override
    public int resolution() {
        return Math.max(1, (int) Math.round(span * 1000.0 / 40_075_017.0));
    }

    /**
     * Once per world: our projection against Terrarium's own ({@code EarthGenConfig.blockToGeo}), so a version that
     * lays its Earth out differently says so in the log instead of putting every city in the wrong place.
     */
    private void checkAgainstTerrarium(BiomeSource source, int zoom) {
        try {
            Class<?> config = Class.forName("com.github.intplex.earth.EarthGenConfig", true, source.getClass().getClassLoader());
            var toGeo = config.getMethod("blockToGeo", int.class, int.class, int.class);
            int[][] probes = { { 0, 0 }, { 6034, -81 }, { -20000, 15000 } };
            double worst = 0;
            for (int[] p : probes) {
                Object found = ((java.util.Optional<?>) toGeo.invoke(null, p[0], p[1], zoom)).orElse(null);
                if (found == null)
                    continue;
                double lat = (Double) found.getClass().getMethod("latitude").invoke(found);
                double lon = (Double) found.getClass().getMethod("longitude").invoke(found);
                double px = p[0] + half, py = p[1] + half;
                double ourLon = px / span * 360.0 - 180.0;
                double ourLat = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * py / span))));
                worst = Math.max(worst, Math.max(Math.abs(lat - ourLat), Math.abs(lon - ourLon)));
            }
            if (worst > 0.01)
                CityWorldTerrarium.LOGGER.warn("CityWorld: Terrarium: this Terrarium lays its Earth out differently "
                        + "(off by up to {} degrees): cities may not sit on their towns", worst);
        } catch (ReflectiveOperationException | RuntimeException e) {
            CityWorldTerrarium.LOGGER.debug("CityWorld: Terrarium: no projection check ({})", e.toString());
        }
    }
}
