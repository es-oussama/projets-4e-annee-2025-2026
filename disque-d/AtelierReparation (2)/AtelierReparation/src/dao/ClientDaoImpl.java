package dao;

import Metier.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDaoImpl implements IClientDao {

    @Override
    public Client save(Client c) {
        // Try with reparateur_id (newer schema)
        String sqlWithRep = "INSERT INTO client(nom, telephone, adresse, reparateur_id) VALUES (?,?,?,?)";
        String sqlWithoutRep = "INSERT INTO client(nom, telephone, adresse) VALUES (?,?,?)";

        Connection cn = DBConnection.getConnection();
        if (cn == null) return null;

        try (PreparedStatement ps = cn.prepareStatement(sqlWithRep, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getAdresse());
            
            if (c.getReparateurId() == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, c.getReparateurId());
            
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
            return c;

        } catch (SQLException e) {
            // Fallback if column doesn't exist
            try (PreparedStatement ps2 = cn.prepareStatement(sqlWithoutRep, Statement.RETURN_GENERATED_KEYS)) {
                ps2.setString(1, c.getNom());
                ps2.setString(2, c.getTelephone());
                ps2.setString(3, c.getAdresse());
                ps2.executeUpdate();

                ResultSet rs2 = ps2.getGeneratedKeys();
                if (rs2.next()) c.setId(rs2.getInt(1));
                return c;

            } catch (SQLException ex) {
                ex.printStackTrace();
                return null;
            }
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public Client update(Client c) {
        String sql = "UPDATE client SET nom=?, telephone=?, adresse=?, reparateur_id=? WHERE id=?";

        Connection cn = DBConnection.getConnection();
        if (cn == null) return null;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getAdresse());
            
            if (c.getReparateurId() == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, c.getReparateurId());
            
            ps.setInt(5, c.getId());
            ps.executeUpdate();
            return c;

        } catch (SQLException e) {
            // Fallback without reparateur_id
            String sqlOld = "UPDATE client SET nom=?, telephone=?, adresse=? WHERE id=?";
            try (PreparedStatement ps2 = cn.prepareStatement(sqlOld)) {
                ps2.setString(1, c.getNom());
                ps2.setString(2, c.getTelephone());
                ps2.setString(3, c.getAdresse());
                ps2.setInt(4, c.getId());
                ps2.executeUpdate();
                return c;
            } catch (SQLException ex) {
                ex.printStackTrace();
                return null;
            }
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public boolean delete(int id) {
        Connection cn = DBConnection.getConnection();
        if (cn == null) return false;

        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM client WHERE id=?")) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public Client findById(int id) {
        Connection cn = DBConnection.getConnection();
        if (cn == null) return null;

        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM client WHERE id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Integer repId = (rs.getObject("reparateur_id") == null) ? null : rs.getInt("reparateur_id");
                return Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .adresse(rs.getString("adresse"))
                        .reparateurId(repId)
                        .build();
            }
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public List<Client> findAll() {
        List<Client> list = new ArrayList<>();

        Connection cn = DBConnection.getConnection();
        if (cn == null) return list;

        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM client ORDER BY id DESC")) {

            while (rs.next()) {
                Integer repId = (rs.getObject("reparateur_id") == null) ? null : rs.getInt("reparateur_id");
                list.add(Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .adresse(rs.getString("adresse"))
                        .reparateurId(repId)
                        .build());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
        return list;
    }

    @Override
    public List<Client> searchByName(String keyword) {
        List<Client> list = new ArrayList<>();

        Connection cn = DBConnection.getConnection();
        if (cn == null) return list;

        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM client WHERE nom LIKE ?")) {

            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Integer repId = (rs.getObject("reparateur_id") == null) ? null : rs.getInt("reparateur_id");
                list.add(Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .adresse(rs.getString("adresse"))
                        .reparateurId(repId)
                        .build());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
        return list;
    }

    @Override
    public List<Client> findByReparateur(int reparateurId) {
        List<Client> list = new ArrayList<>();
        Connection cn = DBConnection.getConnection();
        if (cn == null) return list;

        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM client WHERE reparateur_id = ? ORDER BY id DESC")) {
            ps.setInt(1, reparateurId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Integer repId = (rs.getObject("reparateur_id") == null) ? null : rs.getInt("reparateur_id");
                list.add(Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .adresse(rs.getString("adresse"))
                        .reparateurId(repId)
                        .build());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
        return list;
    }

    @Override
    public List<Client> findByReparateurOrGlobal(int reparateurId) {
        List<Client> list = new ArrayList<>();
        Connection cn = DBConnection.getConnection();
        if (cn == null) return list;

        // Get clients added by this reparateur OR global clients (reparateur_id IS NULL)
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT * FROM client WHERE reparateur_id = ? OR reparateur_id IS NULL ORDER BY id DESC")) {
            ps.setInt(1, reparateurId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Integer repId = (rs.getObject("reparateur_id") == null) ? null : rs.getInt("reparateur_id");
                list.add(Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .adresse(rs.getString("adresse"))
                        .reparateurId(repId)
                        .build());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
        return list;
    }
}