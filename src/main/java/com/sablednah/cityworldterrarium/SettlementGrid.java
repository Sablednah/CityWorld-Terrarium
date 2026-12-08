package com.sablednah.cityworldterrarium;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * The world's settlements, from the jar: GHS-SMOD (1 km, World Mollweide) reduced to CityWorld's six classes and
 * packed by {@code scripts/pack_settlements.py} (the format is described there). Tiles are inflated when first read
 * and a bounded number kept; a lookup is a Mollweide projection and an array read.
 *
 * <p>Pure: the same latitude and longitude always answer the same class, on any thread — CityWorld plans every cell
 * from it more than once.
 */
final class SettlementGrid {

    private static final String RESOURCE = "/cityworld_terrarium/settlements.bin";
    /** World Mollweide (ESRI:54009) on a sphere of WGS 84's semi-major axis, as PROJ draws it. */
    private static final double R = 6378137.0;
    /** Tiles kept inflated (64 KB each). */
    private static final int KEEP = 256;

    private final int width, height, tile, tilesX, tilesY;
    private final double originX, originY, pixel;
    private final int[] offsets;
    private final byte[] body;
    private final ConcurrentHashMap<Integer, byte[]> inflated = new ConcurrentHashMap<>();

    private static volatile SettlementGrid loaded;

    /** The grid in the jar, read once. */
    static SettlementGrid get() {
        SettlementGrid grid = loaded;
        if (grid == null)
            synchronized (SettlementGrid.class) {
                grid = loaded;
                if (grid == null)
                    loaded = grid = read();
            }
        return grid;
    }

    private SettlementGrid(int width, int height, int tile, int tilesX, int tilesY, double originX, double originY,
            double pixel, int[] offsets, byte[] body) {
        this.width = width;
        this.height = height;
        this.tile = tile;
        this.tilesX = tilesX;
        this.tilesY = tilesY;
        this.originX = originX;
        this.originY = originY;
        this.pixel = pixel;
        this.offsets = offsets;
        this.body = body;
    }

    private static SettlementGrid read() {
        try (InputStream raw = SettlementGrid.class.getResourceAsStream(RESOURCE)) {
            if (raw == null)
                throw new IllegalStateException("missing " + RESOURCE);
            DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(raw));
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (magic[0] != 'C' || magic[1] != 'W' || magic[2] != 'S' || magic[3] != 'M')
                throw new IOException("not a settlements file");
            int version = in.readInt();
            if (version != 1)
                throw new IOException("settlements file version " + version);
            int width = in.readInt(), height = in.readInt(), tile = in.readInt(), tilesX = in.readInt(),
                    tilesY = in.readInt();
            double originX = in.readDouble(), originY = in.readDouble(), pixel = in.readDouble();
            int[] offsets = new int[tilesX * tilesY];
            for (int i = 0; i < offsets.length; i++)
                offsets[i] = in.readInt();
            byte[] body = new byte[in.readInt()];
            in.readFully(body);
            return new SettlementGrid(width, height, tile, tilesX, tilesY, originX, originY, pixel, offsets, body);
        } catch (IOException e) {
            throw new IllegalStateException("CityWorld: Terrarium could not read its settlement map", e);
        }
    }

    /** The class (0 none .. 5 city centre) at a latitude and longitude, in degrees. */
    int classAt(double latitude, double longitude) {
        if (!(Math.abs(latitude) <= 90) || !(Math.abs(longitude) <= 180))
            return 0;
        double phi = Math.toRadians(latitude), lambda = Math.toRadians(longitude);
        // Mollweide: 2t + sin 2t = pi sin phi, by Newton from t = phi
        double target = Math.PI * Math.sin(phi), t = phi;
        for (int i = 0; i < 12; i++) {
            double f = 2 * t + Math.sin(2 * t) - target, df = 2 + 2 * Math.cos(2 * t);
            if (Math.abs(df) < 1e-12)
                break;
            double next = t - f / df;
            if (Math.abs(next - t) < 1e-10) {
                t = next;
                break;
            }
            t = next;
        }
        double x = 2 * Math.sqrt(2) / Math.PI * R * lambda * Math.cos(t);
        double y = Math.sqrt(2) * R * Math.sin(t);
        int col = (int) Math.floor((x - originX) / pixel), row = (int) Math.floor((originY - y) / pixel);
        if (col < 0 || row < 0 || col >= width || row >= height)
            return 0;
        int index = (row / tile) * tilesX + col / tile;
        if (offsets[index] < 0)
            return 0;
        return tile(index)[(row % tile) * tile + col % tile];
    }

    private byte[] tile(int index) {
        byte[] known = inflated.get(index);
        if (known != null)
            return known;
        int at = offsets[index];
        int length = ((body[at] & 0xff) << 24) | ((body[at + 1] & 0xff) << 16) | ((body[at + 2] & 0xff) << 8)
                | (body[at + 3] & 0xff);
        byte[] out = new byte[tile * tile];
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(body, at + 4, length);
            int done = 0;
            while (done < out.length && !inflater.finished())
                done += inflater.inflate(out, done, out.length - done);
        } catch (DataFormatException e) {
            throw new IllegalStateException("CityWorld: Terrarium's settlement map is damaged (tile " + index + ")", e);
        } finally {
            inflater.end();
        }
        // a bounded cache: when full, drop everything (rare; a city cell reads a handful of tiles)
        if (inflated.size() >= KEEP)
            inflated.clear();
        byte[] raced = inflated.putIfAbsent(index, out);
        return raced != null ? raced : out;
    }

    /** How many tiles the map holds data for, for the startup line. */
    int storedTiles() {
        int n = 0;
        for (int o : offsets)
            if (o >= 0)
                n++;
        return n;
    }
}
