import java.sql.*;

public class Repository {

    // ── LOAD ────────────────────────────────────────────────
    public Neighborhood[] loadNeighborhoods() {
        try (Connection c = Database.getConnection()) {
            int n;
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM neighborhoods")) {
                rs.next();
                n = rs.getInt(1);
            }
            Neighborhood[] result = new Neighborhood[n];
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM neighborhoods")) {
                int i = 0;
                while (rs.next()) {
                    Neighborhood nb = new Neighborhood(
                            rs.getString("name"), rs.getString("situation"),
                            rs.getInt("population"), rs.getString("danger"),
                            rs.getString("nearest_warehouse"));
                    nb.setRoadOpen(rs.getInt("road_open") == 1);
                    result[i++] = nb;
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DatabaseException("Loading neighborhoods failed", e);
        }
    }

    public ReliefCenter[] loadWarehouses() {
        try (Connection c = Database.getConnection()) {
            int n;
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM warehouses")) {
                rs.next();
                n = rs.getInt(1);
            }
            ReliefCenter[] result = new ReliefCenter[n];
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM warehouses")) {
                int i = 0;
                while (rs.next()) {
                    result[i++] = new ReliefCenter(
                            rs.getString("name"), rs.getInt("food"),
                            rs.getInt("water"), rs.getInt("medical"));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DatabaseException("Loading warehouses failed", e);
        }
    }

    public int loadRequests(Neighborhood[] areas, ResourceRequest[] out) {
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM requests ORDER BY id")) {
            int i = 0;
            while (rs.next() && i < out.length) {
                Neighborhood area = findArea(areas, rs.getString("area_name"));
                if (area == null) throw new DatabaseException("Unknown area in request", null);
                out[i++] = new ResourceRequest(
                        rs.getInt("id"), area, rs.getString("item"),
                        rs.getInt("needed"), rs.getInt("delivered"), rs.getString("sent_from"));
            }
            return i;
        } catch (SQLException e) {
            throw new DatabaseException("Loading requests failed", e);
        }
    }

    // ── SAVE (INSERT OR REPLACE handles both new and existing) ──
    public void saveNeighborhood(Neighborhood n) {
        String sql = "INSERT OR REPLACE INTO neighborhoods VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getName());
            ps.setString(2, n.getSituation());
            ps.setInt(3, n.getPopulation());
            ps.setString(4, n.getDanger());
            ps.setString(5, n.getNearestWarehouse());
            ps.setInt(6, n.isRoadOpen() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Saving neighborhood failed", e);
        }
    }

    public void saveWarehouse(ReliefCenter w) {
        String sql = "INSERT OR REPLACE INTO warehouses VALUES (?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, w.getName());
            ps.setInt(2, w.getFood());
            ps.setInt(3, w.getWater());
            ps.setInt(4, w.getMedical());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Saving warehouse failed", e);
        }
    }

    // Requests need separate save (capture id) and update (by id)
    public void saveRequest(ResourceRequest r) {
        String sql = "INSERT INTO requests(area_name, item, needed, delivered, sent_from) VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getArea().getName());
            ps.setString(2, r.getItem());
            ps.setInt(3, r.getNeeded());
            ps.setInt(4, r.getDelivered());
            ps.setString(5, r.getSentFrom());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Saving request failed", e);
        }
    }

    public void updateRequest(ResourceRequest r) {
        String sql = "UPDATE requests SET delivered=?, sent_from=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getDelivered());
            ps.setString(2, r.getSentFrom());
            ps.setInt(3, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Updating request failed", e);
        }
    }

    private Neighborhood findArea(Neighborhood[] areas, String name) {
        for (Neighborhood a : areas) if (a.getName().equals(name)) return a;
        return null;
    }
}