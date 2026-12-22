package de.example.crm;

import dev.meak.validation.EMail;
import dev.meak.validation.LabelKey;
import dev.meak.validation.Mandatory;
import dev.meak.validation.MaxLength;
import java.time.LocalDate;

/** Eingabeformulare. Werte wie ID, Besitzer oder Erledigt-Status gehören nie hierher. */
final class Formulare {
    private Formulare() {}

    record Firma(
            @Mandatory @LabelKey("firma.name") @MaxLength(200) String name,
            @MaxLength(120) String ort,
            @MaxLength(120) String branche,
            @MaxLength(60) String telefon,
            @MaxLength(200) String webseite) {

        static Firma leer() {
            return new Firma("", "", "", "", "");
        }
    }

    record Kontakt(
            @Mandatory @LabelKey("kontakt.vorname") @MaxLength(120) String vorname,
            @Mandatory @LabelKey("kontakt.nachname") @MaxLength(120) String nachname,
            @EMail @MaxLength(254) String email,
            @MaxLength(60) String telefon,
            @MaxLength(120) String funktion) {

        static Kontakt leer() {
            return new Kontakt("", "", "", "", "");
        }
    }

    record Notiz(@Mandatory @LabelKey("notiz.inhalt") @MaxLength(4000) String inhalt) {}

    record Wiedervorlage(
            @Mandatory @LabelKey("wiedervorlage.titel") @MaxLength(200) String titel,
            @Mandatory @LabelKey("wiedervorlage.faellig") LocalDate faellig) {}
}
