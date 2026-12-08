package dao;

import java.sql.*;
import util.Connexio;

public class ConsultesDAO {

    // 1. Comandes d'un client amb les seves línies i productes
    public void comandesDeClient(int clientId) throws SQLException {
        String sql = "SELECT Comandes.id, Productes.nom, LiniesComanda.quantitat, LiniesComanda.preuUnitari "
                   + "FROM Comandes "
                   + "JOIN LiniesComanda ON LiniesComanda.comanda_id = Comandes.id "
                   + "JOIN Productes ON Productes.id = LiniesComanda.producte_id "
                   + "WHERE Comandes.client_id = ?";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Comanda " + rs.getInt("id")
                            + ": " + rs.getString("nom")
                            + " x" + rs.getInt("quantitat")
                            + " a " + rs.getDouble("preuUnitari") + " €");
                }
            }
        }
    }

    // 2. Total final de cada comanda (ja porta el descompte aplicat)
    public void totalsComandes() throws SQLException {
        String sql = "SELECT Comandes.id, Clients.nom, Comandes.total "
                   + "FROM Comandes "
                   + "JOIN Clients ON Clients.id = Comandes.client_id";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.println("Comanda " + rs.getInt("id")
                        + " de " + rs.getString("nom")
                        + ": " + rs.getDouble("total") + " €");
            }
        }
    }
}