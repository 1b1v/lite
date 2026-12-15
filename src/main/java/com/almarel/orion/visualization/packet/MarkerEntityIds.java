package com.almarel.orion.visualization.packet;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/** No NMS allocation. Negative, non-reused IDs avoid vanilla positives and VirtualEntities' MAX_VALUE default. */
final class MarkerEntityIds {
    private final AtomicInteger next;
    MarkerEntityIds() { this(-ThreadLocalRandom.current().nextInt(1_000_000, 1_000_000_000)); }
    MarkerEntityIds(int first) {
        if (first >= 0 || first == Integer.MIN_VALUE) throw new IllegalArgumentException("Expected usable negative ID");
        next = new AtomicInteger(first);
    }
    int next() {
        return next.getAndUpdate(id -> {
            if (id == Integer.MIN_VALUE) throw new IllegalStateException("Marker entity ID space exhausted");
            return id - 1;
        });
    }
}
