# Botiga online

Projecte Java amb JDBC i MySQL. Inclou els quatre apartats demanats:

- CRUD complet de `Clients` i `Productes`.
- Creació de comandes amb transacció, bloqueig d'estoc i `rollback`.
- Descomptes aplicats amb `Savepoint`; si fallen, es conserva el total sense descompte.
- Consultes amb `JOIN` per llistar línies de comandes i totals finals.
- Esquema de base de dades a `sql/schema.sql`, inclosa la taula `Descomptes`.

## Configuració

1. Executa `sql/schema.sql` a MySQL (crea les taules i les dades de prova).
2. Afegeix el connector JDBC de MySQL al classpath.
3. Per defecte, la connexió usa `localhost:3306/botiga`, usuari `root` i contrasenya buida.
4. Pots canviar-ho amb:

```text
-Dbotiga.db.url=jdbc:mysql://localhost:3306/botiga
-Dbotiga.db.user=usuari
-Dbotiga.db.password=contrasenya
```

## Opcions del menú

- `1-4`: CRUD de clients.
- `5-8`: CRUD de productes.
- `9`: crear una comanda amb transacció i descomptes.
- `10`: afegir un descompte a un producte.
- `11`: llistar les comandes d'un client amb les seves línies.
- `12`: llistar el total final de cada comanda.
- `13-15`: llistar, actualitzar i eliminar descomptes.
