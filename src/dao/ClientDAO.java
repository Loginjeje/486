package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Client;
import util.Connexio;

public class ClientDAO {

    public void nou_client(Client c) throws SQLException {
        String sql = "INSERT INTO Clients (nom, correu) VALUES (?, ?)";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getCorreu());
            ps.executeUpdate();
        }
    }

    public void eliminar_client(int id) throws SQLException {
        String sql = "DELETE FROM Clients WHERE id = ?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void actualitzar_client(Client c) throws SQLException {
        String sql = "UPDATE Clients SET nom=?, correu=? WHERE id=?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getCorreu());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        }
    }

    public Client obtenir_client(int id) throws SQLException {
        String sql = "SELECT * FROM Clients WHERE id = ?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Client(rs.getInt("id"), rs.getString("nom"), rs.getString("correu"));
                } else {
                    return null;
                }
            }
        }
    }

    public List<Client> obtenir_tots_clients() throws SQLException {
        String sql = "SELECT * FROM Clients";
        List<Client> llista = new ArrayList<>();
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    llista.add(new Client(rs.getInt("id"), rs.getString("nom"), rs.getString("correu")));
                }
                return llista;
            }
        }
    
    }











}

