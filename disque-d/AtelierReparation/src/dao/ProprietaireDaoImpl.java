package dao;

import Metier.Proprietaire;

import java.sql.*;

public class ProprietaireDaoImpl implements IProprietaireDao {

    @Override
    public Proprietaire findByLoginAndPassword(String login, String password) {
        String sql = "SELECT * FROM proprietaire WHERE login=? AND mot_de_passe=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Proprietaire.builder()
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
    public Proprietaire save(Proprietaire p) {
        String sql = "INSERT INTO proprietaire(nom, login, mot_de_passe, telephone) VALUES(?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getLogin());
            ps.setString(3, p.getMotDePasse());
            ps.setString(4, p.getTelephone());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) p.setId(rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return p;
    }
}
