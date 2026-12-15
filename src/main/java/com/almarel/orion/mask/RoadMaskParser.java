package com.almarel.orion.mask;

import com.fastasyncworldedit.core.extension.factory.parser.RichParser;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.regions.Region;
import com.almarel.orion.framework.data.OrionPermissions;

import javax.annotation.Nonnull;
import java.util.stream.Stream;

public class RoadMaskParser extends RichParser<Mask> {

    private final RoadMaskComputer computer;

    public RoadMaskParser(WorldEdit worldEdit, RoadMaskComputer computer) {
        super(worldEdit, "#road");
        this.computer = computer;
    }

    @Override
    protected Stream<String> getSuggestions(String argumentInput, int index, ParserContext context) {
        if (!hasPermission(context)) {
            return Stream.empty();
        }
        if (index == 0) {
            return worldEdit.getMaskFactory().getSuggestions(argumentInput, context).stream();
        }
        if (index == 1) {
            return Stream.of("1", "2", "3");
        }
        return Stream.empty();
    }

    @Override
    public Mask parseFromInput(String input, ParserContext context) throws InputParseException {
        if (!matchesThisPrefix(input)) {
            return super.parseFromInput(input, context);
        }
        if (!hasPermission(context)) {
            throw new InputParseException("No permission for #road mask.");
        }
        return super.parseFromInput(input, context);
    }

    @Override
    protected Mask parseFromInput(@Nonnull String[] arguments, ParserContext context) throws InputParseException {
        validateArgumentCount(arguments);

        Mask inner = worldEdit.getMaskFactory().parseFromInput(arguments[0], context);
        int radius = parseRadius(arguments);
        Region region = requireRegion(context);

        return computer.compute(inner, region, radius);
    }

    // --- Private Logic ---

    private boolean hasPermission(ParserContext context) {
        return context.getActor() == null || context.getActor().hasPermission(OrionPermissions.MASK_ROAD);
    }

    private boolean matchesThisPrefix(String input) {
        return extractPrefix(input).equalsIgnoreCase("#road");
    }

    private String extractPrefix(String input) {
        int bracketIndex = input.indexOf('[');
        return bracketIndex >= 0 ? input.substring(0, bracketIndex) : input;
    }

    private void validateArgumentCount(String[] arguments) throws InputParseException {
        if (arguments.length < 1 || arguments.length > 2) {
            throw new InputParseException("Usage: #road[mask][radius] (e.g. #road[57] or #road[57][1])");
        }
    }

    private int parseRadius(String[] arguments) throws InputParseException {
        int radius = 1;
        if (arguments.length == 2) {
            try {
                radius = Integer.parseInt(arguments[1]);
            } catch (NumberFormatException e) {
                throw new InputParseException("Invalid radius: " + arguments[1]);
            }
        }
        return Math.max(1, Math.min(RoadMaskComputer.MAX_RADIUS, radius));
    }

    private Region requireRegion(ParserContext context) throws InputParseException {
        Region region = context.getSelection();
        if (region == null) {
            throw new InputParseException("#road requires a region selection to pre-compute.");
        }
        return region;
    }
}