package de.example.crm;

import dev.meak.context.IntegrationTestContext;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnershipTest {
    @Test
    void sameCompanyNameDoesNotExposeAnotherPersonsRecords() {
        var ctx = IntegrationTestContext.builder().withBasePackageClass(Application.class).build();
        var crm = ctx.getSingleton(CrmService.class);
        String owner = "vertrieb1", other = "vertrieb2";
        var form = new Formulare.Firma("Westwind", "", "", "", "");
        long id = crm.firmaSpeichern(owner, null, form);
        long foreign = crm.firmaSpeichern(other, null, form);
        for (String name : List.of("Jana", "Tim")) {
            crm.kontaktSpeichern(owner, id, null, new Formulare.Kontakt(name, "Ebert", "", "", ""));
        }
        var contact = new Formulare.Kontakt("Eva", "Fremd", "", "", "");
        crm.kontaktSpeichern(other, foreign, null, contact);
        assertEquals(1, crm.firmenliste(owner, "WESTwind").size());
        assertEquals(1, crm.firmenliste(owner, "ebert").size());
        assertTrue(crm.firmenliste(owner, "Fremd").isEmpty());
        assertTrue(crm.firmaFuer(owner, foreign).isEmpty());
        assertTrue(crm.kontakteZuFirma(owner, foreign).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> crm.firmaSpeichern(owner, foreign, form));
        long contactId = crm.kontakteZuFirma(other, foreign).get(0).id();
        assertThrows(IllegalArgumentException.class, () -> crm.kontaktSpeichern(owner, id, contactId, contact));
        assertThrows(IllegalArgumentException.class, () -> crm.notizSpeichern(owner, foreign, new Formulare.Notiz("Fremde Notiz")));
        var today = LocalDate.of(2026, 12, 31);
        for (int days : List.of(0, 1, -1)) {
            crm.wiedervorlageSpeichern(owner, id, new Formulare.Wiedervorlage("Termin " + days, today.plusDays(days)));
        }
        var due = crm.faelligeWiedervorlagen(owner, today);
        assertEquals(List.of("Termin -1", "Termin 0"), due.stream().map(Ansichten.WiedervorlageZeile::titel).toList());
        long first = due.get(0).id();
        assertThrows(IllegalArgumentException.class, () -> crm.alsErledigtMarkieren(other, first));
        assertEquals(2, crm.faelligeWiedervorlagen(owner, today).size());
        crm.alsErledigtMarkieren(owner, first);
        assertEquals(List.of(due.get(1)), crm.faelligeWiedervorlagen(owner, today));
    }

    @Test
    void zeroIsAnExistingRecordLookupAndNeverAnInstructionToInsert() {
        var ctx = IntegrationTestContext.builder().withBasePackageClass(Application.class).build();
        var crm = ctx.getSingleton(CrmService.class);
        var owner = "test-zero";
        var form = new Formulare.Firma("Westwind", "", "", "", "");
        assertThrows(IllegalArgumentException.class, () -> crm.firmaSpeichern(owner, 0L, form));
        assertTrue(crm.firmenliste(owner, "").isEmpty());

        long id = crm.firmaSpeichern(owner, null, form);
        var contact = new Formulare.Kontakt("Eva", "Winter", "", "", "");
        assertThrows(IllegalArgumentException.class, () -> crm.kontaktSpeichern(owner, id, 0L, contact));
        assertTrue(crm.kontakteZuFirma(owner, id).isEmpty());
    }
}
