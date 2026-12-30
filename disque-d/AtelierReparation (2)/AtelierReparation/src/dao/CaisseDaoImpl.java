package dao;

import Metier.CaisseOperation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CaisseDaoImpl implements ICaisseDao {

    @Override
    public CaisseOperation save(CaisseOperation op) {
        String sql = """
                INSERT INTO caisse_operation
                (date_operation, type_operation, montant, description, reparateur_id)
                VALUES (?,?,?,?,?)
                """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps =
                     cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDate(1, Date.valueOf(op.getDateOperation()));
            ps.setString(2, op.getTypeOperation());
            ps.setDouble(3, op.getMontant());
            ps.setString(4, op.getDescription());
            ps.setInt(5, op.getReparateurId());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) op.setId(rs.getInt(1));
            return op;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ================== PROPRIETAIRE ==================
    @Override
    public List<CaisseOperation> findBetween(LocalDate from, LocalDate to) {
        List<CaisseOperation> list = new ArrayList<>();

        String sql = """
                SELECT * FROM caisse_operation
                WHERE date_operation BETWEEN ? AND ?
                ORDER BY date_operation DESC
                """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ================== REPARATEUR ==================
    public List<CaisseOperation> findByReparateurBetween(
            int reparateurId,
            LocalDate from,
            LocalDate to
    ) {
        List<CaisseOperation> list = new ArrayList<>();

        String sql = """
                SELECT * FROM caisse_operation
                WHERE reparateur_id = ?
                AND date_operation BETWEEN ? AND ?
                ORDER BY date_operation DESC
                """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, reparateurId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private CaisseOperation map(ResultSet rs) throws SQLException {
        return CaisseOperation.builder()
                .id(rs.getInt("id"))
                .dateOperation(rs.getDate("date_operation").toLocalDate())
                .typeOperation(rs.getString("type_operation"))
                .montant(rs.getDouble("montant"))
                .description(rs.getString("description"))
                .reparateurId(rs.getInt("reparateur_id"))
                .build();
    }
}
