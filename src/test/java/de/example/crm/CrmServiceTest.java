package de.example.crm;

import dev.meak.boot.test.MeakTest;
import dev.meak.context.IntegrationTestContext;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MeakTest(packageClasses = Application.class)
class CrmServiceTest {

    @Test
    void wiedervorlagenSindUeberfaelligeZuerstSortiert(IntegrationTestContext context) {
        var crm = context.getSingleton(CrmService.class);
        var owner = eindeutig("sortierung");
        var heute = LocalDate.now();
        long firma = crm.firmaSpeichern(owner, null, new Formulare.Firma("Testfirma Sortierung", "", "", "", ""));
        crm.wiedervorlageSpeichern(owner, firma, new Formulare.Wiedervorlage("Heute", heute));
        crm.wiedervorlageSpeichern(owner, firma, new Formulare.Wiedervorlage("Vor fünf Tagen", heute.minusDays(5)));
        crm.wiedervorlageSpeichern(owner, firma, new Formulare.Wiedervorlage("Vor neun Tagen", heute.minusDays(9)));
        crm.wiedervorlageSpeichern(owner, firma, new Formulare.Wiedervorlage("Morgen", heute.plusDays(1)));

        List<String> titel = crm.faelligeWiedervorlagen(owner, heute).stream()
                .map(Ansichten.WiedervorlageZeile::titel)
                .toList();

        assertEquals(List.of("Vor neun Tagen", "Vor fünf Tagen", "Heute"), titel);
    }

    @Test
    void suchtNachFirmenUndAnsprechpartnernNurImEigenenBestand(IntegrationTestContext context) {
        var crm = context.getSingleton(CrmService.class);
        var owner = eindeutig("suche");
        var fremd = eindeutig("fremd");
        long eigene = crm.firmaSpeichern(owner, null, new Formulare.Firma("Lichtwerk Testbau GmbH", "Jena", "", "", ""));
        crm.kontaktSpeichern(owner, eigene, null, new Formulare.Kontakt("Mara", "Zeisig", "", "", "Einkauf"));
        crm.firmaSpeichern(fremd, null, new Formulare.Firma("Lichtwerk Fremdbau GmbH", "Erfurt", "", "", ""));

        var nachAnsprechpartner = crm.firmenliste(owner, "zeisig");
        assertEquals(1, nachAnsprechpartner.size());
        assertEquals(eigene, nachAnsprechpartner.get(0).id());

        var nachFirmenname = crm.firmenliste(owner, "LICHTWERK");
        assertEquals(1, nachFirmenname.size());
        assertEquals(eigene, nachFirmenname.get(0).id());

        assertTrue(crm.firmenliste(owner, "fremdbau").isEmpty());
    }

    @Test
    void fremdeFirmaLaesstSichNichtAendernOderMitNotizenVersehen(IntegrationTestContext context) {
        var crm = context.getSingleton(CrmService.class);
        var owner = eindeutig("besitz");
        var angreiferin = eindeutig("angreifer");
        long firma = crm.firmaSpeichern(owner, null, new Formulare.Firma("Besitzgeschützt GmbH", "", "", "", ""));

        assertThrows(IllegalArgumentException.class,
                () -> crm.firmaSpeichern(angreiferin, firma, new Formulare.Firma("Umbenannt", "", "", "", "")));
        assertThrows(IllegalArgumentException.class,
                () -> crm.notizSpeichern(angreiferin, firma, new Formulare.Notiz("Einschleusen")));
        assertEquals("Besitzgeschützt GmbH", crm.firmenname(owner, firma).orElseThrow());
        assertTrue(crm.notizenZuFirma(owner, firma).isEmpty());
    }

    private static String eindeutig(String praefix) {
        return praefix + "-" + System.nanoTime();
    }
}
