// TYPE B: FULL FILE
package com.almarel.orion.framework.storage.sql;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Singleton
public class SQLiteMaintenanceDao {

    private static final String QUERY_UNTRANSCODED_ROWS =
            "SELECT module_key, json_data FROM player_data WHERE module_key IN ('clipboard_main', 'brush_buffers')";

    private static final String QUERY_EXPIRED_UUIDS =
            "SELECT uuid FROM players WHERE last_updated <= datetime('now', ?)";

    private static final String DELETE_CACHE_DATA =
            "DELETE FROM player_data WHERE uuid = ? AND module_key IN ('clipboard_main', 'brush_buffers')";

    private static final String[] PROFILE_TABLES = {"brushes", "macros", "player_data", "players"};

    private static final String MODULE_CLIPBOARD = "clipboard_main";
    private static final String MODULE_BUFFERS = "brush_buffers";

    private final DatabaseService db;

    @Inject
    public SQLiteMaintenanceDao(
            DatabaseService db
    ) {
        this.db = db;
    }

    public Map<String, Integer> countUntranscodedSchematics() {
        Map<String, Integer> counts = new HashMap<>();
        List<DataRow> rows = queryRawDataRows();
        processDataRows(rows, counts);
        return counts;
    }

    private List<DataRow> queryRawDataRows() {
        List<DataRow> rows = new ArrayList<>();
        // WAL режим позволяет нам читать базу без блокировки writeLock
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_UNTRANSCODED_ROWS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new DataRow(rs.getString("module_key"), rs.getString("json_data")));
            }
        } catch (SQLException ignored) {
            // Игнорируем ошибки БД при старте
        }
        return rows;
    }

    private void processDataRows(List<DataRow> rows, Map<String, Integer> counts) {
        for (DataRow row : rows) {
            if (row.json == null || row.json.isEmpty() || row.json.equals("null")) {
                continue;
            }
            try {
                processJsonRow(row.moduleKey, row.json, counts);
            } catch (Exception ignored) {
                // Игнорируем битый JSON у конкретного игрока
            }
        }
    }

    private void processJsonRow(String moduleKey, String json, Map<String, Integer> counts) {
        JsonElement root = JsonParser.parseString(json);

        if (MODULE_CLIPBOARD.equals(moduleKey) && root.isJsonArray()) {
            extractCountsFromArray(root.getAsJsonArray(), counts);
        } else if (MODULE_BUFFERS.equals(moduleKey) && root.isJsonObject()) {
            extractCountsFromObject(root.getAsJsonObject(), counts);
        }
    }

    private void extractCountsFromObject(JsonObject obj, Map<String, Integer> counts) {
        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            if (entry.getValue().isJsonArray()) {
                extractCountsFromArray(entry.getValue().getAsJsonArray(), counts);
            }
        }
    }

    private void extractCountsFromArray(JsonArray arr, Map<String, Integer> counts) {
        for (JsonElement el : arr) {
            if (!el.isJsonObject()) continue;

            JsonObject obj = el.getAsJsonObject();
            if (isUntranscoded(obj) && obj.has("source_schem")) {
                String path = obj.get("source_schem").getAsString();
                counts.merge(path, 1, Integer::sum);
            }
        }
    }

    private boolean isUntranscoded(JsonObject obj) {
        return obj.has("untranscoded") && obj.get("untranscoded").getAsBoolean();
    }

    public void cleanupExpiredPlayers(int cacheTtlDays, int profileTtlDays) {
        if (cacheTtlDays > 0) {
            cleanupExpiredBatch(cacheTtlDays, this::deleteCacheData);
        }
        if (profileTtlDays > 0) {
            cleanupExpiredBatch(profileTtlDays, this::deleteProfileData);
        }
    }

    private void cleanupExpiredBatch(int ttlDays, BatchDeleteAction deleteAction) {
        List<UUID> expired = getExpiredUUIDs(ttlDays);
        if (expired.isEmpty()) {
            return;
        }

        boolean dbSuccess = executeWriteTransaction(conn -> deleteAction.delete(conn, expired));
        if (dbSuccess) {
            purgePhysicalCaches(expired);
        }
    }

    @FunctionalInterface
    private interface BatchDeleteAction {
        void delete(Connection conn, List<UUID> uuids) throws SQLException;
    }

    @FunctionalInterface
    private interface SQLTransaction {
        void execute(Connection conn) throws SQLException;
    }

    private boolean executeWriteTransaction(SQLTransaction action) {
        db.getWriteLock().lock();
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            action.execute(conn);
            conn.commit();
            return true;
        } catch (SQLException ex) {
            rollbackQuietly(conn);
            return false;
        } finally {
            resetConnection(conn);
            db.getWriteLock().unlock();
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void resetConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private void deleteCacheData(Connection conn, List<UUID> uuids) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_CACHE_DATA)) {
            addBatchUUIDs(ps, uuids);
            ps.executeBatch();
        }
    }

    private void deleteProfileData(Connection conn, List<UUID> uuids) throws SQLException {
        for (String table : PROFILE_TABLES) {
            deleteFromTable(conn, table, uuids);
        }
    }

    private void deleteFromTable(Connection conn, String table, List<UUID> uuids) throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE uuid = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            addBatchUUIDs(ps, uuids);
            ps.executeBatch();
        }
    }

    private void addBatchUUIDs(PreparedStatement ps, List<UUID> uuids) throws SQLException {
        for (UUID uuid : uuids) {
            ps.setString(1, uuid.toString());
            ps.addBatch();
        }
    }

    private void purgePhysicalCaches(List<UUID> uuids) {
        for (UUID uuid : uuids) {
        }
    }

    private List<UUID> getExpiredUUIDs(int days) {
        List<UUID> expired = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_EXPIRED_UUIDS)) {
            ps.setString(1, "-" + days + " days");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    expired.add(UUID.fromString(rs.getString("uuid")));
                }
            }
        } catch (SQLException ignored) {
            // TODO: Add logger
        }
        return expired;
    }

    private record DataRow(String moduleKey, String json) {
    }
}