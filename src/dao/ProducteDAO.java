package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Producte;
import util.Connexio;

public class ProducteDAO {

    public void Inserir_producte(Producte p) throws SQLException {
        String sql = "INSERT INTO Productes (nom, preu, estoc) VALUES (?, ?, ?)";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPreu());
            ps.setInt(3, p.getEstoc());
            ps.executeUpdate();
        }
    }

     public void Update_producte(Producte p) throws SQLException {
        String sql = "UPDATE Productes SET nom=?, preu=?, estoc=? WHERE id=?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPreu());
            ps.setInt(3, p.getEstoc());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    public void Eliminar_producte(int id) throws SQLException {
        String sql = "DELETE FROM Productes WHERE id=?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Producte Obtenir_producte(int id) throws SQLException {
    String sql = "SELECT * FROM Productes WHERE id = ?";
    try (Connection con = Connexio.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Producte(rs.getInt("id"), rs.getString("nom"), rs.getDouble("preu"), rs.getInt("estoc"));
            }
            return null;
        }
    }
}

    public List<Producte> Llistar_productes() throws SQLException {
        List<Producte> llista = new ArrayList<>();
       try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM Productes");
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                llista.add(new Producte(rs.getInt("id"), rs.getString("nom"), rs.getDouble("preu"), rs.getInt("estoc")));
            }
        }
        return llista;
    }

    
}
