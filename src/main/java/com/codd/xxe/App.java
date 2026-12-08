package com.codd.xxe;

import java.io.StringReader;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.xml.sax.InputSource;

public class App {
    private static final String XML = "<!DOCTYPE x [<!ENTITY e SYSTEM 'file:demo-secret.txt'>]><x>&e;</x>";

    public static void main(String[] args) throws Exception {
        System.out.println("Vulnerable: " + parse(false));
        try {
            System.out.println("Fixed: " + parse(true));
        } catch (Exception e) {
            System.out.println("Fixed: blocked XXE");
        }
    }

    private static String parse(boolean safe) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        if (safe) {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        }
        var builder = factory.newDocumentBuilder();
        builder.setEntityResolver((publicId, systemId) ->
                new InputSource(App.class.getResourceAsStream("/secret.txt")));
        return builder.parse(new InputSource(new StringReader(XML)))
                .getDocumentElement().getTextContent().trim();
    }
}
