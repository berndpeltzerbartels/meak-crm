package de.example.crm;

/** Anzeigewerte für die Oberfläche, bereits auf Deutsch formatiert. */
final class Ansichten {
    private Ansichten() {}

    record FirmaZeile(long id, String name, String ort, String branche, String ansprechpartner) {}

    record KontaktZeile(long id, String name, String email, String telefon, String funktion) {}

    record NotizZeile(String zeitpunkt, String inhalt) {}

    record WiedervorlageZeile(
            long id,
            String titel,
            String firma,
            long firmaId,
            String faellig,
            String status,
            boolean ueberfaellig) {}
}
