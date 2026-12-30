package dao;

import Metier.CaisseOperation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CaisseOperationDaoImpl implements ICaisseOperationDao {

    private CaisseOperation map(ResultSet rs) throws SQLException {
        return CaisseOperation.builder()
                .id(rs.getInt("id"))
                .dateOperation(rs.getDate("date_operation").toLocalDate())
                .typeOperation(rs.getString("type_operation"))
                .montant(rs.getDouble("montant"))
                .description(rs.getString("description"))
                .build();
    }

    @Override
    public CaisseOperation save(CaisseOperation c) {
        String sql = "INSERT INTO caisse_operation(date_operation, type_operation, montant, description) VALUES(?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDate(1, Date.valueOf(c.getDateOperation()));
            ps.setString(2, c.getTypeOperation());
            ps.setDouble(3, c.getMontant());
            ps.setString(4, c.getDescription());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return c;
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
