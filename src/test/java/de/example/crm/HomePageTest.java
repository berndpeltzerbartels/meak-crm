package de.example.crm;

import dev.meak.auth.UserAccountImpl;
import dev.meak.context.IntegrationTestContext;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomePageTest {

    @Test
    void startseiteZeigtNurEigeneFaelligeAufgabenUndErledigtEntferntSie() {
        var owner = "start-" + System.nanoTime();
        var fremd = "fremd-" + System.nanoTime();
        var konto = new UserAccountImpl();
        konto.setUserId(owner);
        konto.setPreferredUsername(owner);
        konto.setRoles(Set.of("VERTRIEB"));

        var context = IntegrationTestContext.builder()
                .withBasePackageClass(Application.class)
                .withLoggedInUser(konto)
                .build();
        var crm = context.getSingleton(CrmService.class);
        var heute = LocalDate.now();

        long firma = crm.firmaSpeichern(owner, null, new Formulare.Firma("Startseiten-Testfirma", "", "", "", ""));
        crm.wiedervorlageSpeichern(owner, firma, new Formulare.Wiedervorlage("Überfällige Aufgabe", heute.minusDays(3)));
        crm.wiedervorlageSpeichern(owner, firma, new Formulare.Wiedervorlage("Zukünftige Aufgabe", heute.plusDays(3)));

        long fremdeFirma = crm.firmaSpeichern(fremd, null, new Formulare.Firma("Fremde Testfirma", "", "", "", ""));
        crm.wiedervorlageSpeichern(fremd, fremdeFirma, new Formulare.Wiedervorlage("Fremde Aufgabe", heute.minusDays(1)));

        long ueberfaellig = idVon(crm.faelligeWiedervorlagen(owner, heute), "Überfällige Aufgabe");
        long zukunft = idVon(crm.wiedervorlagenZuFirma(owner, firma, heute), "Zukünftige Aufgabe");
        long fremdeAufgabe = idVon(crm.faelligeWiedervorlagen(fremd, heute), "Fremde Aufgabe");

        var client = context.openPage("/index.html");
        var doc = client.getDocument();
        assertNotNull(doc.getElementById("zeile-" + ueberfaellig));
        assertNull(doc.getElementById("zeile-" + zukunft), "Künftige Aufgaben gehören nicht auf die Startseite");
        assertNull(doc.getElementById("zeile-" + fremdeAufgabe), "Fremde Aufgaben dürfen nicht sichtbar sein");

        doc.getElementById("erledigt-" + ueberfaellig).click();

        assertNull(client.getDocument().getElementById("zeile-" + ueberfaellig));
        assertTrue(crm.faelligeWiedervorlagen(owner, heute).isEmpty());
    }

    private static long idVon(java.util.List<Ansichten.WiedervorlageZeile> zeilen, String titel) {
        return zeilen.stream()
                .filter(z -> z.titel().equals(titel))
                .findFirst()
                .orElseThrow()
                .id();
    }
}
