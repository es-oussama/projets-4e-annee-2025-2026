package dao;

import metier.Reparation;
import metier.Appareil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReparationDAO {
    
    // Méthode pour créer une réparation
    public void creerReparation(Reparation reparation) throws SQLException {
        String sql = "INSERT INTO Reparation (codeUnique, appareil_id, reparateur_id, statut, cout_estime) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, reparation.getCodeUnique());
            stmt.setInt(2, reparation.getAppareilId());
            stmt.setInt(3, reparation.getReparateurId());
            stmt.setString(4, reparation.getStatut());
            stmt.setDouble(5, reparation.getCoutEstime());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        reparation.setId(generatedKeys.getInt(1));
                        System.out.println("✅ Réparation créée avec ID : " + reparation.getId());
                    }
                }
            }
            
            DBConnection.commit();
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors de la création de la réparation : " + e.getMessage());
        }
    }
    
    // Méthode pour changer le statut d'une réparation
    public void changerStatut(int reparationId, String nouveauStatut) throws SQLException {
        String sql = "UPDATE Reparation SET statut = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, reparationId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ Statut de la réparation mis à jour : " + nouveauStatut);
                DBConnection.commit();
            } else {
                System.out.println("⚠️ Aucune réparation trouvée avec l'ID : " + reparationId);
            }
            
        } catch (SQLException e) {
            DBConnection.rollback();
            throw new SQLException("Erreur lors du changement de statut : " + e.getMessage());
        }
    }
    
    // Méthode pour lister les réparations par statut
    public List<Reparation> listerParStatut(String statut) throws SQLException {
        List<Reparation> reparations = new ArrayList<>();
        String sql = "SELECT r.*, a.marque, a.modele FROM Reparation r " +
                    "JOIN Appareil a ON r.appareil_id = a.id " +
                    "WHERE r.statut = ? ORDER BY r.dateCreation DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, statut);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Reparation reparation = mapResultSetToReparation(rs);
                    reparations.add(reparation);
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors du listing des réparations : " + e.getMessage());
        }
        
        return reparations;
    }
    
    // Méthode pour trouver une réparation par code unique
    public Reparation trouverParCode(String codeUnique) throws SQLException {
        String sql = "SELECT r.*, a.marque, a.modele FROM Reparation r " +
                    "JOIN Appareil a ON r.appareil_id = a.id " +
                    "WHERE r.codeUnique = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codeUnique);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReparation(rs);
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche : " + e.getMessage());
        }
        
        return null;
    }
    
    // Méthode pour calculer le total d'une réparation
    public double calculerTotalReparation(int reparationId) throws SQLException {
        String sql = "SELECT " +
                    "r.cout_estime + COALESCE(SUM(rp.quantite * rp.prix_unitaire), 0) AS total " +
                    "FROM Reparation r " +
                    "LEFT JOIN Reparation_Piece rp ON r.id = rp.reparation_id " +
                    "WHERE r.id = ? " +
                    "GROUP BY r.id";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, reparationId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
            
        } catch (SQLException e) {
            throw new SQLException("Erreur lors du calcul du total : " + e.getMessage());
        }
        
        return 0.0;
    }
    
    // Méthode pour mapper un ResultSet vers un objet Reparation
    private Reparation mapResultSetToReparation(ResultSet rs) throws SQLException {
        Reparation reparation = new Reparation();
        reparation.setId(rs.getInt("id"));
        reparation.setCodeUnique(rs.getString("codeUnique"));
        reparation.setDateCreation(rs.getTimestamp("dateCreation"));
        reparation.setStatut(rs.getString("statut"));
        reparation.setAppareilId(rs.getInt("appareil_id"));
        reparation.setReparateurId(rs.getInt("reparateur_id"));
        reparation.setCoutEstime(rs.getDouble("cout_estime"));
        reparation.setCoutFinal(rs.getDouble("cout_final"));
        
        // Informations supplémentaires
        if (rs.getMetaData().getColumnCount() > 8) {
            reparation.setMarqueAppareil(rs.getString("marque"));
            reparation.setModeleAppareil(rs.getString("modele"));
        }
        
        return reparation;
    }
}