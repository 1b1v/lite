package com.almarel.orion.brush.state;

import com.google.gson.*;
import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.brush.data.capabilities.Patternable;
import com.almarel.orion.brush.data.pattern.PatternSchema;
import com.almarel.orion.brush.data.pattern.BrushPatterns;
import com.almarel.orion.brush.fawe.data.FaweBrushState;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.logging.Logger;

/**
 * GSON Factory for the Orion plugin.
 * Implements the Reference Merging pattern for backward compatibility of brush states.
 *
 * <p>Типовая совместимость между билдами (ADR-0030): {@code class_type} вырезанного в Lite
 * класса конвертируется в его Lite-эквивалент, а нативное состояние FAWE-копипасты в Pro —
 * в состояние фичи. Список конверсий — {@link #LEGACY_FAWE_ALIAS_BY_TYPE} плюс
 * {@code toFeatureCopypaste}.
 */
public class BrushStateGson {

    // Extracted constants to eliminate duplication (DRY)
    private static final JsonSerializer<Material> MATERIAL_SERIALIZER =
            (src, typeOfSrc, context) -> new JsonPrimitive(src.name());

    private static final JsonDeserializer<Material> MATERIAL_DESERIALIZER = (json, typeOfT, context) -> {
        try {
            return Material.valueOf(json.getAsString());
        } catch (IllegalArgumentException e) {
            return Material.AIR;
        }
    };

    private static final Gson PLAIN_GSON = new GsonBuilder()
            .registerTypeAdapter(Material.class, MATERIAL_SERIALIZER)
            .registerTypeAdapter(Material.class, MATERIAL_DESERIALIZER)
            .create();

    public static Gson create(BrushStateRegistry brushRegistry, JavaPlugin plugin) {
        return create(brushRegistry, plugin.getLogger());
    }

    static Gson create(BrushStateRegistry brushRegistry, Logger logger) {
        return new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .registerTypeAdapter(Material.class, MATERIAL_SERIALIZER)
                .registerTypeAdapter(Material.class, MATERIAL_DESERIALIZER)
                .registerTypeHierarchyAdapter(BrushState.class, new BrushStateAdapter(brushRegistry, logger))
                .create();
    }

    /** True when this edition can read a persisted type, including its explicit legacy aliases. */
    static boolean supportsStateType(BrushStateRegistry registry, String typeName) {
        return typeName != null
                && (registry.getClass(typeName) != null
                || BrushStateAdapter.LEGACY_FAWE_ALIAS_BY_TYPE.containsKey(typeName));
    }

    private static class BrushStateAdapter implements JsonSerializer<BrushState>, JsonDeserializer<BrushState> {

        /**
         * Конверсия «тип вырезан в Lite» → нативный эквивалент (ADR-0030). Ключ — простое имя
         * вырезанного класса, значение — алиас FAWE-кисти для {@link FaweBrushState}. В Pro
         * список мёртв: все перечисленные типы там известны реестру. Кисть Copy (/br copy)
         * сознательно отсутствует — у неё нет аналога в FAWE, её состояние отбрасывается.
         */
        private static final Map<String, String> LEGACY_FAWE_ALIAS_BY_TYPE = Map.of(
                "CopyPasteBrushState", "copypaste"
        );

        private final BrushStateRegistry registry;
        private final Logger logger;

        public BrushStateAdapter(BrushStateRegistry registry, Logger logger) {
            this.registry = registry;
            this.logger = logger;
        }

        @Override
        public JsonElement serialize(BrushState src, Type typeOfSrc, JsonSerializationContext context) {
            JsonElement elem = PLAIN_GSON.toJsonTree(src);

            if (elem.isJsonObject()) {
                JsonObject obj = elem.getAsJsonObject();
                obj.addProperty("class_type", src.getClass().getSimpleName());
                return obj;
            }

            return elem;
        }

        @Override
        public BrushState deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject dbJson = json.getAsJsonObject();

            String typeName = extractClassType(dbJson);
            Class<? extends BrushState> clazz = registry.getClass(typeName);
            boolean legacyFallback = false;
            if (clazz == null && LEGACY_FAWE_ALIAS_BY_TYPE.containsKey(typeName)) {
                clazz = FaweBrushState.class;
                legacyFallback = true;
            }
            if (clazz == null) {
                logger.warning("Unknown brush state type '" + typeName + "': record is skipped "
                        + "(module might be unloaded or class renamed).");
                throw new JsonParseException("Unknown brush state type: '" + typeName + "'. Module might be unloaded or class renamed.");
            }

