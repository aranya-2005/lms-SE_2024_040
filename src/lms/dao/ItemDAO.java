package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public void insert(LibraryItem item) {
        String sql = "INSERT INTO items(id, type, title, detail) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getId());
            statement.setString(2, item.getClass().getSimpleName());
            statement.setString(3, item.getTitle());
            statement.setString(4, detailOf(item));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save item " + item.getId(), e);
        }
    }

    public List<LibraryItem> findAll() {
        String sql = "SELECT id, type, title, detail FROM items ORDER BY rowid";
        List<LibraryItem> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                items.add(rebuild(rows.getString("id"), rows.getString("type"),
                        rows.getString("title"), rows.getString("detail")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the items", e);
        }
        return items;
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book book) return book.getAuthor();
        if (item instanceof DVD dvd) return String.valueOf(dvd.getDurationMinutes());
        if (item instanceof Magazine magazine) return String.valueOf(magazine.getIssueNumber());
        return "";
    }

    private LibraryItem rebuild(String id, String type, String title, String detail) {
        return switch (type) {
            case "Book" -> new Book(id, title, detail);
            case "DVD" -> new DVD(id, title, Integer.parseInt(detail));
            case "Magazine" -> new Magazine(id, title, Integer.parseInt(detail));
            default -> throw new DataAccessException("Unknown item type in database: " + type, null);
        };
    }
}