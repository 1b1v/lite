package com.almarel.orion.framework.loader.packet;

import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.util.LogManager;
import net.kyori.adventure.text.ComponentLike;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/** PE 2.13's Bukkit logger bypasses JUL. Scope the adapter to our private instance's load, never global console logging. */
final class PacketEventsStartupLog {
    private PacketEventsStartupLog() {}

    static void load(PacketEventsAPI<?> api, String hostName, Logger owner) {
        run(api, api::getLogManager, quiet(api, api.getLogManager(), hostName), api::load, owner);
    }

    static LogManager quiet(PacketEventsAPI<?> api, LogManager delegate, String hostName) {
        return new LogManager(api) {
            @Override public void info(String message) {
                if (!"Loading packetevents...".equals(message)
                        && !("Loaded packetevents v" + PacketLibraryCatalog.PACKET_EVENTS_VERSION + " for " + hostName).equals(message)) {
                    delegate.info(message);
                }
            }
            @Override public void log(Level level, ComponentLike message, Throwable error) {
                delegate.log(level, message, error);
            }
        };
    }

    /** Version-pinned private field seam, verified before load. A cosmetic incompatibility must not disable markers. */
    static void run(Object instance, Supplier<LogManager> current, LogManager quiet, Runnable load, Logger owner) {
        LogManager original = current.get();
        Field field = null;
        boolean installed = false;
        try {
            field = instance.getClass().getDeclaredField("logManager");
            field.setAccessible(true);
            if (field.get(instance) != original) throw new IllegalStateException("Unexpected private PE logger layout");
            field.set(instance, quiet);
            installed = true;
            if (current.get() != quiet) throw new IllegalStateException("Private PE logger override not visible");
        } catch (ReflectiveOperationException | RuntimeException incompatible) {
            if (installed) restore(field, instance, original, owner);
            installed = false;
            owner.log(Level.FINE, "Private PE startup-log adapter unavailable; keeping original logging", incompatible);
        }
        try { load.run(); }
        finally { if (installed) restore(field, instance, original, owner); }
    }

    private static void restore(Field field, Object instance, LogManager original, Logger owner) {
        try { field.set(instance, original); }
        catch (IllegalAccessException | RuntimeException failure) {
            owner.log(Level.WARNING, "Could not restore private PE logger; diagnostics are still forwarded", failure);
        }
    }
}
