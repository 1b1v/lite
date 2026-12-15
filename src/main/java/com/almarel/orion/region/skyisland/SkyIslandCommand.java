package com.almarel.orion.region.skyisland;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.regions.Region;
import com.almarel.orion.brush.fawe.builtins.FaweParserService;
import com.almarel.orion.framework.command.AbstractCommand;
import com.almarel.orion.framework.command.exceptions.CommandException;
import com.almarel.orion.framework.command.infrastructure.FaweSuggestionProvider;
import com.almarel.orion.framework.concurrent.AsyncExecutor;
import com.almarel.orion.framework.concurrent.TaskRunner;
import com.almarel.orion.framework.data.OrionPermissions;
import com.almarel.orion.framework.integration.worldedit.EditSessionRunner;
import com.almarel.orion.framework.integration.worldedit.WorldEditSessionResolver;
import com.almarel.orion.framework.message.MessageManager;
import com.almarel.orion.framework.message.OrionMessage;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.logging.Level;

@Singleton
public class SkyIslandCommand extends AbstractCommand {
    public static final List<String> ALIASES = List.of("//skyisland", "/skyisland", "skyisland");
    private static final String PERMISSION = OrionPermissions.REGION_SKYISLAND;
    private final SkyIslandGenerationService service;
    private final FaweParserService parser;
    private final MessageManager messages;
    private final WorldEditSessionResolver resolver;
    private final EditSessionRunner sessionRunner;
    private final AsyncExecutor asyncExecutor;
    private final TaskRunner taskRunner;
    private final JavaPlugin plugin;

    @Inject
    public SkyIslandCommand(SkyIslandGenerationService service, FaweParserService parser, MessageManager messages,
                        FaweSuggestionProvider suggestions, WorldEditSessionResolver resolver,
                        EditSessionRunner sessionRunner, AsyncExecutor asyncExecutor, TaskRunner taskRunner,
                        JavaPlugin plugin) {
        super(suggestions);
        this.service = service;
        this.parser = parser;
        this.messages = messages;
        this.resolver = resolver;
        this.sessionRunner = sessionRunner;
        this.asyncExecutor = asyncExecutor;
        this.taskRunner = taskRunner;
        this.plugin = plugin;
    }

    @Override public @NotNull String getPermission() { return PERMISSION; }
    @Override public @NotNull Collection<String> getCommands() { return ALIASES; }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull Player player, @NotNull String label, @NotNull String[] args) {
        return ALIASES.contains(label.toLowerCase(java.util.Locale.ROOT)) && player.hasPermission(PERMISSION)
                ? delegateToFawe(player, args, "/set") : List.of();
    }

    @Override
    public boolean process(@NotNull Player player, @NotNull String label, @NotNull String[] args) {
        if (!player.hasPermission(PERMISSION)) {
            messages.send(player, OrionMessage.CMD_NO_PERM);
            return true;
        }
        var context = resolver.resolve(player);
        if (context.isEmpty() || context.get().session().getSelectionWorld() == null) {
            messages.send(player, OrionMessage.REGION_SEL_REQUIRED);
            return true;
        }
        var ctx = context.get();
        try {
            Region region = ctx.session().getSelection(ctx.session().getSelectionWorld());
            String material = args.length > 0 ? args[0] : "diamond_block";
            var pattern = parser.parsePattern(player, material);
            sessionRunner.withEditSessionAsync(ctx.session(), ctx.wePlayer(), asyncExecutor.getExecutor(),
                            editSession -> service.fillSkyIsland(region, pattern, editSession))
                    .thenAccept(count -> taskRunner.runSyncIfOnline(player, p -> messages.send(p, OrionMessage.REGION_COMPLETE, count)))
                    .exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        plugin.getLogger().log(Level.WARNING, "1b1v: SkyIsland generation failed", cause);
                        taskRunner.runSyncIfOnline(player, p -> messages.send(p, OrionMessage.REGION_GEN_ERROR, cause.getMessage()));
                        return null;
                    });
        } catch (IncompleteRegionException e) {
            messages.send(player, OrionMessage.REGION_SEL_REQUIRED);
        } catch (CommandException e) {
            messages.send(player, e.getOrionMessage(), e.getArgs());
        }
        return true;
    }
}
