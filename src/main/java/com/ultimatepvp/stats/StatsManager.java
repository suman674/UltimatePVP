package com.ultimatepvp.stats;

import com.ultimatepvp.UltimatePvP;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StatsManager {
    private final UltimatePvP plugin;
    private Connection connection;

    @Getter
    public static class PlayerStats {
        private final UUID uuid;
        private final String name;
        private final int kills;
        private final int deaths;
        private final double kd;

        public PlayerStats(String name, int kills, int deaths, double kd) {
            this.uuid = null;
            this.name = name;
            this.kills = kills;
            this.deaths = deaths;
            this.kd = kd;
        }

        public PlayerStats(UUID uuid, String name, int kills, int deaths, double kd) {
            this.uuid = uuid;
            this.name = name;
            this.kills = kills;
            this.deaths = deaths;
            this.kd = kd;
        }
    }

    public StatsManager(UltimatePvP plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        try {
            File dataFolder = plugin.getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }

            String url = "jdbc:sqlite:" + dataFolder.getAbsolutePath() + "/stats.db";
            connection = DriverManager.getConnection(url);

            String createTable = "CREATE TABLE IF NOT EXISTS player_stats (" +
                    "uuid TEXT PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "kills INTEGER DEFAULT 0," +
                    "deaths INTEGER DEFAULT 0)";
            
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(createTable);
            }

            plugin.getLogger().info("SQLite database initialized successfully!");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize database: " + e.getMessage());
        }
    }

    public void addKill(Player player) {
        String sql = "INSERT INTO player_stats (uuid, name, kills, deaths) VALUES (?, ?, 1, 0) " +
                "ON CONFLICT(uuid) DO UPDATE SET kills = kills + 1, name = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String uuid = player.getUniqueId().toString();
            stmt.setString(1, uuid);
            stmt.setString(2, player.getName());
            stmt.setString(3, player.getName());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to add kill: " + e.getMessage());
        }
    }

    public void addDeath(Player player) {
        String sql = "INSERT INTO player_stats (uuid, name, kills, deaths) VALUES (?, ?, 0, 1) " +
                "ON CONFLICT(uuid) DO UPDATE SET deaths = deaths + 1, name = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String uuid = player.getUniqueId().toString();
            stmt.setString(1, uuid);
            stmt.setString(2, player.getName());
            stmt.setString(3, player.getName());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to add death: " + e.getMessage());
        }
    }

    public PlayerStats getStats(UUID uuid) {
        String sql = "SELECT name, kills, deaths FROM player_stats WHERE uuid = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String name = rs.getString("name");
                int kills = rs.getInt("kills");
                int deaths = rs.getInt("deaths");
                double kd = deaths > 0 ? (double) kills / deaths : kills;
                return new PlayerStats(name, kills, deaths, kd);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get stats: " + e.getMessage());
        }
        
        return null;
    }

    public List<PlayerStats> getTopPlayers(int limit) {
        List<PlayerStats> topPlayers = new ArrayList<>();
        String sql = "SELECT name, kills, deaths FROM player_stats ORDER BY kills DESC LIMIT ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String name = rs.getString("name");
                int kills = rs.getInt("kills");
                int deaths = rs.getInt("deaths");
                double kd = deaths > 0 ? (double) kills / deaths : kills;
                topPlayers.add(new PlayerStats(name, kills, deaths, kd));
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get top players: " + e.getMessage());
        }
        
        return topPlayers;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to close database: " + e.getMessage());
        }
    }
}