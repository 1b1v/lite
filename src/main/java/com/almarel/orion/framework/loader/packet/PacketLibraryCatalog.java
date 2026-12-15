package com.almarel.orion.framework.loader.packet;

import net.byteflux.libby.Library;
import java.net.URI;
import java.util.HexFormat;
import java.util.List;

/** Pinned release assets, not floating Maven transitives. Versions match pom.xml; hashes from release asset digests. */
public final class PacketLibraryCatalog {
    public static final String PACKET_EVENTS_VERSION = "2.13.0";
    public static final String VIRTUAL_ENTITIES_VERSION = "v0.9.0";
    // Bump cache namespace whenever relocation rules change: Libby reuses relocated output by path.
    public static final String CACHE_DIRECTORY = "lib/packets-v2";
    private PacketLibraryCatalog() { }

    public record Entry(Library library, URI source, String sha256) { }

    public static List<Entry> entries() {
        return List.of(
                entry("com.github.retrooper", "packetevents-spigot", PACKET_EVENTS_VERSION,
                        "https://github.com/retrooper/packetevents/releases/download/v2.13.0/packetevents-spigot-2.13.0.jar",
                        "6d9ece0d87ee727a79a20b7ffbd432021609c6f52bafcb654fc2d3e9b6f064c5"),
                entry("com.github.twme-ai", "VirtualEntities", VIRTUAL_ENTITIES_VERSION,
                        "https://github.com/twme-ai/VirtualEntities/releases/download/v0.9.0/VirtualEntities-0.9.0.jar",
                        "e3d154531fcc8c8b5430439125f1046a95c9cddeb8a933e66395ad49832d64ad"));
    }

    private static Entry entry(String group, String artifact, String version, String url, String sha256) {
        Library library = Library.builder().groupId(group).artifactId(artifact).version(version).url(url)
                .checksum(HexFormat.of().parseHex(sha256))
                // {} prevents Maven Shade from rewriting the SOURCE patterns in our own compiled catalog.
                // Same rules on BOTH JARs: VE must reference our private PE, never an installed plugin's API.
                .relocate("com{}github{}retrooper{}packetevents", "com{}almarel{}orion{}lib{}packetevents{}api")
                .relocate("io{}github{}retrooper{}packetevents", "com{}almarel{}orion{}lib{}packetevents{}platform")
                .relocate("io{}github{}twme{}virtualentities", "com{}almarel{}orion{}lib{}virtualentities")
                .build();
        return new Entry(library, URI.create(url), sha256);
    }
}
