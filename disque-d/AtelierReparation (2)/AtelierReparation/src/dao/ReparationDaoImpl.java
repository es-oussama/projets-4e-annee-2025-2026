package dao;

import Metier.ReparationDossier;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReparationDaoImpl implements IReparationDao {

    @Override
    public ReparationDossier save(ReparationDossier r) {
        String sql = """
                INSERT INTO reparation
                (appareil_id, client_id, reparateur_id, date_depot, etat, commentaire, code_suivi)
                VALUES (?,?,?,?,?,?,?)
                """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps =
                     cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, r.getAppareilId());
            ps.setInt(2, r.getClientId());
            ps.setInt(3, r.getReparateurId());
            ps.setDate(4, Date.valueOf(r.getDateDepot()));
            ps.setString(5, r.getEtat());
            ps.setString(6, r.getCommentaire());
            ps.setString(7, r.getCodeSuivi());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) r.setId(rs.getInt(1));
            return r;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ReparationDossier update(ReparationDossier r) {
        String sql = """
                UPDATE reparation
                SET date_retrait=?, etat=?, cout=?
                WHERE id=?
                """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setDate(1,
                    r.getDateRetrait() != null
                            ? Date.valueOf(r.getDateRetrait())
                            : null);
            ps.setString(2, r.getEtat());
            ps.setDouble(3, r.getCout());
            ps.setInt(4, r.getId());
            ps.executeUpdate();
            return r;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ReparationDossier findById(int id) {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps =
                     cn.prepareStatement("SELECT * FROM reparation WHERE id=?")) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ReparationDossier findByCodeSuivi(String code) {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps =
                     cn.prepareStatement("SELECT * FROM reparation WHERE code_suivi=?")) {

            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<ReparationDossier> findAll() {
        List<ReparationDossier> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs =
                     st.executeQuery("SELECT * FROM reparation ORDER BY id DESC")) {

            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ReparationDossier> findByEtat(String etat) {
        List<ReparationDossier> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps =
                     cn.prepareStatement("SELECT * FROM reparation WHERE etat=?")) {

            ps.setString(1, etat);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<ReparationDossier> findByReparateur(int repId) {
        List<ReparationDossier> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps =
                     cn.prepareStatement("SELECT * FROM reparation WHERE reparateur_id=?")) {

            ps.setInt(1, repId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private ReparationDossier map(ResultSet rs) throws SQLException {
        return ReparationDossier.builder()
                .id(rs.getInt("id"))
                .appareilId(rs.getInt("appareil_id"))
                .clientId(rs.getInt("client_id"))
                .reparateurId(rs.getInt("reparateur_id"))
                .dateDepot(rs.getDate("date_depot").toLocalDate())
                .dateRetrait(
                        rs.getDate("date_retrait") != null
                                ? rs.getDate("date_retrait").toLocalDate()
                                : null)
                .etat(rs.getString("etat"))
                .cout(rs.getDouble("cout"))
                .commentaire(rs.getString("commentaire"))
                .codeSuivi(rs.getString("code_suivi"))
                .build();
    }

	@Override
	public boolean delete(int id) {
		// TODO Auto-generated method stub
		return false;
	}
}
