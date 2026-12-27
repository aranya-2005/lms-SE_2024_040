package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoanDAO {

    public record OpenLoan(String itemId, String memberId) { }

    public void recordLoan(String itemId, String memberId) {
        String sql = "INSERT INTO loans(item_id, member_id, borrowed_at) "
                + "VALUES (?, ?, datetime('now', 'localtime'))";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            statement.setString(2, memberId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the loan of " + itemId, e);
        }
    }

    public void recordReturn(String itemId) {
        String sql = "UPDATE loans SET returned_at = datetime('now', 'localtime') "
                + "WHERE item_id = ? AND returned_at IS NULL";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the return of " + itemId, e);
        }
    }

    public List<OpenLoan> findOpenLoans() {
        String sql = "SELECT item_id, member_id FROM loans WHERE returned_at IS NULL "
                + "ORDER BY borrowed_at";
        List<OpenLoan> loans = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                loans.add(new OpenLoan(rows.getString("item_id"), rows.getString("member_id")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the open loans", e);
        }
        return loans;
    }

    public List<String[]> history() {
        String sql = """
                SELECT l.borrowed_at, i.title, m.name, COALESCE(l.returned_at, '(on loan)')
                FROM loans l
                JOIN items i   ON i.id = l.item_id
                JOIN members m ON m.id = l.member_id
                ORDER BY l.borrowed_at DESC""";
        List<String[]> rowsOut = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                rowsOut.add(new String[] {
                        rows.getString(1), rows.getString(2), rows.getString(3), rows.getString(4)
                });
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the loan history", e);
        }
        return rowsOut;
    }

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public int countOverdue(int days) {
        String cutoff = LocalDateTime.now().minusDays(days).format(STAMP);
        String sql = "SELECT COUNT(*) FROM loans WHERE returned_at IS NULL AND borrowed_at < ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cutoff);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not count the overdue loans", e);
        }
    }
}