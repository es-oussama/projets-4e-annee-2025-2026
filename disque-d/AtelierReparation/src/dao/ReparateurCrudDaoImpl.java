package dao;

import Metier.Reparateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReparateurCrudDaoImpl implements IReparateurCrudDao {

    @Override
    public Reparateur save(Reparateur r) {
        String sql = "INSERT INTO reparateur(nom, login, mot_de_passe, telephone) VALUES(?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, r.getNom());
            ps.setString(2, r.getLogin());
            ps.setString(3, r.getMotDePasse());
            ps.setString(4, r.getTelephone());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) r.setId(rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return r;
    }

    @Override
    public Reparateur update(Reparateur r) {
        String sql = "UPDATE reparateur SET nom=?, login=?, mot_de_passe=?, telephone=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, r.getNom());
            ps.setString(2, r.getLogin());
            ps.setString(3, r.getMotDePasse());
            ps.setString(4, r.getTelephone());
            ps.setInt(5, r.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return r;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM reparateur WHERE id=?";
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
    public Reparateur findById(int id) {
        String sql = "SELECT * FROM reparateur WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Reparateur.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .login(rs.getString("login"))
                        .motDePasse(rs.getString("mot_de_passe"))
                        .telephone(rs.getString("telephone"))
                        .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Reparateur> findAll() {
        List<Reparateur> list = new ArrayList<>();
        String sql = "SELECT * FROM reparateur";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(Reparateur.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .login(rs.getString("login"))
                        .motDePasse(rs.getString("mot_de_passe"))
                        .telephone(rs.getString("telephone"))
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Reparateur> searchByName(String keyword) {
        List<Reparateur> list = new ArrayList<>();
        String sql = "SELECT * FROM reparateur WHERE nom LIKE ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(Reparateur.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .login(rs.getString("login"))
                        .motDePasse(rs.getString("mot_de_passe"))
                        .telephone(rs.getString("telephone"))
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
