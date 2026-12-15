package com.almarel.orion.mask;

import com.fastasyncworldedit.core.math.MutableBlockVector3;
import com.google.inject.Singleton;
import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;

import java.util.BitSet;

/**
 * Чистый вычислительный сервис для #road mask (SRP, выделен из RoadMaskParser):
 * строит BitSet границ (edge) внутренней маски относительно региона выделения.
 * Стейтлес, но управляется через DI (Singleton), а не static-утилита —
 * см. прецедент StairGeometryCalculator (пакет pattern.complex.stair),
 * единый стиль для вычислительных геометрических хелперов в проекте.
 *
 * Алгоритм в два прохода:
 * 1. Снимок региона в roadBitSet (3D) и columnBitSet (2D-проекция по XZ).
 * 2. Для каждого блока дороги проверяется, есть ли в радиусе R "пустая"
 *    колонна (вне маски или вне региона) — если да, блок считается кромкой.
 */
@Singleton
public class RoadMaskComputer {

    static final int MAX_RADIUS = 16;
    static final long MAX_VOLUME = 40_000_000L;

    RoadMask compute(Mask inner, Region region, int radius) throws InputParseException {
        BlockVector3 min = region.getMinimumPoint();
        BlockVector3 max = region.getMaximumPoint();

        int sizeX = max.x() - min.x() + 1;
        int sizeY = max.y() - min.y() + 1;
        int sizeZ = max.z() - min.z() + 1;
        int sizeXZ = sizeX * sizeZ;

        validateVolume((long) sizeX * sizeY * sizeZ, sizeXZ);

        int volume = sizeX * sizeY * sizeZ;
        BitSet roadBitSet = new BitSet(volume);
        BitSet columnBitSet = new BitSet(sizeXZ);
        snapshotRegion(inner, min, max, sizeX, sizeXZ, roadBitSet, columnBitSet);

        BitSet edgeBitSet = extractEdges(min, max, sizeX, radius, volume, roadBitSet, columnBitSet);

        return new RoadMask(edgeBitSet, min.x(), min.y(), min.z(), sizeX, sizeY, sizeZ);
    }

    private void validateVolume(long volume, long volumeXZ) throws InputParseException {
        if (volume > MAX_VOLUME) {
            throw new InputParseException("#road max selection volume is " + MAX_VOLUME + ". Yours is " + volume);
        }
        if (volumeXZ > MAX_VOLUME) {
            throw new InputParseException("#road XZ area too large for column pre-computation.");
        }
    }

    private void snapshotRegion(Mask inner, BlockVector3 min, BlockVector3 max,
                                int sizeX, int sizeXZ,
                                BitSet roadBitSet, BitSet columnBitSet) {
        MutableBlockVector3 mutable = new MutableBlockVector3();
        for (int y = min.y(); y <= max.y(); y++) {
            for (int z = min.z(); z <= max.z(); z++) {
                for (int x = min.x(); x <= max.x(); x++) {
                    if (inner.test(mutable.setComponents(x, y, z))) {
                        roadBitSet.set(index3D(x, y, z, min, sizeX, sizeXZ));
                        columnBitSet.set(index2D(x, z, min, sizeX));
                    }
                }
            }
        }
    }

    private BitSet extractEdges(BlockVector3 min, BlockVector3 max,
                                int sizeX, int radius, int volume,
                                BitSet roadBitSet, BitSet columnBitSet) {
        int sizeXZ = sizeX * (max.z() - min.z() + 1);
        BitSet edgeBitSet = new BitSet(volume);
        for (int y = min.y(); y <= max.y(); y++) {
            for (int z = min.z(); z <= max.z(); z++) {
                for (int x = min.x(); x <= max.x(); x++) {
                    int idx3D = index3D(x, y, z, min, sizeX, sizeXZ);
                    if (roadBitSet.get(idx3D) && isEdge(x, z, min, max, sizeX, radius, columnBitSet)) {
                        edgeBitSet.set(idx3D);
                    }
                }
            }
        }
        return edgeBitSet;
    }

    private boolean isEdge(int x, int z, BlockVector3 min, BlockVector3 max,
                           int sizeX, int radius, BitSet columnBitSet) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int nx = x + dx;
                int nz = z + dz;
                if (nx < min.x() || nx > max.x() || nz < min.z() || nz > max.z()) {
                    return true;
                }
                if (!columnBitSet.get(index2D(nx, nz, min, sizeX))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int index3D(int x, int y, int z, BlockVector3 min, int sizeX, int sizeXZ) {
        return (x - min.x()) + (z - min.z()) * sizeX + (y - min.y()) * sizeXZ;
    }

    private static int index2D(int x, int z, BlockVector3 min, int sizeX) {
        return (x - min.x()) + (z - min.z()) * sizeX;
    }
}