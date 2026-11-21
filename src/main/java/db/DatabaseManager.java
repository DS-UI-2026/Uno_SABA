package db;

import model.Account;
import model.DynamicArray;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DatabaseManager {
    private static final String DEFAULT_DB_URL = "jdbc:sqlite:uno_game.db";
    private final String dbUrl;
    private boolean available;

    public DatabaseManager() {
        this(DEFAULT_DB_URL);
    }

    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
        this.available = false;
        initDatabase();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    private void initDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ignored) {
        }
        String accountsSql = "CREATE TABLE IF NOT EXISTS accounts ("
                + "username TEXT PRIMARY KEY, "
                + "password TEXT NOT NULL, "
                + "display_name TEXT NOT NULL, "
                + "total_score INTEGER NOT NULL DEFAULT 0, "
                + "wins INTEGER NOT NULL DEFAULT 0, "
                + "games_played INTEGER NOT NULL DEFAULT 0"
                + ");";
        String historySql = "CREATE TABLE IF NOT EXISTS game_history ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "played_at TEXT NOT NULL, "
                + "variant TEXT NOT NULL, "
                + "mode TEXT NOT NULL, "
                + "target_limit INTEGER NOT NULL, "
                + "winner_name TEXT NOT NULL, "
                + "winner_score INTEGER NOT NULL, "
                + "rounds_played INTEGER NOT NULL"
                + ");";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(accountsSql);
            stmt.execute(historySql);
            available = true;
        } catch (SQLException e) {
            available = false;
        }
    }

    public boolean isAvailable() {
        return available;
    }

    public DynamicArray<Account> loadAllAccounts() {
        DynamicArray<Account> accounts = new DynamicArray<>();
        if (!available) {
            return accounts;
        }
        String sql = "SELECT username, password, display_name, total_score, wins, games_played FROM accounts";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Account account = new Account(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("display_name"),
                        rs.getInt("total_score"),
                        rs.getInt("wins"),
                        rs.getInt("games_played")
                );
                accounts.add(account);
            }
        } catch (SQLException ignored) {
        }
        return accounts;
    }

    public boolean insertAccount(Account account) {
        if (!available || account == null) {
            return false;
        }
        String sql = "INSERT INTO accounts(username, password, display_name, total_score, wins, games_played) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getUsername());
            ps.setString(2, account.getPassword());
            ps.setString(3, account.getDisplayName());
            ps.setInt(4, account.getTotalScore());
            ps.setInt(5, account.getWins());
            ps.setInt(6, account.getGamesPlayed());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean updateAccount(Account account) {
        if (!available || account == null) {
            return false;
        }
        String sql = "UPDATE accounts SET password = ?, display_name = ?, total_score = ?, wins = ?, games_played = ? WHERE username = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getPassword());
            ps.setString(2, account.getDisplayName());
            ps.setInt(3, account.getTotalScore());
            ps.setInt(4, account.getWins());
            ps.setInt(5, account.getGamesPlayed());
            ps.setString(6, account.getUsername());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public void saveGameHistory(String variant, String mode, int targetLimit, String winnerName, int winnerScore, int roundsPlayed) {
        if (!available) {
            return;
        }
        String sql = "INSERT INTO game_history(played_at, variant, mode, target_limit, winner_name, winner_score, rounds_played) VALUES(?, ?, ?, ?, ?, ?, ?)";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, timestamp);
            ps.setString(2, variant);
            ps.setString(3, mode);
            ps.setInt(4, targetLimit);
            ps.setString(5, winnerName);
            ps.setInt(6, winnerScore);
            ps.setInt(7, roundsPlayed);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public DynamicArray<String> loadRecentGames(int limit) {
        DynamicArray<String> rows = new DynamicArray<>();
        if (!available) {
            return rows;
        }
        String sql = "SELECT played_at, variant, mode, target_limit, winner_name, winner_score, rounds_played "
                + "FROM game_history ORDER BY id DESC LIMIT ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String line = rs.getString("played_at")
                            + " | " + rs.getString("variant")
                            + " | Winner: " + rs.getString("winner_name")
                            + " (" + rs.getInt("winner_score") + " pts, "
                            + rs.getInt("rounds_played") + " rounds)";
                    rows.add(line);
                }
            }
        } catch (SQLException ignored) {
        }
        return rows;
    }
}
