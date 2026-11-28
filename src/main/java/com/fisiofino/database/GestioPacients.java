package com.fisiofino.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

    // Apartat 1: Insercions a partir del XML
    public int CreatePatient(Pacient p) throws SQLException {
        Pacient existent = findBydniNie(p.getDniNie());
        if (existent != null) {
            p.setIdPatient(existent.getIdPatient());
            return existent.getIdPatient();
        }

        String sql = "INSERT INTO patient "
                + "(given_name, family_name, nif, birth_date, gender, address, "
                + "city, postal_code, country, telephone, email) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_patient";

        try (Connection conn = Connexio.getConnexio();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getCognoms());
            ps.setString(3, p.getDniNie());
            if (p.getDataNaixement() == null) {
                ps.setNull(4, java.sql.Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(p.getDataNaixement()));
            }
            ps.setString(5, p.getGenere());
            ps.setString(6, p.getAdreca());
            ps.setString(7, p.getCiutat());
            ps.setString(8, p.getCodiPostal());
            ps.setString(9, p.getPais());
            ps.setString(10, p.getTelefon());
            ps.setString(11, p.getMail());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id_patient");
                    p.setIdPatient(id);
                    return id;
                }
            }
        }
        throw new SQLException("No s'ha pogut crear el pacient");
    }

    public boolean CreateMalaltia(MalaltiaPacient mp) throws SQLException {
        if (findMalaltia(mp.getSnomedCode())) return false;
        String sql = "INSERT INTO disease (snomed_code, name_disease) VALUES (?, ?) ON CONFLICT (snomed_code) DO NOTHING";
        try (Connection conn = Connexio.getConnexio(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mp.getSnomedCode());
            ps.setString(2, mp.getNomMalaltia());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {
    // Evitem duplicar una malaltia del mateix pacient.
        String sql = "INSERT INTO patient_disease "
                + "(id_patient, snomed_code, status, treatment) "
                + "SELECT ?, ?, ?, ? WHERE NOT EXISTS ("
                + "SELECT 1 FROM patient_disease "
                + "WHERE id_patient = ? AND snomed_code = ?)";

        try (Connection conn = Connexio.getConnexio();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mp.getIdPatient());
            ps.setString(2, mp.getSnomedCode());
            ps.setString(3, mp.getStatus());
            ps.setString(4, mp.getTractament());
            ps.setInt(5, mp.getIdPatient());
            ps.setString(6, mp.getSnomedCode());

            return ps.executeUpdate() > 0;
        }
    }

    // Apartat 2: Cerca de pacient per DNI/NIE
    public Pacient findBydniNie(String dni_nie) throws SQLException {
        String sql = "SELECT * FROM patient WHERE nif = ?";
        try (Connection conn = Connexio.getConnexio();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni_nie);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return pacientDelResultSet(rs);
                }
            }
        }
        return null;
    }

    // Apartat 3: Malalties del pacient
    public List<MalaltiaPacient> findDiseaseBydniNie(String dni_nie) throws SQLException {
        List<MalaltiaPacient> malalties = new ArrayList<>();
        String sql = "SELECT pd.id_diagnosis, p.id_patient, p.nif, p.given_name, p.family_name, "
                + "d.snomed_code, d.name_disease, pd.status, pd.treatment "
                + "FROM patient p JOIN patient_disease pd ON p.id_patient = pd.id_patient "
                + "JOIN disease d ON pd.snomed_code = d.snomed_code WHERE p.nif = ? ORDER BY pd.id_diagnosis";
        try (Connection conn = Connexio.getConnexio(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni_nie);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    malalties.add(new MalaltiaPacient(rs.getInt("id_diagnosis"), rs.getInt("id_patient"),
                            rs.getString("nif"), rs.getString("given_name"), rs.getString("family_name"),
                            rs.getString("snomed_code"), rs.getString("name_disease"),
                            rs.getString("status"), rs.getString("treatment")));
                }
            }
        }
        return malalties;
    }

    // Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients() throws SQLException {
        List<Pacient> pacients = new ArrayList<>();
        String sql = "SELECT * FROM patient ORDER BY id_patient";
        try (Connection conn = Connexio.getConnexio();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pacients.add(pacientDelResultSet(rs));
            }
        }
        return pacients;
    }

    // Apartat 5: Modificar l'estat d'una malaltia
    public boolean updateStatus(int idPacient, String snomedCode, String status) throws SQLException {
        String sql = "UPDATE patient_disease SET status = ? WHERE id_diagnosis = (SELECT id_diagnosis FROM patient_disease WHERE id_patient = ? AND snomed_code = ? ORDER BY CASE WHEN LOWER(status) = 'activo' THEN 0 ELSE 1 END, id_diagnosis DESC LIMIT 1)";
        try (Connection conn = Connexio.getConnexio(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idPacient);
            ps.setString(3, snomedCode);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean findMalaltia(String SnomedCode) throws SQLException {
        String sql = "SELECT 1 FROM disease WHERE snomed_code = ?";
        try (Connection conn = Connexio.getConnexio(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, SnomedCode);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public boolean findMalaltiaPacient(String dniPacient, String SnomedCode) throws SQLException {
        String sql = """
        SELECT pd.id_diagnosis
        FROM patient_disease pd
        JOIN patient p ON p.id_patient = pd.id_patient
        WHERE p.nif = ?
        AND pd.snomed_code = ?
        """;
        try (Connection conn = Connexio.getConnexio(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dniPacient);
            ps.setString(2, SnomedCode);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    // Converteix una fila de PostgreSQL en un objecte Pacient.
    private Pacient pacientDelResultSet(ResultSet rs) throws SQLException {
        Pacient p = new Pacient();
        p.setIdPatient(rs.getInt("id_patient"));
        p.setNom(rs.getString("given_name"));
        p.setCognoms(rs.getString("family_name"));
        p.setDniNie(rs.getString("nif"));
        Date birthDate = rs.getDate("birth_date");
        p.setDataNaixement(birthDate == null ? null : birthDate.toLocalDate());
        p.setGenere(rs.getString("gender"));
        p.setAdreca(rs.getString("address"));
        p.setCiutat(rs.getString("city"));
        p.setCodiPostal(rs.getString("postal_code"));
        p.setPais(rs.getString("country"));
        p.setTelefon(rs.getString("telephone"));
        p.setMail(rs.getString("email"));
        return p;
    }
}
