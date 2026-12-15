package com.almarel.orion.framework.loader.packet;

import com.almarel.orion.framework.loader.VerifiedLibraryDownloader;
import net.byteflux.libby.LibraryManager;
import net.byteflux.libby.relocation.RelocationHelper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Arrays;
import java.util.zip.ZipInputStream;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

/** Verified originals stay untouched. Normalize identical duplicate ZIP entries before Libby's strict relocator. */
public final class PacketLibraryInstaller {
    private PacketLibraryInstaller() { }

    public static void install(LibraryManager manager, Path directory) throws IOException {
        var entries = PacketLibraryCatalog.entries();
        var downloader = new VerifiedLibraryDownloader();
        for (var entry : entries) {
            if (downloader.prepare(directory.resolve(entry.library().getPath()), entry.source(), entry.sha256())) {
                Files.deleteIfExists(directory.resolve(entry.library().getRelocatedPath()));
            }
        }
        RelocationHelper relocator = null;
        for (var entry : entries) {
            Path target = directory.resolve(entry.library().getRelocatedPath());
            if (!Files.isRegularFile(target)) {
                Path normalized = target.resolveSibling(target.getFileName() + ".normalized.tmp");
                Path relocated = target.resolveSibling(target.getFileName() + ".tmp");
                try {
                    normalize(directory.resolve(entry.library().getPath()), normalized);
                    if (relocator == null) relocator = new RelocationHelper(manager);
                    relocator.relocate(normalized, relocated, entry.library().getRelocations());
                    Files.move(relocated, target, StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(normalized);
                    Files.deleteIfExists(relocated);
                }
            }
        }
        // Both artifacts are verified/processed before either is exposed to the host classloader.
        for (var entry : entries) manager.loadLibrary(entry.library());
    }

    static void normalize(Path original, Path output) throws IOException {
        // PE 2.13 release includes identical repeated serializer classes. Never silently pick differing definitions.
        var seen = new HashMap<String, byte[]>();
        try (var jar = new ZipInputStream(Files.newInputStream(original));
             var out = new JarOutputStream(Files.newOutputStream(output))) {
            java.util.zip.ZipEntry entry;
            while ((entry = jar.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                byte[] content = jar.readAllBytes();
                byte[] previous = seen.putIfAbsent(entry.getName(), content);
                if (previous != null) {
                    if (!Arrays.equals(previous, content)) throw new IOException("Conflicting duplicate ZIP entry: " + entry.getName());
                    continue;
                }
                var copy = new JarEntry(entry.getName());
                copy.setTime(entry.getTime());
                out.putNextEntry(copy);
                out.write(content);
                out.closeEntry();
            }
        }
    }
}
