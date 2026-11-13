 

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.ConsultesDAO;
import dao.DescompteDAO;
import dao.ProducteDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Client;
import model.Descompte;
import model.LiniaComanda;
import model.Producte;

public class App {
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final ProducteDAO producteDAO = new ProducteDAO();
    private static final ComandaDAO comandaDAO = new ComandaDAO();
    private static final DescompteDAO descompteDAO = new DescompteDAO();
    private static final ConsultesDAO consultesDAO = new ConsultesDAO();

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            int opcio;
            do {
                mostrarMenu();
                opcio = -1;
                try {
                    opcio = llegirEnter(scanner, "Opció: ");
                    executarOpcio(opcio, scanner);
                } catch (SQLException | IllegalArgumentException exception) {
                    System.out.println("Error: " + exception.getMessage());
                }
            } while (opcio != 0);
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n===== BOTIGA ONLINE =====");
        System.out.println("1. Llistar clients");
        System.out.println("2. Afegir client");
        System.out.println("3. Actualitzar client");
        System.out.println("4. Eliminar client");
        System.out.println("5. Llistar productes");
        System.out.println("6. Afegir producte");
        System.out.println("7. Actualitzar producte");
        System.out.println("8. Eliminar producte");
        System.out.println("9. Crear comanda");
        System.out.println("10. Afegir descompte");
        System.out.println("11. Llistar comandes d'un client");
        System.out.println("12. Llistar totals finals de les comandes");
        System.out.println("13. Llistar descomptes");
        System.out.println("14. Actualitzar descompte");
        System.out.println("15. Eliminar descompte");
        System.out.println("0. Sortir");
    }

    private static void executarOpcio(int opcio, Scanner scanner) throws SQLException {
        switch (opcio) {
            case 1 -> clientDAO.llistar().forEach(client ->
                    System.out.printf("%d - %s <%s>%n", client.getId(), client.getNom(), client.getCorreu()));
            case 2 -> clientDAO.inserir(new Client(llegirText(scanner, "Nom: "), llegirText(scanner, "Correu: ")));
            case 3 -> clientDAO.actualitzar(new Client(llegirEnter(scanner, "Id: "),
                    llegirText(scanner, "Nom: "), llegirText(scanner, "Correu: ")));
            case 4 -> clientDAO.eliminar(llegirEnter(scanner, "Id: "));
            case 5 -> producteDAO.llistar().forEach(producte ->
                    System.out.printf("%d - %s: %s EUR, estoc %d%n", producte.getId(), producte.getNom(),
                            producte.getPreu(), producte.getEstoc()));
            case 6 -> producteDAO.inserir(new Producte(llegirText(scanner, "Nom: "),
                    llegirDecimal(scanner, "Preu: "), llegirEnter(scanner, "Estoc: ")));
            case 7 -> producteDAO.actualitzar(new Producte(llegirEnter(scanner, "Id: "),
                    llegirText(scanner, "Nom: "), llegirDecimal(scanner, "Preu: "), llegirEnter(scanner, "Estoc: ")));
            case 8 -> producteDAO.eliminar(llegirEnter(scanner, "Id: "));
            case 9 -> crearComanda(scanner);
                case 10 -> descompteDAO.inserir(new Descompte(llegirEnter(scanner, "Id del producte: "),
                    llegirText(scanner, "Tipus (% o €): "), llegirDecimal(scanner, "Valor: ")));
                case 11 -> consultesDAO.llistarComandesClient(llegirEnter(scanner, "Id del client: "));
                case 12 -> consultesDAO.llistarTotalsComandes();
            case 13 -> descompteDAO.llistar().forEach(descompte ->
                    System.out.printf("%d - producte %d: %s %s%n", descompte.getId(), descompte.getProducteId(),
                            descompte.getValor(), descompte.getTipus()));
            case 14 -> descompteDAO.actualitzar(new Descompte(llegirEnter(scanner, "Id: "),
                    llegirEnter(scanner, "Id del producte: "), llegirText(scanner, "Tipus (% o €): "),
                    llegirDecimal(scanner, "Valor: ")));
            case 15 -> descompteDAO.eliminar(llegirEnter(scanner, "Id: "));
            case 0 -> System.out.println("Fins aviat!");
            default -> System.out.println("Opció no vàlida");
        }
    }

    private static void crearComanda(Scanner scanner) throws SQLException {
        int clientId = llegirEnter(scanner, "Id del client: ");
        int nombreLinies = llegirEnter(scanner, "Nombre de línies: ");
        List<LiniaComanda> linies = new ArrayList<>();
        for (int i = 0; i < nombreLinies; i++) {
            int producteId = llegirEnter(scanner, "Id del producte " + (i + 1) + ": ");
            int quantitat = llegirEnter(scanner, "Quantitat: ");
            linies.add(new LiniaComanda(producteId, quantitat, null));
        }
        int id = comandaDAO.crearComanda(clientId, linies);
        System.out.println("Comanda creada amb id " + id);
    }

    private static String llegirText(Scanner scanner, String missatge) {
        System.out.print(missatge);
        return scanner.nextLine();
    }

    private static int llegirEnter(Scanner scanner, String missatge) {
        return Integer.parseInt(llegirText(scanner, missatge));
    }

    private static BigDecimal llegirDecimal(Scanner scanner, String missatge) {
        return new BigDecimal(llegirText(scanner, missatge).replace(',', '.'));
    }
}
