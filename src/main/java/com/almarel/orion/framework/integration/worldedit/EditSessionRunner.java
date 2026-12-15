package com.almarel.orion.framework.integration.worldedit;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;

@Singleton
public class EditSessionRunner {

    private final WorldEdit worldEdit;

    @Inject
    public EditSessionRunner(WorldEdit worldEdit) {
        this.worldEdit = worldEdit;
    }

    public <T> T withEditSession(LocalSession session, com.sk89q.worldedit.entity.Player wePlayer, EditTask<T> task) throws Exception {
        try (EditSession editSession = session.createEditSession(wePlayer)) {
            T result = task.run(editSession);
            session.remember(editSession);
            return result;
        }
    }

    /**
     * Async-версия: создаёт EditSession в вызывающем потоке (сохраняя контракт WorldEdit API
     * из оригинального кода), а саму работу + remember() + close() выполняет в указанном executor'е.
     */
    public <T> CompletableFuture<T> withEditSessionAsync(LocalSession session,
                                                         com.sk89q.worldedit.entity.Player wePlayer,
                                                         Executor executor,
                                                         EditTask<T> task) {
        EditSession editSession = session.createEditSession(wePlayer);

        return CompletableFuture.supplyAsync(() -> {
            try (editSession) {
                T result = task.run(editSession);
                session.remember(editSession);
                return result;
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    /**
     * Runs an asynchronous edit operation and finalizes its EditSession only after its stage
     * completes. Finalization (including the potentially blocking FAWE queue flush in
     * {@code LocalSession.remember}) is dispatched to {@code finalizerExecutor}; callers must
     * provide a worker executor rather than Bukkit's main-thread executor.
     */
    public <T> CompletableFuture<T> withEditSessionStageAsync(LocalSession session,
                                                              com.sk89q.worldedit.entity.Player wePlayer,
                                                              Executor finalizerExecutor,
                                                              AsyncEditTask<T> task) {
        EditSession editSession = session.createEditSession(wePlayer);
        CompletionStage<T> operation;
        try {
            operation = Objects.requireNonNull(task.run(editSession),
                    "Async edit task returned a null completion stage");
        } catch (Throwable failure) {
            operation = CompletableFuture.failedFuture(failure);
        }

        return operation.handleAsync((result, error) -> {
            Throwable failure = error == null ? null : unwrap(error);
            try {
                // Record partial writes too, so WorldEdit undo can restore failed operations.
                session.remember(editSession);
            } catch (Throwable rememberFailure) {
                failure = combineFailures(failure, rememberFailure);
            }
            try {
                editSession.close();
            } catch (Throwable closeFailure) {
                failure = combineFailures(failure, closeFailure);
            }

            if (failure != null) {
                throw new CompletionException(failure);
            }
            return result;
        }, finalizerExecutor).toCompletableFuture();
    }

    private Throwable unwrap(Throwable error) {
        Throwable current = error;
        while (current instanceof CompletionException && current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }

    private Throwable combineFailures(Throwable primary, Throwable additional) {
        if (primary == null) {
            return additional;
        }
        if (primary != additional) {
            primary.addSuppressed(additional);
        }
        return primary;
    }

    @FunctionalInterface
    public interface EditTask<T> {
        T run(EditSession editSession) throws Exception;
    }

    @FunctionalInterface
    public interface AsyncEditTask<T> {
        CompletionStage<T> run(EditSession editSession) throws Exception;
    }
}
