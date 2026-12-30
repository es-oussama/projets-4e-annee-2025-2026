package dao;

import Metier.Emprunt;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmpruntDaoImpl implements IEmpruntDao {

    @Override
    public Emprunt save(Emprunt e) {
        // Try with reparateur_id (newer schema)
        String sqlWithRep = "INSERT INTO emprunt(reparation_id, montant, emprunte_de, emprunte_par, date_emprunt, date_retour, etat, reparateur_id) " +
                     "VALUES(?,?,?,?,?,?,?,?)";
        String sqlWithoutRep = "INSERT INTO emprunt(reparation_id, montant, emprunte_de, emprunte_par, date_emprunt, date_retour, etat) " +
                     "VALUES(?,?,?,?,?,?,?)";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlWithRep, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, e.getReparationId());
            ps.setDouble(2, e.getMontant());
            ps.setString(3, e.getEmprunteDe());
            ps.setString(4, e.getEmpruntePar());
            ps.setDate(5, Date.valueOf(e.getDateEmprunt()));
            if (e.getDateRetour() == null) ps.setNull(6, Types.DATE);
            else ps.setDate(6, Date.valueOf(e.getDateRetour()));
            ps.setString(7, e.getEtat());
            
            if (e.getReparateurId() == null) ps.setNull(8, Types.INTEGER);
            else ps.setInt(8, e.getReparateurId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) e.setId(rs.getInt(1));
            }

            return e;

        } catch (SQLException ex) {
            // Fallback without reparateur_id
            try (Connection cn = DBConnection.getConnection();
                 PreparedStatement ps2 = cn.prepareStatement(sqlWithoutRep, Statement.RETURN_GENERATED_KEYS)) {

                ps2.setInt(1, e.getReparationId());
                ps2.setDouble(2, e.getMontant());
                ps2.setString(3, e.getEmprunteDe());
                ps2.setString(4, e.getEmpruntePar());
                ps2.setDate(5, Date.valueOf(e.getDateEmprunt()));
                if (e.getDateRetour() == null) ps2.setNull(6, Types.DATE);
                else ps2.setDate(6, Date.valueOf(e.getDateRetour()));
                ps2.setString(7, e.getEtat());

                ps2.executeUpdate();

                try (ResultSet rs2 = ps2.getGeneratedKeys()) {
                    if (rs2.next()) e.setId(rs2.getInt(1));
                }

                return e;

            } catch (SQLException ex2) {
                System.out.println("Emprunt save() error");
                ex2.printStackTrace();
                return null;
            }
        }
    }

    @Override
    public Emprunt update(Emprunt e) {
        String sql = "UPDATE emprunt SET reparation_id=?, montant=?, emprunte_de=?, emprunte_par=?, date_emprunt=?, date_retour=?, etat=? " +
                     "WHERE id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, e.getReparationId());
            ps.setDouble(2, e.getMontant());
            ps.setString(3, e.getEmprunteDe());
            ps.setString(4, e.getEmpruntePar());
            ps.setDate(5, Date.valueOf(e.getDateEmprunt()));

            if (e.getDateRetour() == null) ps.setNull(6, Types.DATE);
            else ps.setDate(6, Date.valueOf(e.getDateRetour()));

            ps.setString(7, e.getEtat());
            ps.setInt(8, e.getId());

            ps.executeUpdate();
            return e;

        } catch (SQLException ex) {
            System.out.println("Emprunt update() error");
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM emprunt WHERE id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            System.out.println("Emprunt delete() error");
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public Emprunt findById(int id) {
        String sql = "SELECT * FROM emprunt WHERE id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;

        } catch (SQLException ex) {
            System.out.println("Emprunt findById() error");
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Emprunt> findAll() {
        String sql = "SELECT * FROM emprunt ORDER BY id DESC";
        List<Emprunt> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
            return list;

        } catch (SQLException ex) {
            System.out.println("Emprunt findAll() error");
            ex.printStackTrace();
            return list;
        }
    }

    @Override
    public List<Emprunt> findByEtat(String etat) {
        String sql = "SELECT * FROM emprunt WHERE etat=? ORDER BY id DESC";
        List<Emprunt> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, etat);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;

        } catch (SQLException ex) {
            System.out.println("Emprunt findByEtat() error");
            ex.printStackTrace();
            return list;
        }
    }

    private Emprunt map(ResultSet rs) throws SQLException {
        LocalDate dEmp = rs.getDate("date_emprunt").toLocalDate();

        Date dr = rs.getDate("date_retour");
        LocalDate dRet = (dr != null) ? dr.toLocalDate() : null;

        Integer repId = null;
        try {
            Object obj = rs.getObject("reparateur_id");
            if (obj != null) repId = rs.getInt("reparateur_id");
        } catch (SQLException ignored) {
            // Column might not exist
        }

        return Emprunt.builder()
                .id(rs.getInt("id"))
                .reparationId(rs.getInt("reparation_id"))
                .montant(rs.getDouble("montant"))
                .emprunteDe(rs.getString("emprunte_de"))
                .empruntePar(rs.getString("emprunte_par"))
                .dateEmprunt(dEmp)
                .dateRetour(dRet)
                .etat(rs.getString("etat"))
                .reparateurId(repId)
                .build();
    }
}
