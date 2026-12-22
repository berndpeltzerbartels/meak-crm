package de.example.crm;

import dev.meak.context.Component;
import java.time.LocalDate;

/**
 * Legt beim allerersten Start fiktive Beispieldaten an, solange es noch keine Firmen gibt.
 * Alle Namen, Firmen und Adressen sind erfunden.
 */
@Component
class Demodaten implements Beispieldaten {
    private final CrmService crm;

    Demodaten(CrmService crm) {
        this.crm = crm;
    }

    @Override
    public void anlegen(LocalDate heute) {
        if (crm.hatFirmen("anna") || crm.hatFirmen("ben") || crm.hatFirmen("clara")) {
            return;
        }

        long nordlicht = crm.firmaSpeichern("anna", null,
                new Formulare.Firma("Nordlicht Energie GmbH", "Kiel", "Energieversorgung", "0431 000100", "nordlicht.example"));
        crm.kontaktSpeichern("anna", nordlicht, null,
                new Formulare.Kontakt("Lena", "Frisch", "lena.frisch@nordlicht.example", "0431 000101", "Einkaufsleitung"));
        crm.notizSpeichern("anna", nordlicht,
                new Formulare.Notiz("Erstgespräch: Interesse an einem Rahmenvertrag für die Wartung der Netzstationen."));
        crm.wiedervorlageSpeichern("anna", nordlicht,
                new Formulare.Wiedervorlage("Angebot nachfassen", heute.minusDays(5)));
        crm.wiedervorlageSpeichern("anna", nordlicht,
                new Formulare.Wiedervorlage("Termin für Vor-Ort-Besichtigung vereinbaren", heute.plusDays(7)));

        long feldmann = crm.firmaSpeichern("anna", null,
                new Formulare.Firma("Feldmann & Söhne Logistik KG", "Bremen", "Logistik", "0421 000200", "feldmann.example"));
        crm.kontaktSpeichern("anna", feldmann, null,
                new Formulare.Kontakt("Jonas", "Feldmann", "jonas@feldmann.example", "", "Geschäftsführung"));
        crm.wiedervorlageSpeichern("anna", feldmann,
                new Formulare.Wiedervorlage("Preisangebot Lagerdienstleistung nachfassen", heute.minusDays(2)));
        crm.wiedervorlageSpeichern("anna", feldmann,
                new Formulare.Wiedervorlage("Vertragsentwurf versenden", heute));

        long kastanienhof = crm.firmaSpeichern("ben", null,
                new Formulare.Firma("Kastanienhof Verlag GmbH", "Leipzig", "Verlagswesen", "0341 000300", "kastanienhof.example"));
        crm.kontaktSpeichern("ben", kastanienhof, null,
                new Formulare.Kontakt("Mira", "Kastanie", "mira@kastanienhof.example", "", "Herstellung"));
        crm.notizSpeichern("ben", kastanienhof,
                new Formulare.Notiz("Frau Kastanie möchte die Lizenzbedingungen für Hörbücher prüfen lassen."));
        crm.wiedervorlageSpeichern("ben", kastanienhof,
                new Formulare.Wiedervorlage("Rückruf wegen Lizenzanfrage", heute.minusDays(10)));

        long quellwerk = crm.firmaSpeichern("ben", null,
                new Formulare.Firma("Quellwerk Wasseraufbereitung GmbH", "Freiburg", "Umwelttechnik", "0761 000400", ""));
        crm.kontaktSpeichern("ben", quellwerk, null,
                new Formulare.Kontakt("Tobias", "Quell", "", "0761 000401", "Technische Leitung"));
        crm.wiedervorlageSpeichern("ben", quellwerk,
                new Formulare.Wiedervorlage("Referenzbesuch vorschlagen", heute.plusDays(14)));

        long blauwald = crm.firmaSpeichern("clara", null,
                new Formulare.Firma("Blauwald Umwelttechnik GmbH", "Dresden", "Umwelttechnik", "0351 000500", "blauwald.example"));
        crm.kontaktSpeichern("clara", blauwald, null,
                new Formulare.Kontakt("Sophie", "Blau", "sophie.blau@blauwald.example", "", "Projektleitung"));
        crm.wiedervorlageSpeichern("clara", blauwald,
                new Formulare.Wiedervorlage("Demo-Termin bestätigen", heute.minusDays(1)));

        long spurwechsel = crm.firmaSpeichern("clara", null,
                new Formulare.Firma("Atelier Spurwechsel KG", "Berlin", "Design", "", ""));
        crm.kontaktSpeichern("clara", spurwechsel, null,
                new Formulare.Kontakt("Felix", "Spur", "", "", "Inhaber"));
        crm.notizSpeichern("clara", spurwechsel,
                new Formulare.Notiz("Kurzes Telefonat: Projekt im Frühjahr, bitte im Januar erneut melden."));
    }
}
