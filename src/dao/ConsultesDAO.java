package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.Connexio;

public class ConsultesDAO {
    public void llistarComandesClient(int clientId) throws SQLException {
        String sql = "SELECT c.id AS comanda_id, c.data, p.nom AS producte, "
                + "lc.quantitat, lc.preuUnitari, c.total "
                + "FROM Comandes c "
                + "JOIN LiniesComanda lc ON lc.comanda_id = c.id "
                + "JOIN Productes p ON p.id = lc.producte_id "
                + "WHERE c.client_id = ? ORDER BY c.id, lc.id";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    System.out.printf("Comanda %d | %s | %s x%d | preu %s | total final %s%n",
                            resultSet.getInt("comanda_id"), resultSet.getTimestamp("data"),
                            resultSet.getString("producte"), resultSet.getInt("quantitat"),
                            resultSet.getBigDecimal("preuUnitari"), resultSet.getBigDecimal("total"));
                }
            }
        }
    }

    public void llistarTotalsComandes() throws SQLException {
        String sql = "SELECT c.id, cl.nom AS client, c.data, c.total "
                + "FROM Comandes c JOIN Clients cl ON cl.id = c.client_id ORDER BY c.id";
        try (Connection connection = Connexio.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                BigDecimal total = resultSet.getBigDecimal("total");
                System.out.printf("Comanda %d | client %s | %s | total final %s%n",
                        resultSet.getInt("id"), resultSet.getString("client"),
                        resultSet.getTimestamp("data"), total);
            }
        }
    }
}
