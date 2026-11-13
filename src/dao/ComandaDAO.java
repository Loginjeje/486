package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.LiniaComanda;
import util.Connexio;

public class ComandaDAO {
    public int crearComanda(int clientId, List<LiniaComanda> linies) throws SQLException {
        if (linies == null || linies.isEmpty()) {
            throw new IllegalArgumentException("La comanda ha de tenir com a mínim una línia");
        }

        String producteSql = "SELECT preu, estoc FROM Productes WHERE id = ? FOR UPDATE";
        String actualitzarEstocSql = "UPDATE Productes SET estoc = estoc - ? WHERE id = ?";
        String comandaSql = "INSERT INTO Comandes (client_id, total) VALUES (?, ?)";
        String liniaSql = "INSERT INTO LiniesComanda (comanda_id, producte_id, quantitat, preuUnitari) VALUES (?, ?, ?, ?)";
        String descompteSql = "SELECT tipus, valor FROM Descomptes WHERE producte_id = ?";

        try (Connection connection = Connexio.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement producteStatement = connection.prepareStatement(producteSql);
                 PreparedStatement estocStatement = connection.prepareStatement(actualitzarEstocSql);
                 PreparedStatement comandaStatement = connection.prepareStatement(comandaSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement liniaStatement = connection.prepareStatement(liniaSql);
                 PreparedStatement descompteStatement = connection.prepareStatement(descompteSql)) {

                BigDecimal total = BigDecimal.ZERO;
                Set<Integer> productesProcessats = new HashSet<>();
                int comandaId;

                comandaStatement.setInt(1, clientId);
                comandaStatement.setBigDecimal(2, BigDecimal.ZERO);
                comandaStatement.executeUpdate();
                try (ResultSet keys = comandaStatement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No s'ha pogut obtenir l'id de la comanda");
                    }
                    comandaId = keys.getInt(1);
                }

                for (LiniaComanda linia : linies) {
                    if (linia.getQuantitat() <= 0) {
                        throw new IllegalArgumentException("La quantitat ha de ser positiva");
                    }
                    if (!productesProcessats.add(linia.getProducteId())) {
                        throw new IllegalArgumentException("No es permet repetir un producte a la mateixa comanda");
                    }

                    producteStatement.setInt(1, linia.getProducteId());
                    try (ResultSet producte = producteStatement.executeQuery()) {
                        if (!producte.next()) {
                            throw new SQLException("Producte inexistent: " + linia.getProducteId());
                        }

                        BigDecimal preu = producte.getBigDecimal("preu");
                        int estoc = producte.getInt("estoc");
                        if (estoc < linia.getQuantitat()) {
                            throw new SQLException("Estoc insuficient per al producte " + linia.getProducteId());
                        }

                        estocStatement.setInt(1, linia.getQuantitat());
                        estocStatement.setInt(2, linia.getProducteId());
                        estocStatement.executeUpdate();

                        liniaStatement.setInt(1, comandaId);
                        liniaStatement.setInt(2, linia.getProducteId());
                        liniaStatement.setInt(3, linia.getQuantitat());
                        liniaStatement.setBigDecimal(4, preu);
                        liniaStatement.executeUpdate();
                        linia.setPreuUnitari(preu);
                        total = total.add(preu.multiply(BigDecimal.valueOf(linia.getQuantitat())));
                    }
                }

                actualitzarTotal(connection, comandaId, total);

                Savepoint despresLinies = connection.setSavepoint("DespresLinies");
                try {
                    BigDecimal totalAmbDescompte = aplicarDescomptes(linies, total, descompteStatement);
                    actualitzarTotal(connection, comandaId, totalAmbDescompte);
                } catch (SQLException descompteException) {
                    connection.rollback(despresLinies);
                    System.out.println("No s'han pogut aplicar els descomptes. Es guarda el total sense descompte.");
                }

                connection.commit();
                return comandaId;
            } catch (Exception exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                if (exception instanceof SQLException sqlException) {
                    throw sqlException;
                }
                if (exception instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new SQLException("No s'ha pogut crear la comanda", exception);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void actualitzarTotal(Connection connection, int comandaId, BigDecimal total) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE Comandes SET total = ? WHERE id = ?")) {
            statement.setBigDecimal(1, total);
            statement.setInt(2, comandaId);
            statement.executeUpdate();
        }
    }

    private BigDecimal aplicarDescomptes(List<LiniaComanda> linies, BigDecimal total,
                                         PreparedStatement descompteStatement) throws SQLException {
        BigDecimal totalAmbDescompte = total;
        for (LiniaComanda linia : linies) {
            descompteStatement.setInt(1, linia.getProducteId());
            try (ResultSet resultSet = descompteStatement.executeQuery()) {
                BigDecimal subtotal = BigDecimal.ZERO;
                while (resultSet.next()) {
                    BigDecimal valor = resultSet.getBigDecimal("valor");
                    if ("%".equals(resultSet.getString("tipus"))) {
                        subtotal = subtotal.add(linia.getPreuUnitari().multiply(BigDecimal.valueOf(linia.getQuantitat()))
                                .multiply(valor).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP));
                    } else if ("€".equals(resultSet.getString("tipus"))) {
                        subtotal = subtotal.add(valor.multiply(BigDecimal.valueOf(linia.getQuantitat())));
                    } else {
                        throw new SQLException("Tipus de descompte no vàlid");
                    }
                }
                totalAmbDescompte = totalAmbDescompte.subtract(subtotal);
            }
        }
        return totalAmbDescompte.max(BigDecimal.ZERO);
    }
}
