package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

import model.Descompte;
import util.Connexio;

public class DescompteDAO {

        public void inserir_descompte(Descompte d) throws SQLException {
        String sql = "INSERT INTO descomptes (producte_id, tipus, valor) VALUES (?, ?, ?)";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getProducte_id());
            ps.setString(2, d.getTipus());
            ps.setDouble(3, d.getValor());
            ps.executeUpdate();
        }
    }

     public void Update_descompte(Descompte d) throws SQLException {
        String sql = "UPDATE descomptes SET tipus=?, valor=? WHERE producte_id=?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, d.getTipus());
                ps.setDouble(2, d.getValor());
                ps.setInt(3, d.getProducte_id());
                ps.executeUpdate();
        }
    }

    public void Eliminar_descompte(int id) throws SQLException {
        String sql = "DELETE FROM descomptes WHERE producte_id=?";
        try (Connection con = Connexio.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Descompte obtenir_llista_descomptes(int producte_id) throws SQLException {
        String sql = "SELECT * FROM Descomptes WHERE producte_id = ?";
        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, producte_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Descompte(rs.getInt("id"), rs.getInt("producte_id"),
                            rs.getDouble("valor"), rs.getString("tipus"));
                }
                return null;
            }
        }
    }

}
