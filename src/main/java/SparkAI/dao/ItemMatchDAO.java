package SparkAI.dao;

import SparkAI.config.DatabaseConfig;
import SparkAI.model.ItemMatch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemMatchDAO {

    public boolean create(ItemMatch m) {
        String sql = "INSERT INTO item_matches (lost_item_id,found_item_id,score) VALUES (?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getLostItemId()); ps.setInt(2, m.getFoundItemId()); ps.setInt(3, m.getScore());
            if (ps.executeUpdate() > 0) {
                ResultSet k = ps.getGeneratedKeys();
                if (k.next()) m.setId(k.getInt(1));
                return true;
            }
        } catch (SQLException e) { System.err.println("[ItemMatchDAO] create: " + e.getMessage()); }
        return false;
    }

    public List<ItemMatch> getAll() {
        List<ItemMatch> list = new ArrayList<>();
        String sql = "SELECT m.*, l.title as lt, f.title as ft FROM item_matches m " +
                     "JOIN lost_items l ON m.lost_item_id=l.id " +
                     "JOIN found_items f ON m.found_item_id=f.id ORDER BY m.score DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("[ItemMatchDAO] getAll: " + e.getMessage()); }
        return list;
    }

    public boolean updateStatus(int id, ItemMatch.Status status) {
        String sql = "UPDATE item_matches SET status=? WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name()); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[ItemMatchDAO] updateStatus: " + e.getMessage()); }
        return false;
    }

    public boolean matchExists(int lostId, int foundId) {
        String sql = "SELECT id FROM item_matches WHERE lost_item_id=? AND found_item_id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, lostId); ps.setInt(2, foundId);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    private ItemMatch map(ResultSet rs) throws SQLException {
        ItemMatch m = new ItemMatch();
        m.setId(rs.getInt("id"));
        m.setLostItemId(rs.getInt("lost_item_id"));
        m.setFoundItemId(rs.getInt("found_item_id"));
        m.setScore(rs.getInt("score"));
        m.setStatus(ItemMatch.Status.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) m.setCreatedAt(ts.toLocalDateTime());
        try { m.setLostTitle(rs.getString("lt")); m.setFoundTitle(rs.getString("ft")); }
        catch (SQLException ignored) {}
        return m;
    }
}