            BrushState defaultInstance = createDefaultInstance(clazz, typeName);
            if (legacyFallback) applyLegacyFaweAlias(defaultInstance, typeName);
            BrushState state = mergeAndParseSafely(defaultInstance, dbJson, clazz, typeName);
            if (legacyFallback) {
                applyLegacyFaweAlias(state, typeName);
            }
            return state;
        }

        // --- Extracted Deserialization Steps ---

        private String extractClassType(JsonObject dbJson) {
            if (!dbJson.has("class_type")) {
                throw new JsonParseException("JSON object is missing 'class_type'. Cannot deserialize brush state.");
            }
            return dbJson.get("class_type").getAsString();
        }

        /** Ветка Pro→Lite: состоянию вырезанного класса проставляется алиас нативной FAWE-кисти. */
        private void applyLegacyFaweAlias(BrushState state, String typeName) {
            String alias = LEGACY_FAWE_ALIAS_BY_TYPE.get(typeName);
            if (alias == null || !(state instanceof FaweBrushState fs)) return;
            fs.setFaweBrushName(alias);
            fs.setMainCommandLabel("/br");
        }


        private BrushState createDefaultInstance(Class<? extends BrushState> clazz, String typeName) {
            try {
                Constructor<? extends BrushState> constructor = clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (NoSuchMethodException e) {
                throw new JsonParseException("Class " + typeName + " lacks a no-args constructor required for safe deserialization.", e);
            } catch (Exception e) {
                throw new JsonParseException("Failed to instantiate state for brush: " + typeName, e);
            }
        }

        private BrushState mergeAndParseSafely(BrushState defaultInstance, JsonObject dbJson, Class<? extends BrushState> clazz, String typeName) {
            try {
                // Serialize the default instance to get a clean JSON tree with all default fields
                JsonObject defaultJson = PLAIN_GSON.toJsonTree(defaultInstance).getAsJsonObject();

                // Merge database data OVER the default data
                JsonObject mergedJson = merge(defaultJson, dbJson);

                // Isolate malformed pattern storage before parsing the rest of the state.
                if (defaultInstance instanceof Patternable) {
                    try {
                        BrushPatterns patterns = PLAIN_GSON.fromJson(mergedJson.get("patterns"), BrushPatterns.class);
                        if (patterns == null) throw new IllegalArgumentException("Missing patterns");
                    } catch (RuntimeException malformedPatterns) {
                        logger.warning("Malformed pattern slots for '" + typeName + "'; resetting materials to defaults.");
                        mergedJson.add("patterns", PLAIN_GSON.toJsonTree(new BrushPatterns()));
                    }
                }
                BrushState state = PLAIN_GSON.fromJson(mergedJson, clazz);
                if (state instanceof Patternable patterned) {
                    try {
                        patterned.getPatterns().validate(patterned.getPatternSchema());
                    } catch (RuntimeException invalidPatterns) {
                        logger.warning("Invalid pattern slots for '" + typeName + "'; resetting materials to defaults: "
                                + invalidPatterns.getMessage());
                        patterned.getPatterns().resetAll();
                    }
                }
                return state;

            } catch (Exception parseException) {
                logger.warning("Corrupted data or type mismatch for brush '" + typeName + "'.");
                logger.warning("Resetting this brush to default settings to prevent loss. Error: " + parseException.getMessage());

                return defaultInstance; // Fallback
            }
        }

        // --- Deep Merge Logic ---

        private JsonObject merge(JsonObject base, JsonObject overlay) {
            JsonObject result = base.deepCopy();

            for (Map.Entry<String, JsonElement> entry : overlay.entrySet()) {
                String key = entry.getKey();
                JsonElement overlayElement = entry.getValue();

                if (overlayElement == null || overlayElement.isJsonNull()) {
                    continue;
                }

                if (result.has(key) && result.get(key).isJsonObject() && overlayElement.isJsonObject()) {
                    result.add(key, merge(result.getAsJsonObject(key), overlayElement.getAsJsonObject()));
                } else {
                    result.add(key, overlayElement);
                }
            }

            return result;
        }
    }
}