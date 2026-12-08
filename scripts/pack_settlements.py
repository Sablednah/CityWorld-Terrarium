#!/usr/bin/env python3
"""Pack GHS-SMOD (the EU JRC's Degree of Urbanisation grid, 1 km, World Mollweide) into the add-on's settlements.bin.

    pack_settlements.py <GHS_SMOD_*_54009_1000_*.tif> <out settlements.bin>

Needs numpy and tifffile (+ imagecodecs for its LZW). Classes are reduced to the six CityWorld reads
(api.CitySettlements.Settlement): 0 none (10 water, 11/12 rural, nodata), 1 village (13 rural cluster), 2 suburb (21),
3 outskirts (22 semi-dense), 4 town (23 dense cluster), 5 city (30 urban centre).

Format (big-endian, read by SettlementGrid.java):
  "CWSM" magic, int version 1, int width, int height, int tile, int tilesX, int tilesY,
  double originX (metres, west edge), double originY (metres, north edge), double pixel (metres),
  then tilesX*tilesY ints: a tile's offset into the body, or -1 when it is all zero;
  then int bodyLength and the body: each stored tile is an int length + zlib of tile*tile bytes (row-major,
  past-the-edge pixels zero).
Data: GHSL, European Commission JRC, CC BY 4.0 (see README).
"""
import struct, sys, zlib
import numpy as np, tifffile

src, out = sys.argv[1], sys.argv[2]
with tifffile.TiffFile(src) as t:
    page = t.pages[0]
    scale = page.tags['ModelPixelScaleTag'].value
    tie = page.tags['ModelTiepointTag'].value
    a = page.asarray()
classes = {13: 1, 21: 2, 22: 3, 23: 4, 30: 5}
b = np.zeros(a.shape, np.uint8)
for k, v in classes.items():
    b[a == k] = v
h, w = b.shape
T = 256
tx, ty = -(-w // T), -(-h // T)
index, body = [], bytearray()
stored = 0
for j in range(ty):
    for i in range(tx):
        tile = np.zeros((T, T), np.uint8)
        part = b[j * T:(j + 1) * T, i * T:(i + 1) * T]
        tile[:part.shape[0], :part.shape[1]] = part
        if not tile.any():
            index.append(-1)
            continue
        z = zlib.compress(tile.tobytes(), 9)
        index.append(len(body))
        body += struct.pack('>i', len(z)) + z
        stored += 1
with open(out, 'wb') as f:
    f.write(b'CWSM')
    f.write(struct.pack('>iiiiii', 1, w, h, T, tx, ty))
    f.write(struct.pack('>ddd', tie[3], tie[4], scale[0]))
    f.write(struct.pack('>%di' % len(index), *index))
    f.write(struct.pack('>i', len(body)))
    f.write(body)
print(f'{w}x{h}, {tx}x{ty} tiles of {T}, {stored} stored, {len(body) / 1e6:.2f} MB body; origin {tie[3]},{tie[4]} pixel {scale[0]}')
