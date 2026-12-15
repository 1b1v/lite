package com.almarel.orion.voxel;

import java.util.BitSet;

/**
 * Compact occupancy grid shared by surface-sensitive voxel algorithms.
 *
 * <p>The storage layout matches the existing smooth and grass fields:
 * {@code x + z * width + y * width * length}. One bit represents one solid voxel;
 * exposed faces are computed from that mask without allocating per-voxel objects.
 * Coordinates outside the grid are treated as air.</p>
 */
public final class VoxelSurfaceGrid {

    public static final int FACE_NEG_X = 1;
    public static final int FACE_POS_X = 1 << 1;
    public static final int FACE_NEG_Y = 1 << 2;
    public static final int FACE_POS_Y = 1 << 3;
    public static final int FACE_NEG_Z = 1 << 4;
    public static final int FACE_POS_Z = 1 << 5;

    private final int minX;
    private final int minY;
    private final int minZ;
    private final int width;
    private final int height;
    private final int length;
    private final int sliceSize;
    private final int volume;
    private final BitSet solid;
    private BitSet surface;

    public VoxelSurfaceGrid(int minX, int minY, int minZ, int width, int height, int length) {
        this(minX, minY, minZ, width, height, length, new BitSet(checkedVolume(width, height, length)));
    }

    private VoxelSurfaceGrid(int minX, int minY, int minZ,
                             int width, int height, int length, BitSet solid) {
        this.volume = checkedVolume(width, height, length);
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.width = width;
        this.height = height;
        this.length = length;
        this.sliceSize = width * length;
        this.solid = solid;
    }

    public static VoxelSurfaceGrid empty() {
        return new VoxelSurfaceGrid(0, 0, 0, 0, 0, 0);
    }

    private static int checkedVolume(int width, int height, int length) {
        if (width < 0 || height < 0 || length < 0) {
            throw new IllegalArgumentException("Voxel grid dimensions cannot be negative.");
        }
        long sliceSize = (long) width * length;
        if (sliceSize > Integer.MAX_VALUE
                || (height > 0 && sliceSize > Integer.MAX_VALUE / (long) height)) {
            throw new IllegalArgumentException("Voxel grid exceeds the maximum BitSet index.");
        }
        return (int) (sliceSize * height);
    }

    public void setSolid(int x, int y, int z, boolean isSolid) {
        int index = indexOf(x, y, z);
        if (index >= 0) {
            setSolidAtIndex(index, isSolid);
        }
    }

    public void setSolidAtIndex(int index, boolean isSolid) {
        if (index < 0 || index >= volume) {
            throw new IndexOutOfBoundsException("Voxel index outside grid: " + index);
        }
        solid.set(index, isSolid);
        if (surface != null) {
            surface = null;
        }
    }

    public boolean isSolid(int x, int y, int z) {
        int index = indexOf(x, y, z);
        return index >= 0 && solid.get(index);
    }

    /** The caller must pass an index in {@code [0, volume)}. */
    public boolean isSolidAtIndex(int index) {
        return solid.get(index);
    }

    public int exposedFaces(int x, int y, int z) {
        return exposedFacesAtIndex(indexOf(x, y, z));
    }

    public int exposedFacesAtIndex(int index) {
        if (index < 0 || index >= volume || !solid.get(index)) {
            return 0;
        }

        int localY = index / sliceSize;
        int rowIndex = index - localY * sliceSize;
        int localZ = rowIndex / width;
        int localX = rowIndex - localZ * width;
        int faces = 0;

        if (localX == 0 || !solid.get(index - 1)) faces |= FACE_NEG_X;
        if (localX == width - 1 || !solid.get(index + 1)) faces |= FACE_POS_X;
        if (localY == 0 || !solid.get(index - sliceSize)) faces |= FACE_NEG_Y;
        if (localY == height - 1 || !solid.get(index + sliceSize)) faces |= FACE_POS_Y;
        if (localZ == 0 || !solid.get(index - width)) faces |= FACE_NEG_Z;
        if (localZ == length - 1 || !solid.get(index + width)) faces |= FACE_POS_Z;
        return faces;
    }

    public int countAirContacts(int x, int y, int z) {
        return Integer.bitCount(exposedFaces(x, y, z));
    }

    /** Counts air neighbors that are inside this grid; positions outside it are not air. */
    public int countAirContactsWithinBounds(int x, int y, int z) {
        int index = indexOf(x, y, z);
        if (index < 0) {
            return 0;
        }
        int localY = index / sliceSize;
        int rowIndex = index - localY * sliceSize;
        int localZ = rowIndex / width;
        int localX = rowIndex - localZ * width;
        int contacts = 0;
        if (localX > 0 && !solid.get(index - 1)) contacts++;
        if (localX < width - 1 && !solid.get(index + 1)) contacts++;
        if (localY > 0 && !solid.get(index - sliceSize)) contacts++;
        if (localY < height - 1 && !solid.get(index + sliceSize)) contacts++;
        if (localZ > 0 && !solid.get(index - width)) contacts++;
        if (localZ < length - 1 && !solid.get(index + width)) contacts++;
        return contacts;
    }

    public int volume() {
        return volume;
    }

    /** Builds a compact index of solid voxels with at least one exposed face. */
    public void buildSurfaceIndex() {
        BitSet exposed = new BitSet(volume);
        for (int index = solid.nextSetBit(0); index >= 0 && index < volume;
             index = solid.nextSetBit(index + 1)) {
            if (exposedFacesAtIndex(index) != 0) {
                exposed.set(index);
            }
        }
        this.surface = exposed;
    }

    public int nextSurfaceIndex(int fromInclusive) {
        if (surface == null) {
            throw new IllegalStateException("Build the surface index before iterating surface voxels.");
        }
        int index = surface.nextSetBit(Math.max(0, fromInclusive));
        return index >= volume ? -1 : index;
    }

    public int worldXAtIndex(int index) {
        return minX + localXAtIndex(index);
    }

    public int worldYAtIndex(int index) {
        return minY + localYAtIndex(index);
    }

    public int worldZAtIndex(int index) {
        return minZ + localZAtIndex(index);
    }

    private int localXAtIndex(int index) {
        int rowIndex = index - (index / sliceSize) * sliceSize;
        return rowIndex % width;
    }

    private int localYAtIndex(int index) {
        return index / sliceSize;
    }

    private int localZAtIndex(int index) {
        int rowIndex = index - (index / sliceSize) * sliceSize;
        return rowIndex / width;
    }

    private int indexOf(int x, int y, int z) {
        long localX = (long) x - minX;
        long localY = (long) y - minY;
        long localZ = (long) z - minZ;
        if (localX < 0 || localX >= width || localY < 0 || localY >= height
                || localZ < 0 || localZ >= length) {
            return -1;
        }
        return (int) (localX + localZ * width + localY * sliceSize);
    }
}
