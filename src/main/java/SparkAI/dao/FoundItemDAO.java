package SparkAI.dao;

import SparkAI.config.DatabaseConfig;
import SparkAI.model.FoundItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoundItemDAO {

    public boolean create(FoundItem item) {
        String sql = "INSERT INTO found_items (user_id,title,category,description,location,date_found,image_path) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getTitle());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getLocation());
            ps.setDate(6, Date.valueOf(item.getDateFound()));
            ps.setString(7, item.getImagePath());
            if (ps.executeUpdate() > 0) {
                ResultSet k = ps.getGeneratedKeys();
                if (k.next()) item.setId(k.getInt(1));
                return true;
            }
        } catch (SQLException e) { System.err.println("[FoundItemDAO] create: " + e.getMessage()); }
        return false;
    }

    public List<FoundItem> getAll() {
        List<FoundItem> list = new ArrayList<>();
        String sql = "SELECT f.*, u.full_name FROM found_items f JOIN users u ON f.user_id=u.id ORDER BY f.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[FoundItemDAO] getAll: " + e.getMessage()); }
        return list;
    }

    public List<FoundItem> searchByKeyword(String keyword) {
        List<FoundItem> list = new ArrayList<>();
        String sql = "SELECT f.*, u.full_name FROM found_items f JOIN users u ON f.user_id=u.id " +
                     "WHERE f.title LIKE ? OR f.description LIKE ? OR f.category LIKE ? OR f.location LIKE ? " +
                     "ORDER BY f.created_at DESC";
        String kw = "%" + keyword + "%";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setString(3, kw); ps.setString(4, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[FoundItemDAO] search: " + e.getMessage()); }
        return list;
    }

    public List<FoundItem> getByUser(int userId) {
        List<FoundItem> list = new ArrayList<>();
        String sql = "SELECT f.*, u.full_name FROM found_items f JOIN users u ON f.user_id=u.id WHERE f.user_id=? ORDER BY f.created_at DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[FoundItemDAO] getByUser: " + e.getMessage()); }
        return list;
    }

    public boolean updateStatus(int id, FoundItem.Status status) {
        String sql = "UPDATE found_items SET status=? WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name()); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[FoundItemDAO] updateStatus: " + e.getMessage()); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM found_items WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[FoundItemDAO] delete: " + e.getMessage()); }
        return false;
    }

    private FoundItem map(ResultSet rs) throws SQLException {
        FoundItem i = new FoundItem();
        i.setId(rs.getInt("id"));
        i.setUserId(rs.getInt("user_id"));
        i.setTitle(rs.getString("title"));
        i.setCategory(rs.getString("category"));
        i.setDescription(rs.getString("description"));
        i.setLocation(rs.getString("location"));
        Date d = rs.getDate("date_found");
        if (d != null) i.setDateFound(d.toLocalDate());
        i.setStatus(FoundItem.Status.valueOf(rs.getString("status")));
        i.setImagePath(rs.getString("image_path"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) i.setCreatedAt(ts.toLocalDateTime());
        try { i.setReporterName(rs.getString("full_name")); } catch (SQLException ignored) {}
        return i;
    }
}
