import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.ConsultesDAO;
import dao.ProducteDAO;
import model.Client;
import model.LineaComanda;
import model.Producte;
import util.Connexio;

public class Main {
    public static void main(String[] args) {
        try {
            Connexio.crearTaules();
        } catch (SQLException | IOException e) {
            System.out.println("Error creant taules: " + e.getMessage());
            return;
        }

        Scanner sc = new Scanner(System.in);
        int opcio;

        do {
            System.out.println("===== BOTIGA ONLINE =====");
            System.out.println("1. Gestionar Productes");
            System.out.println("2. Gestionar Clients");
            System.out.println("3. Crear Comanda");
            System.out.println("4. Llistar Comandes");
            System.out.println("0. Sortir");
            System.out.print("Opció: ");
            opcio = sc.nextInt();

            switch (opcio) {
                case 1:
                    menuProductes(sc);
                    break;
                case 2:
                    menuClients(sc);
                    break;
                case 3:
                    crearComanda(sc);
                    break;
                case 4:
                    llistarComandes(sc);
                    break;
            }
        } while (opcio != 0);

        sc.close();
    }


private static void menuProductes(Scanner sc) {
    ProducteDAO dao = new ProducteDAO();
    int opcio;
    do {
        System.out.println("--- PRODUCTES ---");
        System.out.println("1. Llistar");
        System.out.println("2. Mostrar un producte");
        System.out.println("3. Afegir");
        System.out.println("4. Modificar");
        System.out.println("5. Eliminar");
        System.out.println("0. Tornar");
        System.out.print("Opció: ");
        opcio = sc.nextInt();
        sc.nextLine();   // ⚠️ treu el "Enter" que deixa nextInt

        try {
            switch (opcio) {
                case 1:
                    for (Producte p : dao.Llistar_productes()) {
                        System.out.println(p);
                    }
                    break;
                case 2:
                    System.out.print("Id del producte: ");
                    Producte p = dao.Obtenir_producte(sc.nextInt());
                    if (p != null) {
                        System.out.println(p);
                    } else {
                        System.out.println("No existeix cap producte amb aquest id");
                    }
                    break;
                case 3:
                    System.out.print("Nom: ");
                    String nom = sc.nextLine();
                    System.out.print("Preu: ");
                    double preu = sc.nextDouble();
                    System.out.print("Estoc: ");
                    int estoc = sc.nextInt();
                    dao.Inserir_producte(new Producte(0, nom, preu, estoc));
                    System.out.println("Producte afegit");
                    break;
                case 4:
                    System.out.print("Id del producte: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Nou nom: ");
                    String nouNom = sc.nextLine();
                    System.out.print("Nou preu: ");
                    double nouPreu = sc.nextDouble();
                    System.out.print("Nou estoc: ");
                    int nouEstoc = sc.nextInt();
                    dao.Update_producte(new Producte(id, nouNom, nouPreu, nouEstoc));
                    System.out.println("Producte modificat");
                    break;
                case 5:
                    System.out.print("Id del producte: ");
                    dao.Eliminar_producte(sc.nextInt());
                    System.out.println("Producte eliminat");
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    } while (opcio != 0);
}

private static void menuClients(Scanner sc) {
    ClientDAO dao = new ClientDAO();
    int opcio;
    do {
        System.out.println("--- CLIENTS ---");
        System.out.println("1. Llistar");
        System.out.println("2. Mostrar un client");
        System.out.println("3. Afegir");
        System.out.println("4. Modificar");
        System.out.println("5. Eliminar");
        System.out.println("0. Tornar");
        System.out.print("Opció: ");
        opcio = sc.nextInt();
        sc.nextLine();   // treu el "Enter" que deixa nextInt

        try {
            switch (opcio) {
                case 1:
                    for (Client c : dao.obtenir_tots_clients()) {
                        System.out.println(c);
                    }
                    break;
                case 2:
                    System.out.print("Id del client: ");
                    Client c = dao.obtenir_client(sc.nextInt());
                    if (c != null) {
                        System.out.println(c);
                    } else {
                        System.out.println("No existeix cap client amb aquest id");
                    }
                    break;
                case 3:
                    System.out.print("Nom: ");
                    String nom = sc.nextLine();
                    System.out.print("Correu: ");
                    String correu = sc.nextLine();
                    dao.nou_client(new Client(0, nom, correu));
                    System.out.println("Client afegit");
                    break;
                case 4:
                    System.out.print("Id del client: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Nou nom: ");
                    String nouNom = sc.nextLine();
                    System.out.print("Nou correu: ");
                    String nouCorreu = sc.nextLine();
                    dao.actualitzar_client(new Client(id, nouNom, nouCorreu));
                    System.out.println("Client modificat");
                    break;
                case 5:
                    System.out.print("Id del client: ");
                    dao.eliminar_client(sc.nextInt());
                    System.out.println("Client eliminat");
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    } while (opcio != 0);
}


private static void llistarComandes(Scanner sc) {
    ConsultesDAO dao = new ConsultesDAO();
    int opcio;
    do {
        System.out.println("--- LLISTES ---");
        System.out.println("1. Comandes d'un client");
        System.out.println("2. Totes les comandes");
        System.out.println("0. Tornar");
        System.out.print("Opció: ");
        opcio = sc.nextInt();
        sc.nextLine();

        try {
            switch (opcio) {
                case 1:
                    System.out.print("Id del client: ");
                    dao.comandesDeClient(sc.nextInt());
                    break;
                case 2:
                    System.out.println("Totals de les comandes:");
                    dao.totalsComandes();
                    break;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    } while (opcio != 0);
}

private static void crearComanda(Scanner sc) {
    System.out.print("Id del client: ");
    int clientId = sc.nextInt();

    // Anar demanant productes fins que posi 0
    List<LineaComanda> linies = new ArrayList<>();
    while (true) {
        System.out.print("Id del producte (0 per acabar): ");
        int producteId = sc.nextInt();
        if (producteId == 0) {
            break;
        }
        System.out.print("Quantitat: ");
        int quantitat = sc.nextInt();
        linies.add(new LineaComanda(0, 0, producteId, quantitat, 0));
    }

    if (linies.isEmpty()) {
        System.out.println("Comanda cancel·lada: no hi ha cap producte");
        return;
    }

    try {
        int comandaId = new ComandaDAO().crearComanda(clientId, linies);
        System.out.println("Comanda " + comandaId + " creada correctament");
    } catch (SQLException e) {
        System.out.println("No s'ha pogut crear la comanda: " + e.getMessage());
    }
}
}