package dao;

import Metier.Appareil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppareilDaoImpl implements IAppareilDao {

    @Override
    public Appareil save(Appareil a) {
        String sql = "INSERT INTO appareil(reference, type, marque, modele, description, client_id) " +
                     "VALUES(?,?,?,?,?,?)";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.getReference());
            ps.setString(2, a.getType());
            ps.setString(3, a.getMarque());
            ps.setString(4, a.getModele());
            ps.setString(5, a.getDescription());

            if (a.getClientId() == null) ps.setNull(6, Types.INTEGER);
            else ps.setInt(6, a.getClientId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) a.setId(rs.getInt(1));
            }

            return a;

        } catch (SQLException e) {
            System.out.println("Appareil save() error");
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Appareil update(Appareil a) {
        String sql = "UPDATE appareil SET reference=?, type=?, marque=?, modele=?, description=?, client_id=? " +
                     "WHERE id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, a.getReference());
            ps.setString(2, a.getType());
            ps.setString(3, a.getMarque());
            ps.setString(4, a.getModele());
            ps.setString(5, a.getDescription());

            if (a.getClientId() == null) ps.setNull(6, Types.INTEGER);
            else ps.setInt(6, a.getClientId());

            ps.setInt(7, a.getId());

            ps.executeUpdate();
            return a;

        } catch (SQLException e) {
            System.out.println("Appareil update() error");
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM appareil WHERE id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Appareil delete() error");
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Appareil findById(int id) {
        String sql = "SELECT * FROM appareil WHERE id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;

        } catch (SQLException e) {
            System.out.println("Appareil findById() error");
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Appareil> findAll() {
        String sql = "SELECT * FROM appareil ORDER BY id DESC";
        List<Appareil> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
            return list;

        } catch (SQLException e) {
            System.out.println("Appareil findAll() error");
            e.printStackTrace();
            return list;
        }
    }

    @Override
    public List<Appareil> search(String keyword) {
        String kw = (keyword == null) ? "" : keyword.trim();
        String sql = "SELECT * FROM appareil " +
                     "WHERE reference LIKE ? OR type LIKE ? OR marque LIKE ? OR modele LIKE ? " +
                     "ORDER BY id DESC";

        List<Appareil> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String like = "%" + kw + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }

            return list;

        } catch (SQLException e) {
            System.out.println("Appareil search() error");
            e.printStackTrace();
            return list;
        }
    }

    private Appareil map(ResultSet rs) throws SQLException {
        Integer clientId = (rs.getObject("client_id") == null) ? null : rs.getInt("client_id");

        return Appareil.builder()
                .id(rs.getInt("id"))
                .reference(rs.getString("reference"))
                .type(rs.getString("type"))
                .marque(rs.getString("marque"))
                .modele(rs.getString("modele"))
                .description(rs.getString("description"))
                .clientId(clientId)
                .build();
    }
}
