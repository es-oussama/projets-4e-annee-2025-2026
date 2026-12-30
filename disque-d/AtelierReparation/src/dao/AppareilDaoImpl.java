package dao;

import Metier.Appareil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppareilDaoImpl implements IAppareilDao {

    @Override
    public Appareil save(Appareil a) {
        String sql = "INSERT INTO appareil(reference, type, marque, modele, description, client_id) VALUES(?,?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.getReference());
            ps.setString(2, a.getType());
            ps.setString(3, a.getMarque());
            ps.setString(4, a.getModele());
            ps.setString(5, a.getDescription());
            if (a.getClientId() != null)
                ps.setInt(6, a.getClientId());
            else
                ps.setNull(6, Types.INTEGER);

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) a.setId(rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return a;
    }

    @Override
    public Appareil update(Appareil a) {
        String sql = "UPDATE appareil SET reference=?, type=?, marque=?, modele=?, description=?, client_id=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, a.getReference());
            ps.setString(2, a.getType());
            ps.setString(3, a.getMarque());
            ps.setString(4, a.getModele());
            ps.setString(5, a.getDescription());
            if (a.getClientId() != null)
                ps.setInt(6, a.getClientId());
            else
                ps.setNull(6, Types.INTEGER);
            ps.setInt(7, a.getId());

            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return a;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM appareil WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Appareil findById(int id) {
        String sql = "SELECT * FROM appareil WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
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
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Appareil> findAll() {
        List<Appareil> list = new ArrayList<>();
        String sql = "SELECT * FROM appareil";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer clientId = (rs.getObject("client_id") == null) ? null : rs.getInt("client_id");
                list.add(Appareil.builder()
                        .id(rs.getInt("id"))
                        .reference(rs.getString("reference"))
                        .type(rs.getString("type"))
                        .marque(rs.getString("marque"))
                        .modele(rs.getString("modele"))
                        .description(rs.getString("description"))
                        .clientId(clientId)
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Appareil> search(String keyword) {
        List<Appareil> list = new ArrayList<>();
        String sql = "SELECT * FROM appareil WHERE reference LIKE ? OR marque LIKE ? OR type LIKE ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Integer clientId = (rs.getObject("client_id") == null) ? null : rs.getInt("client_id");
                list.add(Appareil.builder()
                        .id(rs.getInt("id"))
                        .reference(rs.getString("reference"))
                        .type(rs.getString("type"))
                        .marque(rs.getString("marque"))
                        .modele(rs.getString("modele"))
                        .description(rs.getString("description"))
                        .clientId(clientId)
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
