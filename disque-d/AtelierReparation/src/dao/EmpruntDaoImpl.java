package dao;

import Metier.Emprunt;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmpruntDaoImpl implements IEmpruntDao {

    private Emprunt map(ResultSet rs) throws SQLException {
        Date dRet = rs.getDate("date_retour");
        LocalDate dateRetour = (dRet != null) ? dRet.toLocalDate() : null;

        return Emprunt.builder()
                .id(rs.getInt("id"))
                .reparationId(rs.getInt("reparation_id"))
                .montant(rs.getDouble("montant"))
                .emprunteDe(rs.getString("emprunte_de"))
                .empruntePar(rs.getString("emprunte_par"))
                .dateEmprunt(rs.getDate("date_emprunt").toLocalDate())
                .dateRetour(dateRetour)
                .etat(rs.getString("etat"))
                .build();
    }

    @Override
    public Emprunt save(Emprunt e) {
        String sql = "INSERT INTO emprunt(reparation_id, montant, emprunte_de, emprunte_par, date_emprunt, date_retour, etat) " +
                     "VALUES(?,?,?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, e.getReparationId());
            ps.setDouble(2, e.getMontant());
            ps.setString(3, e.getEmprunteDe());
            ps.setString(4, e.getEmpruntePar());
            ps.setDate(5, Date.valueOf(e.getDateEmprunt()));
            if (e.getDateRetour() != null)
                ps.setDate(6, Date.valueOf(e.getDateRetour()));
            else
                ps.setNull(6, Types.DATE);
            ps.setString(7, e.getEtat());

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) e.setId(rs.getInt(1));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return e;
    }

    @Override
    public Emprunt update(Emprunt e) {
        String sql = "UPDATE emprunt SET reparation_id=?, montant=?, emprunte_de=?, emprunte_par=?, date_emprunt=?, date_retour=?, etat=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, e.getReparationId());
            ps.setDouble(2, e.getMontant());
            ps.setString(3, e.getEmprunteDe());
            ps.setString(4, e.getEmpruntePar());
            ps.setDate(5, Date.valueOf(e.getDateEmprunt()));
            if (e.getDateRetour() != null)
                ps.setDate(6, Date.valueOf(e.getDateRetour()));
            else
                ps.setNull(6, Types.DATE);
            ps.setString(7, e.getEtat());
            ps.setInt(8, e.getId());

            ps.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return e;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM emprunt WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    @Override
    public Emprunt findById(int id) {
        String sql = "SELECT * FROM emprunt WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Emprunt> findAll() {
        List<Emprunt> list = new ArrayList<>();
        String sql = "SELECT * FROM emprunt";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Emprunt> findByEtat(String etat) {
        List<Emprunt> list = new ArrayList<>();
        String sql = "SELECT * FROM emprunt WHERE etat=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, etat);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
