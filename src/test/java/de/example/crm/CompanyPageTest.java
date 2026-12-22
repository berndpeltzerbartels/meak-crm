package de.example.crm;

import dev.meak.auth.UserAccountImpl;
import dev.meak.context.IntegrationTestContext;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompanyPageTest {
    @Test
    void neuerKontaktGehoertDirektNachAnlegenZurGespeichertenFirma() {
        var user = new UserAccountImpl();
        user.setUserId("test-firma");
        user.setPreferredUsername("test-firma");
        user.setRoles(Set.of("VERTRIEB"));
        var context = IntegrationTestContext.builder()
                .withBasePackageClass(Application.class)
                .withLoggedInUser(user)
                .build();
        var client = context.openPage("/firma.html");
        var doc = client.getDocument();
        doc.getInputElementById("name").setValue("Westwind GmbH");
        doc.getElementById("firma-speichern").click();

        doc = client.getDocument();
        doc.getInputElementById("vorname").setValue("Tina");
        doc.getInputElementById("nachname").setValue("Winter");
        doc.getElementById("kontakt-speichern").click();

        var crm = context.getSingleton(CrmService.class);
        var treffer = crm.firmenliste("test-firma", "Winter");
        assertEquals(1, treffer.size());
        assertEquals("Westwind GmbH", treffer.get(0).name());
    }
}
