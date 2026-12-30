package dao;

import Metier.CaisseOperation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CaisseOperationDaoImpl implements ICaisseOperationDao {

    private CaisseOperation map(ResultSet rs) throws SQLException {
        Integer repId = (rs.getObject("reparateur_id") == null) ? null : rs.getInt("reparateur_id");
        return CaisseOperation.builder()
                .id(rs.getInt("id"))
                .dateOperation(rs.getDate("date_operation").toLocalDate())
                .typeOperation(rs.getString("type_operation"))
                .montant(rs.getDouble("montant"))
                .description(rs.getString("description"))
                .reparateurId(repId)
                .build();
    }

    @Override
    public CaisseOperation save(CaisseOperation c) {
        // First try: insert including reparateur_id (newer schema)
        String sqlWithRep = "INSERT INTO caisse_operation(date_operation, type_operation, montant, description, reparateur_id) VALUES(?,?,?,?,?)";
        String sqlWithoutRep = "INSERT INTO caisse_operation(date_operation, type_operation, montant, description) VALUES(?,?,?,?)";

        Connection cn = DBConnection.getConnection();
        if (cn == null) return null;

        try (PreparedStatement ps = cn.prepareStatement(sqlWithRep, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDate(1, Date.valueOf(c.getDateOperation()));
            ps.setString(2, c.getTypeOperation());
            ps.setDouble(3, c.getMontant());
            ps.setString(4, c.getDescription());

            if (c.getReparateurId() == null) ps.setNull(5, Types.INTEGER);
            else ps.setInt(5, c.getReparateurId());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
            return c;

        } catch (SQLException ex) {
            // If failure likely due to missing column, try the older insert without reparateur_id
            try (PreparedStatement ps2 = cn.prepareStatement(sqlWithoutRep, Statement.RETURN_GENERATED_KEYS)) {
                ps2.setDate(1, Date.valueOf(c.getDateOperation()));
                ps2.setString(2, c.getTypeOperation());
                ps2.setDouble(3, c.getMontant());
                ps2.setString(4, c.getDescription());
                ps2.executeUpdate();
                ResultSet rs2 = ps2.getGeneratedKeys();
                if (rs2.next()) c.setId(rs2.getInt(1));
                return c;
            } catch (SQLException ex2) {
                ex2.printStackTrace();
                return null;
            }
        } finally {
            try { cn.close(); } catch (Exception ignored) {}
        }
    }

    @Override
    public List<CaisseOperation> findAll() {
        List<CaisseOperation> list = new ArrayList<>();
        String sql = "SELECT * FROM caisse_operation ORDER BY date_operation DESC, id DESC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<CaisseOperation> findBetweenDates(LocalDate from, LocalDate to) {
        List<CaisseOperation> list = new ArrayList<>();
        String sql = "SELECT * FROM caisse_operation WHERE date_operation BETWEEN ? AND ? ORDER BY date_operation DESC, id DESC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}