package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Producte;
import util.Connexio;

public class ProducteDAO {
    public void inserir(Producte producte) throws SQLException {
        String sql = "INSERT INTO Productes (nom, preu, estoc) VALUES (?, ?, ?)";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, producte.getNom());
            statement.setBigDecimal(2, producte.getPreu());
            statement.setInt(3, producte.getEstoc());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    producte.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Producte> llistar() throws SQLException {
        List<Producte> productes = new ArrayList<>();
        String sql = "SELECT id, nom, preu, estoc FROM Productes ORDER BY id";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                productes.add(new Producte(resultSet.getInt("id"), resultSet.getString("nom"),
                        resultSet.getBigDecimal("preu"), resultSet.getInt("estoc")));
            }
        }
        return productes;
    }

    public void actualitzar(Producte producte) throws SQLException {
        String sql = "UPDATE Productes SET nom = ?, preu = ?, estoc = ? WHERE id = ?";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, producte.getNom());
            statement.setBigDecimal(2, producte.getPreu());
            statement.setInt(3, producte.getEstoc());
            statement.setInt(4, producte.getId());
            statement.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Productes WHERE id = ?";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
