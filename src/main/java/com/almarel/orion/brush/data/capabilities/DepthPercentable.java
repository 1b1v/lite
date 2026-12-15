package com.almarel.orion.brush.data.capabilities;

/** Depth as a percentage of full width; independent of native FAWE radius. */
public interface DepthPercentable {
    double getDepthPercent();
    void setDepthPercent(double value);
    default double getDefaultDepthPercent() { return 40; }
}
