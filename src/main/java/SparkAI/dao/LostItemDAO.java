package SparkAI.dao;

import SparkAI.config.DatabaseConfig;
import SparkAI.model.LostItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LostItemDAO {

    public boolean create(LostItem item) {
        String sql = "INSERT INTO lost_items (user_id,title,category,description,location,date_lost,image_path) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getTitle());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getLocation());
            ps.setDate(6, Date.valueOf(item.getDateLost()));
            ps.setString(7, item.getImagePath());
            if (ps.executeUpdate() > 0) {
                ResultSet k = ps.getGeneratedKeys();
                if (k.next()) item.setId(k.getInt(1));
                return true;
            }
        } catch (SQLException e) { System.err.println("[LostItemDAO] create: " + e.getMessage()); }
        return false;
    }

    public List<LostItem> getAll() {
        List<LostItem> list = new ArrayList<>();
        String sql = "SELECT l.*, u.full_name FROM lost_items l JOIN users u ON l.user_id=u.id ORDER BY l.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[LostItemDAO] getAll: " + e.getMessage()); }
        return list;
    }

    public List<LostItem> searchByKeyword(String keyword) {
        List<LostItem> list = new ArrayList<>();
        String sql = "SELECT l.*, u.full_name FROM lost_items l JOIN users u ON l.user_id=u.id " +
                     "WHERE l.title LIKE ? OR l.description LIKE ? OR l.category LIKE ? OR l.location LIKE ? " +
                     "ORDER BY l.created_at DESC";
        String kw = "%" + keyword + "%";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setString(3, kw); ps.setString(4, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[LostItemDAO] search: " + e.getMessage()); }
        return list;
    }

    public List<LostItem> getByUser(int userId) {
        List<LostItem> list = new ArrayList<>();
        String sql = "SELECT l.*, u.full_name FROM lost_items l JOIN users u ON l.user_id=u.id WHERE l.user_id=? ORDER BY l.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[LostItemDAO] getByUser: " + e.getMessage()); }
        return list;
    }

    public boolean updateStatus(int id, LostItem.Status status) {
        String sql = "UPDATE lost_items SET status=? WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name()); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[LostItemDAO] updateStatus: " + e.getMessage()); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM lost_items WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[LostItemDAO] delete: " + e.getMessage()); }
        return false;
    }

    private LostItem map(ResultSet rs) throws SQLException {
        LostItem i = new LostItem();
        i.setId(rs.getInt("id"));
        i.setUserId(rs.getInt("user_id"));
        i.setTitle(rs.getString("title"));
        i.setCategory(rs.getString("category"));
        i.setDescription(rs.getString("description"));
        i.setLocation(rs.getString("location"));
        Date d = rs.getDate("date_lost");
        if (d != null) i.setDateLost(d.toLocalDate());
        i.setStatus(LostItem.Status.valueOf(rs.getString("status")));
        i.setImagePath(rs.getString("image_path"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) i.setCreatedAt(ts.toLocalDateTime());
        try { i.setReporterName(rs.getString("full_name")); } catch (SQLException ignored) {}
        return i;
    }
}
