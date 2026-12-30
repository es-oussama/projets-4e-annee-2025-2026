package dao;

import Metier.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDaoImpl implements IClientDao {

    @Override
    public Client save(Client c) {
        String sql = "INSERT INTO client(nom, telephone, email) VALUES(?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getEmail());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return c;
    }

    @Override
    public Client update(Client c) {
        String sql = "UPDATE client SET nom=?, telephone=?, email=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getNom());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getEmail());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return c;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM client WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Client findById(int id) {
        String sql = "SELECT * FROM client WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .email(rs.getString("email"))
                        .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Client> findAll() {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM client";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .email(rs.getString("email"))
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Client> searchByName(String keyword) {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE nom LIKE ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(Client.builder()
                        .id(rs.getInt("id"))
                        .nom(rs.getString("nom"))
                        .telephone(rs.getString("telephone"))
                        .email(rs.getString("email"))
                        .build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
