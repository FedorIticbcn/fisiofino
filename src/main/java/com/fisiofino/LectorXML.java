package com.fisiofino;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.xml.XMLConstants;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

/**
 * Llegeix un XML amb DOM i en mostra el contingut sense conèixer-ne l'estructura.
 *
 * Important: amb DOM, builder.parse() llegeix TOT el fitxer i construeix l'arbre
 * sencer en memòria. Només després el recorrem i el mostrem.
 */
public class LectorXML {


    public static List<Pacient> llegirPacients(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
            Document doc = obtenirDocument(entradaXML);
            Element arrel = doc.getDocumentElement();
            List<Pacient> pacients = new ArrayList<>();

            // Comencem el recorregut recursiu per l'arrel, al nivell 0
            recorrer(arrel, 0,pacients,new ArrayList<>());
            return pacients;
    }

    public static List<MalaltiaPacient> llegirMalalties(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
            Document doc = obtenirDocument(entradaXML);
            Element arrel = doc.getDocumentElement();
            List<MalaltiaPacient> malalties = new ArrayList<>();

            // Comencem el recorregut recursiu per l'arrel, al nivell 0
            recorrer(arrel, 0,new ArrayList<>(),malalties);
            return malalties;
    }

    /**
     * Carrega el fitxer XML (Path de NIO) i retorna l'arbre DOM.
     * parse() no accepta un Path, per això li passem un InputStream de NIO.
     */
    public static Document obtenirDocument(Path entradaXML)
            throws IOException, ParserConfigurationException, SAXException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();

        try (InputStream is = Files.newInputStream(entradaXML)) {
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();   // fusiona nodes de text adjacents
            return doc;
        }
    }

    /**
     * Recorre recursivament l'arbre a partir d'un node.
     *  - Cas base 1: el node no és un element (text de la indentació) -> no fem res.
     *  - Cas base 2: element fulla (només conté text) -> el mostrem i tornem.
     *  - Cas recursiu: element pare -> el mostrem i explorem els seus fills.
     *
     * node:   node que estem visitant
     * nivell: profunditat dins l'arbre (0 = arrel, 1 = registres com <alumne>..., 
     *                                   2 = registres com <nom>)
     */
    public static void recorrer(Node node, int nivell, List<Pacient> pacients, List<MalaltiaPacient> malPacients) {
        
        recorrer(node, nivell, pacients, malPacients, null, null);
    }

    private static void recorrer(Node node, int nivell, List<Pacient> pacients,
            List<MalaltiaPacient> malPacients, Pacient p, MalaltiaPacient mp) {
        if (node.getNodeType() != Node.ELEMENT_NODE) return;
        Element e = (Element) node;
        String nom = e.getNodeName();
        if (nom.equals("ClinicalDocument")) p = new Pacient();
        if (p == null) {
            NodeList fills = node.getChildNodes();
            for (int i = 0; i < fills.getLength(); i++)
                recorrer(fills.item(i), nivell + 1, pacients, malPacients, null, null);
            return;
        }
        if (nom.equals("problem")) {
            mp = new MalaltiaPacient();
            mp.setDniPacient(p.getDniNie());
            mp.setNomPacient(p.getNom());
            mp.setCognomsPacient(p.getCognoms());
        }
        if (mp != null) {
            switch (nom) {
                case "code" -> {
                    if (e.getParentNode().getNodeName().equals("problem")) {
                        mp.setSnomedCode(e.getAttribute("code"));
                        mp.setNomMalaltia(e.getTextContent().trim());
                    }
                }
                case "status" -> mp.setStatus(e.getTextContent().trim());
                case "medication" -> {
                    String medicament = e.getTextContent().trim();
                    String anterior = mp.getTractament();
                    mp.setTractament(anterior == null ? medicament : anterior + "; " + medicament);
                }
            }
        } else if (dinsRecordTarget(e)) {
            String text = e.getTextContent().trim();
            switch (nom) {
                case "given" -> p.setNom(text);
                case "family" -> p.setCognoms(text);
                case "dni", "nie" -> p.setDniNie(text);
                case "streetAddressLine" -> p.setAdreca(text);
                case "city" -> p.setCiutat(text);
                case "postalCode" -> p.setCodiPostal(text);
                case "country" -> p.setPais(text);
                case "administrativeGenderCode" -> p.setGenere(e.getAttribute("code"));
                case "birthTime" -> p.setDataNaixement(LocalDate.parse(e.getAttribute("value"), DateTimeFormatter.BASIC_ISO_DATE));
                case "telecom" -> {
                    String valor = e.getAttribute("value");
                    if (valor.startsWith("tel:")) p.setTelefon(valor.substring(4));
                    if (valor.startsWith("mailto:")) p.setMail(valor.substring(7));
                }
            }
        }
        if (!esFulla(node)) {
            NodeList fills = node.getChildNodes();
            for (int i = 0; i < fills.getLength(); i++)
                recorrer(fills.item(i), nivell + 1, pacients, malPacients, p, mp);
        }
        if (nom.equals("problem")) {
            if (mp == null || mp.getDniPacient() == null || mp.getDniPacient().isBlank()
                    || mp.getSnomedCode() == null || mp.getSnomedCode().isBlank()
                    || mp.getNomMalaltia() == null || mp.getNomMalaltia().isBlank()
                    || mp.getStatus() == null || mp.getStatus().isBlank())
                throw new IllegalArgumentException("Diagnòstic incomplet al XML");
            malPacients.add(mp);
        }
        if (nom.equals("ClinicalDocument")) {
            if (p.getDniNie() == null || p.getDniNie().isBlank())
                throw new IllegalArgumentException("Pacient sense DNI/NIE al XML");
            pacients.add(p);
        }
    }

    private static boolean dinsRecordTarget(Node node) {
        for (Node pare = node.getParentNode(); pare != null; pare = pare.getParentNode()) {
            if (pare.getNodeName().equals("recordTarget")) return true;
        }
        return false;
    }

    /**
     * Un element és fulla si no té cap fill de tipus element (només text, o res).
     * Atenció: un element buit també es considera fulla.
     */
    static boolean esFulla(Node node) {
        NodeList fills = node.getChildNodes();
        for (int i = 0; i < fills.getLength(); i++) {
            if (fills.item(i).getNodeType() == Node.ELEMENT_NODE) return false;
        }
        return true;
    }
}
