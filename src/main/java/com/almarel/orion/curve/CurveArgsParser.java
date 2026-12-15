package com.almarel.orion.curve;

import com.almarel.orion.curve.width.CurveWidthPolicy;

import com.almarel.orion.curve.data.*;
import com.almarel.orion.mapping.block.BlockVariantMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.function.pattern.Pattern;

import java.util.List;
import com.sk89q.worldedit.math.Vector3;

/**
 * Single Source of Truth для разбора аргументов всех curve-команд
 * (bridge, stream, liana, ribbon и будущих кривых). Устраняет дублирование
 * parseDoubleArg/parseIntArg/isNumeric между Command-классами и централизует
 * дефолтные значения параметров каждой кривой.
 */
@Singleton
public class CurveArgsParser {

    private static final String SLAB_SUFFIX = "_slab";
    private static final String STAIRS_SUFFIX = "_stairs";

    private static final String BRIDGE_DEFAULT_PATTERN = "spruce_slab,oak_slab";
    private static final double BRIDGE_DEFAULT_SIZE = 14.0;
    private static final double BRIDGE_DEFAULT_SAG = -10.0;

    private static final double STREAM_DEFAULT_WIDTH = 5.0;

    private static final String LIANA_DEFAULT_PATTERN = "dark_oak_leaves,sunflower,fern";
    private static final double LIANA_DEFAULT_SAG = 40.0;
    private static final int LIANA_DEFAULT_STEM_LENGTH = 10;
    private static final int LIANA_DEFAULT_LIANA_COUNT = 2;

    private static final String RIBBON_DEFAULT_THEME = "red";
    private static final double RIBBON_DEFAULT_SAG = 40.0;

    private final BlockVariantMapper blockVariantMapper;

    @Inject
    public CurveArgsParser(BlockVariantMapper blockVariantMapper
    ) {
        this.blockVariantMapper = blockVariantMapper;
    }

    // ==========================================
    // BRIDGE
    // ==========================================


    // ==========================================
    // STREAM
    // ==========================================


    // ==========================================
    // LIANA
    // ==========================================

    public LianaCommandArgs parseLiana(String[] args, ParserContext context) throws Exception {
        boolean hasCustomPattern = args.length > 0 && !RelativeSag.isNumericInput(args[0]);
        String patternInput = hasCustomPattern ? args[0] : LIANA_DEFAULT_PATTERN;
        int argOffset = hasCustomPattern ? 1 : 0;

        requireMaxArgs(args, argOffset + 3, "//liana [base[,stem[,tip]]] [sag%] [stem length] [count]");
        List<String> parts = blockVariantMapper.splitPatternArg(patternInput);
        if (parts.size() > 3) throw new IllegalArgumentException("Liana accepts base, stem and tip only.");

        double sagPercent = parseSagArg(args, argOffset, LIANA_DEFAULT_SAG, true);
        int stemLength = parseIntArg(args, argOffset + 1, LIANA_DEFAULT_STEM_LENGTH, "stem length");
        int lianaCount = parseIntArg(args, argOffset + 2, LIANA_DEFAULT_LIANA_COUNT, "liana count");

        return parseLianaMaterials(parts.get(0), parts.size() > 1 ? parts.get(1) : null,
                parts.size() > 2 ? parts.get(2) : null, sagPercent, stemLength, lianaCount, context);
    }

    /** Independent named brush slots: absent stem inherits the base; absent tip disables tips. */
    public LianaCommandArgs parseLianaMaterials(String base, String stem, String tip, double sagPercent,
                                                int stemLength, int lianaCount, ParserContext context) throws Exception {
        RelativeSag.validateFinitePercent(sagPercent);
        requireRange(stemLength, 0, 128, "Stem length");
        requireRange(lianaCount, 1, 8, "Liana count");
        Pattern basePattern = CurveCommandUtils.parsePattern(base, context);
        return new LianaCommandArgs(basePattern,
                stem == null || stem.isBlank() ? basePattern : CurveCommandUtils.parsePattern(stem, context),
                tip == null || tip.isBlank() ? null : CurveCommandUtils.parsePattern(tip, context),
                sagPercent, stemLength, lianaCount);
    }

    // ==========================================
    // RIBBON
    // ==========================================


    // ==========================================
    // SHARED PRIMITIVES
    // ==========================================

    public boolean isNumeric(String str) {
        return RelativeSag.isNumericInput(str);
    }

    private static void requireMaxArgs(String[] args, int max, String usage) {
        if (args.length > max) throw new IllegalArgumentException("Usage: " + usage);
    }

    private static void requireRange(double value, double min, double max, String name) {
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " must be " + min + ".." + max + ".");
        }
    }

    private static double parseSagArg(String[] args, int index, double defaultValue, boolean supported) {
        if (args.length <= index) return defaultValue;
        return supported ? RelativeSag.parseFinitePercent(args[index]) : RelativeSag.parsePercent(args[index]);
    }

    private double parseDoubleArg(String[] args, int index, double defaultValue, String paramName) {
        if (args.length <= index) {
            return defaultValue;
        }
        try {
            double value = Double.parseDouble(args[index]);
            if (!Double.isFinite(value)) throw new IllegalArgumentException(paramName + " must be finite.");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format for " + paramName + ": " + args[index]);
        }
    }

    private int parseIntArg(String[] args, int index, int defaultValue, String paramName) {
        if (args.length <= index) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(args[index]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format for " + paramName + ": " + args[index]);
        }
    }
}