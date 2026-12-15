package com.almarel.orion.mask;

import com.sk89q.worldedit.function.mask.AbstractMask;
import com.sk89q.worldedit.math.BlockVector3;

import java.util.BitSet;

public class RoadMask extends AbstractMask {

    private final BitSet edgeBitSet;
    private final int minX;
    private final int minY;
    private final int minZ;
    private final int sizeX;
    private final int sizeY;
    private final int sizeZ;

    public RoadMask(BitSet edgeBitSet, int minX, int minY, int minZ, int sizeX, int sizeY, int sizeZ) {
        this.edgeBitSet = edgeBitSet;
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
    }

    @Override
    public boolean test(BlockVector3 v) {
        int x = v.x();
        int y = v.y();
        int z = v.z();

        // Быстрая проверка выхода за пределы оригинального выделения
        if (x < minX || y < minY || z < minZ ||
                x >= minX + sizeX || y >= minY + sizeY || z >= minZ + sizeZ) {
            return false;
        }

        // 3D -> 1D маппинг
        int index = (x - minX) + (z - minZ) * sizeX + (y - minY) * sizeX * sizeZ;

        return edgeBitSet.get(index);
    }

    @Override
    public AbstractMask copy() {
        return this;
    }
}