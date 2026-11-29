# FiSioFiNo – Activitat RA2

Aplicació de consola Java per importar dades de pacients i diagnòstics des d'un XML i consultar-les en una base de dades PostgreSQL.

## Tecnologies

Java, Maven, JDBC, HikariCP, DOM i patró MVC.

## Configuració i execució

1. Crear la base de dades `fisiofino` a PostgreSQL i executar `fisiofino_schema.sql`.
2. Configurar `src/main/resources/conn.properties` amb l'URL JDBC, l'usuari, la contrasenya i `DB_MAX_POOL=4`.
3. Executar `mvn clean compile` i `mvn exec:java -Dexec.mainClass=com.fisiofino.Main` des de l'arrel del projecte.

No s'han de publicar les credencials reals.

## Funcionalitats

- Importar pacients, malalties i diagnòstics des de l'XML mitjançant DOM.
- Consultar un pacient per DNI/NIE.
- Consultar els diagnòstics d'un pacient mitjançant JOIN.
- Llistar tots els pacients.
- Modificar l'estat d'un diagnòstic (si n'hi ha diversos, es prioritza l'actiu i després el d'identificador més alt).

## Estructura MVC

`Main` inicialitza la connexió i els components. `MenuView` gestiona la consola; `Controller` coordina les operacions; `Pacient` i `MalaltiaPacient` representen les dades; `LectorXML` recorre l'arbre DOM; `GestioPacients` executa les consultes SQL; `Connexio` gestiona el pool de connexions.

## Millores del model relacional (proposta)

Es proposa conservar les tres taules originals i ampliar el model en una versió futura:

- Afegir dates de diagnòstic i de resolució a `patient_disease` per distingir episodis diferents de la mateixa malaltia.
- Afegir una taula `medication` amb el codi ATC com a clau primària i el nom del medicament.
- Afegir una taula `diagnosis_medication` relacionada amb `patient_disease` i `medication`, amb dosi, unitat, freqüència i dates de tractament. Això permet associar diversos medicaments a un diagnòstic sense guardar-los en un únic camp de text.
- Afegir un índex únic parcial per impedir dos diagnòstics actius del mateix pacient i malaltia, fins i tot en cas d'insercions concurrents.

Relacions proposades: `patient` 1:N `patient_disease`; `disease` 1:N `patient_disease`; `patient_disease` 1:N `diagnosis_medication`; `medication` 1:N `diagnosis_medication`.

Aquestes millores són una proposta de disseny; l'aplicació manté l'esquema original de l'activitat.

## Vídeo explicatiu

L'enllaç al vídeo de demostració: https://youtu.be/9X9cfv4sh88
