package dao;

import Metier.ReparationDossier;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReparationDaoImpl implements IReparationDao {

    private ReparationDossier map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int appareilId = rs.getInt("appareil_id");
        int clientId = rs.getInt("client_id");
        int reparateurId = rs.getInt("reparateur_id");
        LocalDate dateDepot = rs.getDate("date_depot").toLocalDate();
        Date dRet = rs.getDate("date_retrait");
        LocalDate dateRetrait = (dRet != null) ? dRet.toLocalDate() : null;
        String etat = rs.getString("etat");
        double cout = rs.getDouble("cout");
        String commentaire = rs.getString("commentaire");
        String codeSuivi;
        try {
            codeSuivi = rs.getString("code_suivi");
        } catch (SQLException ex) {
            codeSuivi = null;
        }

        return ReparationDossier.builder()
                .id(id)
                .appareilId(appareilId)
                .clientId(clientId)
                .reparateurId(reparateurId)
                .dateDepot(dateDepot)
                .dateRetrait(dateRetrait)
                .etat(etat)
                .cout(cout)
                .commentaire(commentaire)
                .codeSuivi(codeSuivi)
                .build();
    }

    @Override
    public ReparationDossier save(ReparationDossier r) {
        String sql = "INSERT INTO reparation(appareil_id, client_id, reparateur_id, date_depot, date_retrait, etat, cout, commentaire, code_suivi) " +
                     "VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, r.getAppareilId());
            ps.setInt(2, r.getClientId());
            ps.setInt(3, r.getReparateurId());
            ps.setDate(4, Date.valueOf(r.getDateDepot()));
            if (r.getDateRetrait() != null)
                ps.setDate(5, Date.valueOf(r.getDateRetrait()));
            else
                ps.setNull(5, Types.DATE);
            ps.setString(6, r.getEtat());
            ps.setDouble(7, r.getCout());
            ps.setString(8, r.getCommentaire());
            ps.setString(9, r.getCodeSuivi());

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) r.setId(rs.getInt(1));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return r;
    }

    @Override
    public ReparationDossier update(ReparationDossier r) {
        String sql = "UPDATE reparation SET appareil_id=?, client_id=?, reparateur_id=?, date_depot=?, date_retrait=?, etat=?, cout=?, commentaire=?, code_suivi=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, r.getAppareilId());
            ps.setInt(2, r.getClientId());
            ps.setInt(3, r.getReparateurId());
            ps.setDate(4, Date.valueOf(r.getDateDepot()));
            if (r.getDateRetrait() != null)
                ps.setDate(5, Date.valueOf(r.getDateRetrait()));
            else
                ps.setNull(5, Types.DATE);
            ps.setString(6, r.getEtat());
            ps.setDouble(7, r.getCout());
            ps.setString(8, r.getCommentaire());
            ps.setString(9, r.getCodeSuivi());
            ps.setInt(10, r.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return r;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM reparation WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public ReparationDossier findById(int id) {
        String sql = "SELECT * FROM reparation WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<ReparationDossier> findAll() {
        List<ReparationDossier> list = new ArrayList<>();
        String sql = "SELECT * FROM reparation";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ReparationDossier> findByEtat(String etat) {
        List<ReparationDossier> list = new ArrayList<>();
        String sql = "SELECT * FROM reparation WHERE etat=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, etat);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ReparationDossier> findByReparateur(int reparateurId) {
        List<ReparationDossier> list = new ArrayList<>();
        String sql = "SELECT * FROM reparation WHERE reparateur_id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, reparateurId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ReparationDossier> findByCodeSuivi(String codeSuivi) {
        List<ReparationDossier> list = new ArrayList<>();
        String sql = "SELECT * FROM reparation WHERE code_suivi=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, codeSuivi);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
