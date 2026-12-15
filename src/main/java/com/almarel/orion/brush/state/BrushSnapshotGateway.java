package com.almarel.orion.brush.state;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.almarel.orion.brush.data.BrushState;
import com.almarel.orion.framework.storage.snapshot.OrionSnapshot;
import com.almarel.orion.framework.storage.sql.LightSnapshotSection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Отвечает ИСКЛЮЧИТЕЛЬНО за персистентность кистей (таблица brushes) в SQL.
 * Выделен из SQLiteStorage в рамках SRP-рефакторинга.
 *
 * [AI CONTEXT] Инжектируемый Gson — единственный биндинг в DI
 * (BrushModule.provideGson → BrushStateGson.create): десериализация полиморфных
 * подклассов BrushState идёт через BrushStateAdapter (class_type + legacy-конверсии,
 * ADR-0030). Неизвестные типы и строки без разбираемого class_type пропускаются в runtime,
 * но при полной перезаписи сохраняются как raw JSON, чтобы Lite не удалял данные Pro-only
 * кистей из общей БД.
 * Исторический комментарий про «JIT Gson без BrushStateGson.create()» описывал старый код
 * и заменён по сверке с текущим (2026-12).
 */
@Singleton
public class BrushSnapshotGateway implements LightSnapshotSection {

    private static final String DELETE_QUERY = "DELETE FROM brushes WHERE uuid = ?";
    private static final String INSERT_QUERY = "INSERT INTO brushes (uuid, brush_key, json_data) VALUES (?, ?, ?)";
    private static final String SELECT_QUERY = "SELECT brush_key, json_data FROM brushes WHERE uuid = ?";

    private final Gson gson;
    private final BrushStateRegistry registry;

    @Inject
    public BrushSnapshotGateway(Gson gson, BrushStateRegistry registry) {
        this.gson = gson;
        this.registry = registry;
    }

    @Override
    public void save(Connection conn, String uuidStr, OrionSnapshot snapshot) throws SQLException {
        Map<String, String> unsupportedRows = readUnsupportedRows(conn, uuidStr, snapshot.brushesData);
        deleteExistingBrushes(conn, uuidStr);
        if (hasBrushes(snapshot.brushesData)) {
            insertBrushesBatch(conn, uuidStr, snapshot.brushesData);
        }
        insertUnsupportedRows(conn, uuidStr, unsupportedRows);
    }

    private void deleteExistingBrushes(Connection conn, String uuidStr) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_QUERY)) {
            ps.setString(1, uuidStr);
            ps.executeUpdate();
        }
    }

    /**
     * Full brush snapshots intentionally remove known states that are no longer active.
     * Rows for types this edition cannot load are different: keep their original JSON so
     * opening/saving a Lite session cannot destroy Pro-only settings in a shared database.
     * A current state at the same key wins over the preserved row.
     */
    private Map<String, String> readUnsupportedRows(Connection conn,
                                                     String uuidStr,
                                                     Map<String, BrushState> replacementData) throws SQLException {
        Map<String, String> unsupportedRows = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_QUERY)) {
            ps.setString(1, uuidStr);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String dbKey = rs.getString("brush_key");
                    String json = rs.getString("json_data");
                    if (isUnsupportedState(json) && !hasReplacement(replacementData, dbKey)) {
                        unsupportedRows.put(dbKey, json);
                    }
                }
            }
        }
        return unsupportedRows;
    }

    private boolean isUnsupportedState(String json) {
        try {
            JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject()) return true;
            JsonElement classType = element.getAsJsonObject().get("class_type");
            if (classType == null || !classType.isJsonPrimitive()
                    || !classType.getAsJsonPrimitive().isString()) {
                return true;
            }
            return !BrushStateGson.supportsStateType(registry, classType.getAsString());
        } catch (RuntimeException e) {
            // Preserve malformed/legacy rows too; parsing on load remains safely isolated.
            return true;
        }
    }

    private boolean hasReplacement(Map<String, BrushState> replacementData, String dbKey) {
        return replacementData != null && replacementData.get(dbKey) != null;
    }

    private void insertUnsupportedRows(Connection conn, String uuidStr, Map<String, String> rows) throws SQLException {
        if (rows.isEmpty()) return;
        try (PreparedStatement ps = conn.prepareStatement(INSERT_QUERY)) {
            for (Map.Entry<String, String> entry : rows.entrySet()) {
                ps.setString(1, uuidStr);
                ps.setString(2, entry.getKey());
                ps.setString(3, entry.getValue());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private boolean hasBrushes(Map<String, BrushState> data) {
        return data != null && !data.isEmpty();
    }

    private void insertBrushesBatch(Connection conn, String uuidStr, Map<String, BrushState> brushesData) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_QUERY)) {
            for (Map.Entry<String, BrushState> entry : brushesData.entrySet()) {
                BrushState state = entry.getValue();
                if (state != null) {
                    addBatchRecord(ps, uuidStr, entry.getKey(), state);
                }
            }
            ps.executeBatch();
        }
    }

    private void addBatchRecord(PreparedStatement ps, String uuidStr, String key, BrushState state) throws SQLException {
        ps.setString(1, uuidStr);
        ps.setString(2, key);
        ps.setString(3, gson.toJson(state));
        ps.addBatch();
    }

    @Override
    public boolean load(Connection conn, String uuidStr, OrionSnapshot snapshot) throws SQLException {
        snapshot.brushesData = new HashMap<>();
        return loadBrushesFromDb(conn, uuidStr, snapshot.brushesData);
    }

    private boolean loadBrushesFromDb(Connection conn, String uuidStr, Map<String, BrushState> targetMap) throws SQLException {
        boolean foundAny = false;
        try (PreparedStatement ps = conn.prepareStatement(SELECT_QUERY)) {
            ps.setString(1, uuidStr);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    foundAny = true;
                    processBrushRow(rs, targetMap);
                }
            }
        }
        return foundAny;
    }

    private void processBrushRow(ResultSet rs, Map<String, BrushState> targetMap) throws SQLException {
        String dbKey = rs.getString("brush_key");
        String json = rs.getString("json_data");
        BrushState brush = parseBrushState(json);
        if (brush != null) {
            targetMap.put(dbKey, brush);
        }
    }

    private BrushState parseBrushState(String json) {
        try {
            return gson.fromJson(json, BrushState.class);
        } catch (Exception ignored) {
            return null;
        }
    }
}