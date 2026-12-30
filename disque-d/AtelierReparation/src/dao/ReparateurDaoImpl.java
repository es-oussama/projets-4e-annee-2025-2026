package dao;

import Metier.Reparateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReparateurDaoImpl implements IReparateurDao {

    @Override
    public Reparateur findByLoginAndPassword(String login, String password) {
        String sql = "SELECT * FROM reparateur WHERE login=? AND mot_de_passe=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, password);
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
}
