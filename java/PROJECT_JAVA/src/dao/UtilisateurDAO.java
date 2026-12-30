package dao;

import metier.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {
    
    // Méthode pour ajouter un utilisateur
    public void ajouterUtilisateur(Utilisateur utilisateur) throws SQLException {
        String sql = "INSERT INTO Utilisateur (nom, prenom, login, motDePasse, type) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, utilisateur.getNom());
            stmt.setString(2, utilisateur.getPrenom());
            stmt.setString(3, utilisateur.getLogin());
            stmt.setString(4, utilisateur.getMotDePasse());
            stmt.setString(5, utilisateur.getType());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        utilisateur.setId(generatedKeys.getInt(1));
                        System.out.println("✅ Utilisateur ajouté avec ID : " + utilisateur.getId());
                    }
                }
            }
            
            DBConnection.commit();
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de l'ajout de l'utilisateur : " + e.getMessage());
        }
    }
    
    // Méthode pour trouver un utilisateur par login
    public Utilisateur trouverParLogin(String login) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE login = ?";
        Utilisateur utilisateur = null;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, login);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    utilisateur = mapResultSetToUtilisateur(rs);
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche par login : " + e.getMessage());
        }
        
        return utilisateur;
    }
    
    // Méthode pour authentifier un utilisateur
    public boolean authentifier(String login, String motDePasse) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utilisateur WHERE login = ? AND motDePasse = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, login);
            stmt.setString(2, motDePasse);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de l'authentification : " + e.getMessage());
        }
        
        return false;
    }
    
    // Méthode pour lister tous les utilisateurs
    public List<Utilisateur> listerTous() throws SQLException {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM Utilisateur ORDER BY nom, prenom";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                utilisateurs.add(mapResultSetToUtilisateur(rs));
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors du listing des utilisateurs : " + e.getMessage());
        }
        
        return utilisateurs;
    }
    
    // Méthode pour mettre à jour un utilisateur
    public void mettreAJour(Utilisateur utilisateur) throws SQLException {
        String sql = "UPDATE Utilisateur SET nom = ?, prenom = ?, login = ?, motDePasse = ?, type = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, utilisateur.getNom());
            stmt.setString(2, utilisateur.getPrenom());
            stmt.setString(3, utilisateur.getLogin());
            stmt.setString(4, utilisateur.getMotDePasse());
            stmt.setString(5, utilisateur.getType());
            stmt.setInt(6, utilisateur.getId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Utilisateur mis à jour avec succès.");
                DBConnection.commit();
            } else {
                System.out.println("⚠️ Aucun utilisateur trouvé avec l'ID : " + utilisateur.getId());
            }
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de la mise à jour : " + e.getMessage());
        }
    }
    
    // Méthode pour supprimer un utilisateur
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM Utilisateur WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Utilisateur supprimé avec succès.");
                DBConnection.commit();
            } else {
                System.out.println("⚠️ Aucun utilisateur trouvé avec l'ID : " + id);
            }
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de la suppression : " + e.getMessage());
        }
    }
    
    // Méthode pour mapper un ResultSet vers un objet Utilisateur
    private Utilisateur mapResultSetToUtilisateur(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(rs.getInt("id"));
        utilisateur.setNom(rs.getString("nom"));
        utilisateur.setPrenom(rs.getString("prenom"));
        utilisateur.setLogin(rs.getString("login"));
        utilisateur.setMotDePasse(rs.getString("motDePasse"));
        utilisateur.setType(rs.getString("type"));
        return utilisateur;
    }
}