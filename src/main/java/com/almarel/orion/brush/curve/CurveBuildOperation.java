package com.almarel.orion.brush.curve;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalSession;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Callable;

/** Single owner of FAWE resources, independent of Bukkit completion delivery. */
final class CurveBuildOperation {
    record Result(int count, Throwable failure, boolean cancelled) {}
    private final EditSession session;
    private final LocalSession local;
    private final AtomicBoolean claimed = new AtomicBoolean();
    private final CompletableFuture<Result> finished = new CompletableFuture<>();

    CurveBuildOperation(EditSession session, LocalSession local) {
        this.session = session; this.local = local;
    }
    CompletableFuture<Result> finished() { return finished; }

    void run(Callable<Integer> generate) {
        if (!claimed.compareAndSet(false, true)) return;
        int count = 0;
        Throwable failure = null;
        try { count = generate.call(); }
        catch (Throwable error) { failure = error; }
        // FAWE 2.16.0 permits worker-side history/close (LocalSession's historyWriteLock).
        // Keep each cleanup independent: a failed flush/remember must not skip close.
        try { session.flushQueue(); }
        catch (Throwable error) { failure = combine(failure, error); }
        try { local.remember(session); }
        catch (Throwable error) { failure = combine(failure, error); }
        try { session.close(); }
        catch (Throwable error) { failure = combine(failure, error); }
        finished.complete(new Result(count, failure, false));
    }

    /** Only wins before the worker owns the session; never close underneath a running generator. */
    void cancelBeforeStart(Throwable reason) {
        if (!claimed.compareAndSet(false, true)) return;
        Throwable failure = reason;
        try { session.close(); }
        catch (Throwable error) { failure = combine(failure, error); }
        finished.complete(new Result(0, failure, true));
    }

    private static Throwable combine(Throwable first, Throwable next) {
        if (first == null) return next;
        if (first != next) first.addSuppressed(next);
        return first;
    }
}
