package com.fisiofino.controlador;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import com.fisiofino.LectorXML;
import com.fisiofino.database.GestioPacients;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;
import com.fisiofino.vista.MenuView;

public class Controller {

    private final MenuView vista;
    private final GestioPacients gestiopacients;

    public Controller(MenuView vista, GestioPacients gestiopacients) {
        this.vista = vista;
        this.gestiopacients = gestiopacients;
    }

    public void inicia() {
        vista.mostraBenvinguda();
        boolean sortir = false;

        while (!sortir) {
            vista.MenuOpcions();
            try {
                String opcio = vista.demanaOpcio();
                if (opcio == null) break;

                switch (opcio.toUpperCase()) {
                    case "1" -> carregarXML();
                    case "2" -> consultarInfoPersonal();
                    case "3" -> consultarInfoMedica();
                    case "4" -> consultarTots();
                    case "5" -> modificarStatus();
                    case "X" -> sortir = true;
                    default -> vista.mostraError("Opció no vàlida");
                }
            } catch (IOException e) {
                vista.mostraError("Error de lectura: " + e.getMessage());
                sortir = true;
            } catch (SQLException e) {
                vista.mostraError("Error de base de dades: " + e.getMessage());
            } catch (Exception e) {
                vista.mostraError(e.toString());
            }
        }

        vista.mostraMissatge("Fins aviat!");
    }

    private void consultarInfoPersonal() throws IOException, SQLException {
        String dniNie = vista.demana("Introdueix el DNI/NIE del pacient: ");
        if (dniNie == null || dniNie.isBlank()) {
            vista.mostraError("Cal introduir un DNI/NIE.");
            return;
        }

        Pacient pacient = gestiopacients.findBydniNie(dniNie);
        if (pacient == null) {
            vista.mostraMissatge("No s'ha trobat cap pacient amb aquest DNI/NIE.");
        } else {
            vista.mostraPacient(pacient);
        }
    }

    private void consultarTots() throws SQLException {
        List<Pacient> pacients = gestiopacients.findAllPacients();
        if (pacients.isEmpty()) {
            vista.mostraMissatge("Encara no hi ha pacients a la base de dades.");
        } else {
            vista.mostraMissatge("Pacients trobats: " + pacients.size());
            vista.mostraPacients(pacients);
        }
    }
    private void carregarXML() throws Exception {
        String fitxer = vista.demana("Fitxer XML [pacientes_bluebutton.xml]: ");
        if (fitxer == null) return;
        Path ruta = Path.of(fitxer.isBlank() ? "pacientes_bluebutton.xml" : fitxer);
        List<Pacient> pacients;
        List<MalaltiaPacient> malalties;
        try {
            pacients = LectorXML.llegirPacients(ruta);
            malalties = LectorXML.llegirMalalties(ruta);
        } catch (IOException | ParserConfigurationException | SAXException e) {
            vista.mostraError("No s'ha pogut llegir el XML: " + e.getMessage());
            return;
        }
        int nousPacients = 0, novesMalalties = 0, nousDiagnostics = 0;
        for (Pacient p : pacients) {
            if (gestiopacients.findBydniNie(p.getDniNie()) == null) {
                gestiopacients.CreatePatient(p);
                nousPacients++;
            }
        }
        for (MalaltiaPacient mp : malalties) {
            Pacient p = gestiopacients.findBydniNie(mp.getDniPacient());
            if (p == null) throw new SQLException("Pacient no trobat: " + mp.getDniPacient());
            mp.setIdPatient(p.getIdPatient());
            if (gestiopacients.CreateMalaltia(mp)) novesMalalties++;
            if (gestiopacients.CreateMalaltiaPacient(mp)) nousDiagnostics++;
        }
        vista.mostraMissatge("Nous pacients: " + nousPacients + ", noves malalties: " + novesMalalties
                + ", nous diagnòstics: " + nousDiagnostics);
    }

    private void consultarInfoMedica() throws IOException, SQLException {
        String dni = vista.demana("DNI/NIE del pacient: ");
        if (dni == null || dni.isBlank()) return;
        if (gestiopacients.findBydniNie(dni) == null) {
            vista.mostraMissatge("Pacient no trobat.");
            return;
        }
        List<MalaltiaPacient> malalties = gestiopacients.findDiseaseBydniNie(dni);
        if (malalties.isEmpty()) vista.mostraMissatge("No hi ha diagnòstics.");
        else vista.mostraMalaltiesPacient(malalties);
    }

    private void modificarStatus() throws IOException, SQLException {
        String dni = vista.demana("DNI/NIE del pacient: ");
        if (dni == null || dni.isBlank()) return;
        Pacient p = gestiopacients.findBydniNie(dni);
        if (p == null) { vista.mostraError("Pacient no trobat."); return; }
        String codi = vista.demana("Codi SNOMED: ");
        String estat = vista.demana("Nou estat (Activo, Controlado, Resuelto): ");
        if (codi == null || codi.isBlank() || estat == null) return;
        switch (estat.toLowerCase(java.util.Locale.ROOT)) {
            case "activo" -> estat = "Activo";
            case "controlado" -> estat = "Controlado";
            case "resuelto" -> estat = "Resuelto";
            default -> {
                vista.mostraError("Estat no vàlid."); return;
            }
        }
        if (gestiopacients.updateStatus(p.getIdPatient(), codi, estat))
            vista.mostraMissatge("Estat modificat correctament.");
        else vista.mostraError("Diagnòstic no trobat.");
    }
}
