package com.almarel.orion.brush.data.capabilities;

/** Maximum hanging stem length in blocks; zero disables stems. */
public interface StemLengthable {
    int getStemLength();
    void setStemLength(int value);
}
