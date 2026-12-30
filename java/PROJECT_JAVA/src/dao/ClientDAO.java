package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientDAO {
    
    // Méthode pour ajouter un client (sans classe métier)
    public int ajouterClient(String nom, String prenom, String login, String motDePasse, 
                            String telephone, String photo) throws SQLException {
        
        String sqlUser = "INSERT INTO Utilisateur (nom, prenom, login, motDePasse, type) VALUES (?, ?, ?, ?, 'CLIENT')";
        int clientId = -1;
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // 1. Insérer dans Utilisateur
            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                stmtUser.setString(1, nom);
                stmtUser.setString(2, prenom);
                stmtUser.setString(3, login);
                stmtUser.setString(4, motDePasse);
                
                int rowsAffected = stmtUser.executeUpdate();
                
                if (rowsAffected > 0) {
                    try (ResultSet generatedKeys = stmtUser.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            clientId = generatedKeys.getInt(1);
                            
                            // 2. Insérer dans Client
                            String sqlClient = "INSERT INTO Client (id, telephone, photo) VALUES (?, ?, ?)";
                            try (PreparedStatement stmtClient = conn.prepareStatement(sqlClient)) {
                                stmtClient.setInt(1, clientId);
                                stmtClient.setString(2, telephone);
                                stmtClient.setString(3, photo);
                                stmtClient.executeUpdate();
                            }
                        }
                    }
                }
            }
            
            conn.commit();
            System.out.println("✅ Client ajouté avec ID : " + clientId);
            return clientId;
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de l'ajout du client : " + e.getMessage(), e);
        }
    }
    
    // Méthode pour trouver un client par téléphone (retourne Map)
    public Map<String, Object> trouverParTelephone(String telephone) throws SQLException {
        String sql = "SELECT u.*, c.telephone, c.photo FROM Utilisateur u " +
                    "JOIN Client c ON u.id = c.id " +
                    "WHERE c.telephone = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, telephone);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> client = new HashMap<>();
                    client.put("id", rs.getInt("id"));
                    client.put("nom", rs.getString("nom"));
                    client.put("prenom", rs.getString("prenom"));
                    client.put("login", rs.getString("login"));
                    client.put("motDePasse", rs.getString("motDePasse"));
                    client.put("telephone", rs.getString("telephone"));
                    client.put("photo", rs.getString("photo"));
                    return client;
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche : " + e.getMessage(), e);
        }
        
        return null;
    }
    
    // Méthode pour trouver un client par ID (retourne Map)
    public Map<String, Object> trouverParId(int id) throws SQLException {
        String sql = "SELECT u.*, c.telephone, c.photo FROM Utilisateur u " +
                    "JOIN Client c ON u.id = c.id " +
                    "WHERE u.id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> client = new HashMap<>();
                    client.put("id", rs.getInt("id"));
                    client.put("nom", rs.getString("nom"));
                    client.put("prenom", rs.getString("prenom"));
                    client.put("login", rs.getString("login"));
                    client.put("motDePasse", rs.getString("motDePasse"));
                    client.put("telephone", rs.getString("telephone"));
                    client.put("photo", rs.getString("photo"));
                    return client;
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche : " + e.getMessage(), e);
        }
        
        return null;
    }
    
    // Méthode pour lister tous les clients (retourne List de Maps)
    public List<Map<String, Object>> listerTous() throws SQLException {
        List<Map<String, Object>> clients = new ArrayList<>();
        String sql = "SELECT u.*, c.telephone, c.photo FROM Utilisateur u " +
                    "JOIN Client c ON u.id = c.id " +
                    "ORDER BY u.nom, u.prenom";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> client = new HashMap<>();
                client.put("id", rs.getInt("id"));
                client.put("nom", rs.getString("nom"));
                client.put("prenom", rs.getString("prenom"));
                client.put("login", rs.getString("login"));
                client.put("motDePasse", rs.getString("motDePasse"));
                client.put("telephone", rs.getString("telephone"));
                client.put("photo", rs.getString("photo"));
                clients.add(client);
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors du listing des clients : " + e.getMessage(), e);
        }
        
        return clients;
    }
    
    // Méthode pour mettre à jour un client
    public void mettreAJourClient(int id, String nom, String prenom, String login, 
                                 String motDePasse, String telephone, String photo) throws SQLException {
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // 1. Mettre à jour Utilisateur
            String sqlUser = "UPDATE Utilisateur SET nom = ?, prenom = ?, login = ?, motDePasse = ? WHERE id = ?";
            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUser)) {
                stmtUser.setString(1, nom);
                stmtUser.setString(2, prenom);
                stmtUser.setString(3, login);
                stmtUser.setString(4, motDePasse);
                stmtUser.setInt(5, id);
                stmtUser.executeUpdate();
            }
            
            // 2. Mettre à jour Client
            String sqlClient = "UPDATE Client SET telephone = ?, photo = ? WHERE id = ?";
            try (PreparedStatement stmtClient = conn.prepareStatement(sqlClient)) {
                stmtClient.setString(1, telephone);
                stmtClient.setString(2, photo);
                stmtClient.setInt(3, id);
                stmtClient.executeUpdate();
            }
            
            conn.commit();
            System.out.println("✅ Client mis à jour avec succès.");
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de la mise à jour : " + e.getMessage(), e);
        }
    }
    
    // Méthode pour supprimer un client
    public void supprimerClient(int id) throws SQLException {
        // La suppression se fait en cascade grâce à ON DELETE CASCADE
        String sql = "DELETE FROM Utilisateur WHERE id = ? AND type = 'CLIENT'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                DBConnection.commit();
                System.out.println("✅ Client supprimé avec succès.");
            } else {
                System.out.println("⚠️ Aucun client trouvé avec l'ID : " + id);
            }
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de la suppression : " + e.getMessage(), e);
        }
    }
    
    // Méthode pour obtenir les réparations d'un client
    public List<String> obtenirReparationsClient(int clientId) throws SQLException {
        List<String> reparations = new ArrayList<>();
        String sql = "SELECT r.codeUnique, r.statut, a.marque, a.modele, r.dateCreation " +
                    "FROM Reparation r " +
                    "JOIN Appareil a ON r.appareil_id = a.id " +
                    "WHERE a.client_id = ? " +
                    "ORDER BY r.dateCreation DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, clientId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String info = String.format("Code: %s | Appareil: %s %s | Statut: %s | Date: %s",
                        rs.getString("codeUnique"),
                        rs.getString("marque"),
                        rs.getString("modele"),
                        rs.getString("statut"),
                        rs.getTimestamp("dateCreation"));
                    reparations.add(info);
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération des réparations : " + e.getMessage(), e);
        }
        
        return reparations;
    }
    
    // Méthode pour vérifier si un login existe déjà
    public boolean loginExiste(String login) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utilisateur WHERE login = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, login);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la vérification du login : " + e.getMessage(), e);
        }
        
        return false;
    }
    
    // Méthode pour compter le nombre total de clients
    public int countClients() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Client";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors du comptage : " + e.getMessage(), e);
        }
        
        return 0;
    }
}