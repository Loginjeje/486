package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Descompte;
import util.Connexio;

public class DescompteDAO {
    public void inserir(Descompte descompte) throws SQLException {
        validar(descompte);
        String sql = "INSERT INTO Descomptes (producte_id, tipus, valor) VALUES (?, ?, ?)";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, descompte.getProducteId());
            statement.setString(2, descompte.getTipus());
            statement.setBigDecimal(3, descompte.getValor());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    descompte.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Descompte> llistar() throws SQLException {
        List<Descompte> descomptes = new ArrayList<>();
        String sql = "SELECT id, producte_id, tipus, valor FROM Descomptes ORDER BY id";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                descomptes.add(new Descompte(resultSet.getInt("id"), resultSet.getInt("producte_id"),
                        resultSet.getString("tipus"), resultSet.getBigDecimal("valor")));
            }
        }
        return descomptes;
    }

    public void actualitzar(Descompte descompte) throws SQLException {
        validar(descompte);
        String sql = "UPDATE Descomptes SET producte_id = ?, tipus = ?, valor = ? WHERE id = ?";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, descompte.getProducteId());
            statement.setString(2, descompte.getTipus());
            statement.setBigDecimal(3, descompte.getValor());
            statement.setInt(4, descompte.getId());
            statement.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM Descomptes WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private void validar(Descompte descompte) {
        if (!"%".equals(descompte.getTipus()) && !"€".equals(descompte.getTipus())) {
            throw new IllegalArgumentException("El tipus de descompte ha de ser % o €");
        }
        if (descompte.getValor() == null || descompte.getValor().signum() < 0) {
            throw new IllegalArgumentException("El valor del descompte no pot ser negatiu");
        }
    }
}
