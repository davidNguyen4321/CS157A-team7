package auth;

import database.DbAccess;

import java.util.regex.Pattern;

import java.time.ZoneId;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class UserDAO {
    public static class User {
        public int id;
        public String name, imagePath, description, timezone, status, role;
    }

    private static final Pattern USERNAME = Pattern.compile("^(?=.{3,100}$)[A-Za-z0-9_-]+(?: [A-Za-z0-9_-]+)*$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.id = rs.getInt("user_id");
        u.name = rs.getString("user_name");
        u.imagePath = rs.getString("user_image_path");
        u.description = rs.getString("user_description");
        u.timezone = rs.getString("timezone");
        u.status = rs.getString("user_status");
        u.role = rs.getString("role");
        return u;
    }

    /** Returns the user if credentials are valid and the account is Active, else null. */
    public static User authenticate(String login, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE (user_name = ? OR email = ?) AND user_status = 'Active'";
        try (PreparedStatement ps = DbAccess.getConnection().prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                if (!PasswordHasher.verify(password, rs.getString("password_hash"))) return null;
                User u = map(rs);
                return u;
            }
        }
    }

    /** Returns null on success, otherwise an error message to show the user. */
    public static String create(String username, String email, String password, String timezone)
            throws SQLException {
        if (!USERNAME.matcher(username).matches())
        	return "Username must be 3-100 characters (letters, numbers, underscores, hyphens, or single spaces between words).";
        if (email.length() > 254 || !EMAIL.matcher(email).matches())
            return "Please enter a valid email address.";
        if (password.length() < 8 || password.length() > 128)
            return "Password must be 8-128 characters.";
        if (timezone == null || !ZoneId.getAvailableZoneIds().contains(timezone) || timezone.length() > 30)
            timezone = "UTC";

        String sql = "INSERT INTO users (user_name, role, timezone, password_hash, email) VALUES (?, 'User', ?, ?, ?)";
        try (PreparedStatement ps = DbAccess.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, timezone);
            ps.setString(3, PasswordHasher.hash(password));
            ps.setString(4, email);
            ps.executeUpdate();
            return null;
        } 
        catch (SQLIntegrityConstraintViolationException dup) {
            String msg = String.valueOf(dup.getMessage()).toLowerCase();
            int k = msg.lastIndexOf("for key");
            String key = k >= 0 ? msg.substring(k) : msg;
            return key.contains("email") ? "That email is already registered."
                                         : "That username is already taken.";
        }
    }
    
    public static User findById(int id) throws SQLException {
        try (PreparedStatement ps = DbAccess.getConnection().prepareStatement("SELECT * FROM users WHERE user_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }
    
    public static boolean userExists(int userId, Connection connection) {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND user_status = 'Active'";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
        catch (SQLException e) {
            throw new RuntimeException("Find user failed: " + e.getMessage(), e);
        }
    }
    
    public static boolean isAdmin(int userId, Connection connection) {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND role = 'Admin' AND user_status = 'Active'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Admin check failed: " + e.getMessage(), e);
        }
    }
}