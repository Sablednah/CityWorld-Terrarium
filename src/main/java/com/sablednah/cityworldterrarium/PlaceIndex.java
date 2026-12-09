package com.sablednah.cityworldterrarium;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The world's named places, for naming CityWorld's cities after them: GeoNames' {@code cities1000} (every populated
 * place over 1,000 people; CC BY 4.0), packed by {@code scripts/pack_places.py} into {@code places.bin}. Loaded once,
 * on the first city named, and bucketed by whole degrees of latitude and longitude.
 */
final class PlaceIndex {

    private static final String RESOURCE = "/cityworld_terrarium/places.bin";
    private static volatile PlaceIndex loaded;

    /** Every place, by index: position in 1e-5 degrees, population, rank (2 a capital, 1 an admin seat, -1 a part of a
     *  place), name. */
    private final int[] lat, lon, population;
    private final byte[] rank;
    private final String[] name;
    /** Per one-degree cell ({@code (lat + 90) * 360 + lon + 180}), the indices of its places. */
    private final int[][] cells = new int[180 * 360][];

    static PlaceIndex get() {
        PlaceIndex local = loaded;
        if (local == null)
            synchronized (PlaceIndex.class) {
                local = loaded;
                if (local == null)
                    loaded = local = read();
            }
        return local;
    }

    private PlaceIndex(int count) {
        lat = new int[count];
        lon = new int[count];
        population = new int[count];
        rank = new byte[count];
        name = new String[count];
    }

    private static PlaceIndex read() {
        try (InputStream raw = PlaceIndex.class.getResourceAsStream(RESOURCE)) {
            if (raw == null)
                throw new IOException(RESOURCE + " is missing from the jar");
            DataInputStream in = new DataInputStream(new BufferedInputStream(raw, 1 << 16));
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!"CWPN".equals(new String(magic, StandardCharsets.US_ASCII)) || in.readInt() != 1)
                throw new IOException(RESOURCE + " is not a version 1 place list");
            int count = in.readInt();
            PlaceIndex index = new PlaceIndex(count);
            int[] perCell = new int[180 * 360];
            int[] cellOf = new int[count];
            for (int i = 0; i < count; i++) {
                index.lat[i] = in.readInt();
                index.lon[i] = in.readInt();
                index.population[i] = in.readInt();
                index.rank[i] = in.readByte();
                byte[] text = new byte[in.readUnsignedShort()];
                in.readFully(text);
                index.name[i] = new String(text, StandardCharsets.UTF_8);
                cellOf[i] = cell(index.lat[i] / 1e5, index.lon[i] / 1e5);
                perCell[cellOf[i]]++;
            }
            for (int c = 0; c < perCell.length; c++)
                if (perCell[c] > 0)
                    index.cells[c] = new int[perCell[c]];
            int[] filled = new int[perCell.length];
            for (int i = 0; i < count; i++)
                index.cells[cellOf[i]][filled[cellOf[i]]++] = i;
            CityWorldTerrarium.LOGGER.info("CityWorld: Terrarium: {} real places to name cities after", count);
            return index;
        } catch (IOException e) {
            CityWorldTerrarium.LOGGER.warn("CityWorld: Terrarium could not read its place names ({}); cities keep "
                    + "CityWorld's own names", e.toString());
            return new PlaceIndex(0);
        }
    }

    private static int cell(double latitude, double longitude) {
        int la = Math.max(0, Math.min(179, (int) Math.floor(latitude + 90)));
        int lo = Math.max(0, Math.min(359, (int) Math.floor(longitude + 180)));
        return la * 360 + lo;
    }

    /** Something that turns a place's latitude and longitude into world blocks ({x, z}). */
    interface Projection {
        double[] toBlock(double latitude, double longitude);
    }

    /** How much a place at these world blocks counts: its population is multiplied by it; 0 or less leaves it out. */
    interface Weight {
        double at(double x, double z);
    }

    /**
     * The name of the place that best stands for an area: the one whose population, times its {@link Weight}, is the
     * most (a capital or an administrative seat breaking a tie), or null for none. Only places within the given degrees are looked at;
     * {@code sections}: a part of a place (a neighbourhood) may answer, as for a district but never a city;
     * {@code except}: a name that may not (the city's own, for its districts); and where that place itself lies
     * inside, nothing answers: the city's own heart is called by the city's name.
     */
    String best(double latMin, double latMax, double lonMin, double lonMax, Projection projection, Weight weight,
            boolean sections, String except) {
        int best = -1;
        double bestScore = 0;
        for (int la = (int) Math.floor(latMin); la <= (int) Math.floor(latMax); la++)
            for (int lo = (int) Math.floor(lonMin); lo <= (int) Math.floor(lonMax); lo++) {
                if (la < -90 || la > 89 || lo < -180 || lo > 179)
                    continue;
                int[] here = cells[(la + 90) * 360 + lo + 180];
                if (here == null)
                    continue;
                for (int i : here) {
                    if (!sections && rank[i] < 0)
                        continue;
                    double[] at = projection.toBlock(lat[i] / 1e5, lon[i] / 1e5);
                    double w = weight.at(at[0], at[1]);
                    if (!(w > 0))
                        continue;
                    if (except != null && name[i].equalsIgnoreCase(except)) {
                        if (rank[i] >= 0)
                            return null; // the city itself stands here
                        continue;
                    }
                    double score = Math.max(1, population[i]) * w;
                    if (best < 0 || score > bestScore || score == bestScore && better(i, best)) {
                        best = i;
                        bestScore = score;
                    }
                }
            }
        return best < 0 ? null : name[best];
    }

    private boolean better(int a, int b) {
        if (rank[a] != rank[b])
            return rank[a] > rank[b];
        return name[a].compareTo(name[b]) < 0; // the same answer every run
    }
}
