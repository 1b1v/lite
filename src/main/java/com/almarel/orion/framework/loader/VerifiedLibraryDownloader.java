package com.almarel.orion.framework.loader;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Verified original-JAR cache before Libby relocation/loading. No class loading or dependency resolution here. */
public final class VerifiedLibraryDownloader {
    @FunctionalInterface public interface Source { InputStream open(URI uri) throws IOException; }
    private final Source source;

    public VerifiedLibraryDownloader() { this(VerifiedLibraryDownloader::openHttps); }
    public VerifiedLibraryDownloader(Source source) { this.source = source; }

    /** Returns false for a verified cache hit, true if downloaded/repaired. Never publishes an unverified JAR. */
    public boolean prepare(Path target, URI uri, String sha256) throws IOException {
        byte[] expected = HexFormat.of().parseHex(sha256);
        if (expected.length != 32) throw new IllegalArgumentException("Expected SHA-256");
        if (Files.isRegularFile(target) && valid(target, expected)) return false;
        Path parent = target.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Files.deleteIfExists(target);
        // A fixed sibling can still exist on Windows; never delete/recreate a shared temporary name.
        Path temporary = Files.createTempFile(parent, target.getFileName() + ".download-", ".tmp");
        try {
            try (InputStream input = source.open(uri);
                 var output = Files.newOutputStream(temporary, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                input.transferTo(output);
            }
            if (!valid(temporary, expected)) throw new IOException("SHA-256 mismatch for " + target.getFileName());
            try { Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException | RuntimeException | Error failure) {
            try { Files.deleteIfExists(temporary); }
            catch (IOException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    private static boolean valid(Path path, byte[] expected) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream input = Files.newInputStream(path)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
            }
            return MessageDigest.isEqual(expected, digest.digest());
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 unavailable", e); }
    }

    private static InputStream openHttps(URI uri) throws IOException {
        if (!"https".equals(uri.getScheme())) throw new IOException("Runtime libraries require HTTPS");
        var connection = uri.toURL().openConnection();
        connection.setConnectTimeout(30_000);
        connection.setReadTimeout(60_000);
        connection.setRequestProperty("User-Agent", "1b1v-DependencyManager");
        return connection.getInputStream();
    }
}
