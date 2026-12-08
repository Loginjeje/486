package dao;

import java.sql.*;
import java.util.List;
import model.LineaComanda;
import util.Connexio;

public class ComandaDAO {

    /**
     * Crea una comanda amb les seves línies dins d'una transacció.
     * Les línies només cal que portin producte_id i quantitat.
     * Retorna l'id de la comanda creada.
     */
    public int crearComanda(int clientId, List<LineaComanda> linies) throws SQLException {
        Connection con = Connexio.getConnection();   // UNA sola connexió per a tot
        try {
            con.setAutoCommit(false);                // comença la transacció

            // 1. Inserir la comanda i obtenir el seu id
            int comandaId;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Comandes (client_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    comandaId = rs.getInt(1);
                }
            }

            double total = 0;
            for (LineaComanda l : linies) {
                // 2. Llegir preu i estoc del producte
                double preu;
                int estoc;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT preu, estoc FROM Productes WHERE id = ?")) {
                    ps.setInt(1, l.getProducte_id());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El producte " + l.getProducte_id() + " no existeix");
                        }
                        preu = rs.getDouble("preu");
                        estoc = rs.getInt("estoc");
                    }
                }

                // 3. Comprovar estoc
                if (estoc < l.getQuantitat()) {
                    throw new SQLException("Estoc insuficient del producte " + l.getProducte_id()
                            + " (en queden " + estoc + ")");
                }

                // 4. Decrementar estoc
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE Productes SET estoc = estoc - ? WHERE id = ?")) {
                    ps.setInt(1, l.getQuantitat());
                    ps.setInt(2, l.getProducte_id());
                    ps.executeUpdate();
                }

                // 5. Inserir la línia amb el preu actual del producte
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO LiniesComanda (comanda_id, producte_id, quantitat, preuUnitari) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, comandaId);
                    ps.setInt(2, l.getProducte_id());
                    ps.setInt(3, l.getQuantitat());
                    ps.setDouble(4, preu);
                    ps.executeUpdate();
                }
                l.setComanda_id(comandaId);
                l.setPreu_unitari(preu);

                // 6. Sumar al total
                total += preu * l.getQuantitat();
            }

            // 7. Guardar el total sense descompte
            actualitzarTotal(con, comandaId, total);

            // 8. Savepoint: si els descomptes fallen, la comanda es queda sense descompte
            Savepoint sp = con.setSavepoint("DespresLinies");
            try {
                double totalAmbDescompte = aplicarDescomptes(con, linies);
                actualitzarTotal(con, comandaId, totalAmbDescompte);
            } catch (SQLException e) {
                con.rollback(sp);   // desfà només el que hi ha després del savepoint
                System.out.println("No s'ha pogut aplicar el descompte: " + e.getMessage());
            }

            con.commit();           // tot bé → es guarda
            return comandaId;

        } catch (SQLException e) {
            con.rollback();         // alguna cosa ha fallat → es desfà TOT
            throw e;
        } finally {
            con.close();
        }
    }

    // Calcula el total de les línies aplicant el descompte de cada producte (si en té)
    private double aplicarDescomptes(Connection con, List<LineaComanda> linies) throws SQLException {
        double total = 0;
        for (LineaComanda l : linies) {
            double totalLinia = l.getPreu_unitari() * l.getQuantitat();

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT tipus, valor FROM Descomptes WHERE producte_id = ?")) {
                ps.setInt(1, l.getProducte_id());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String tipus = rs.getString("tipus");
                        double valor = rs.getDouble("valor");
                        if (tipus.equals("%")) {
                            totalLinia -= totalLinia * valor / 100;
                        } else {                                   // '€': per cada unitat
                            totalLinia -= valor * l.getQuantitat();
                        }
                        if (totalLinia < 0) totalLinia = 0;
                    }
                }
            }
            total += totalLinia;
        }
        return total;
    }

    private void actualitzarTotal(Connection con, int comandaId, double total) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE Comandes SET total = ? WHERE id = ?")) {
            ps.setDouble(1, total);
            ps.setInt(2, comandaId);
            ps.executeUpdate();
        }
    }
}