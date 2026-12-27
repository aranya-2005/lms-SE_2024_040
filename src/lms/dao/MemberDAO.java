package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Member;
import lms.model.Staff;
import lms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public void insert(Member member) {
        String sql = "INSERT INTO members(id, name, type) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getMemberId());
            statement.setString(2, member.getName());
            statement.setString(3, member instanceof Student ? "STUDENT" : "STAFF");
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save member " + member.getMemberId(), e);
        }
    }

    public List<Member> findAll() {
        String sql = "SELECT id, name, type FROM members ORDER BY rowid";
        List<Member> members = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                members.add(rebuild(rows.getString("id"), rows.getString("name"),
                        rows.getString("type")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the members", e);
        }
        return members;
    }

    private Member rebuild(String id, String name, String type) {
        return switch (type) {
            case "STUDENT" -> new Student(id, name);
            case "STAFF" -> new Staff(id, name);
            default -> throw new DataAccessException("Unknown member type in database: " + type, null);
        };
    }
}