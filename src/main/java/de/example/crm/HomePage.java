package de.example.crm;

import dev.meak.Action;
import dev.meak.ActionParameter;
import dev.meak.Authenticated;
import dev.meak.ModelData;
import dev.meak.Page;
import dev.meak.UserId;
import dev.meak.WelcomePage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Startseite: heute fällige und überfällige Wiedervorlagen, die ältesten zuerst. */
@WelcomePage
@Page("/index.html")
@Authenticated
class HomePage {
    private final CrmService crm;

    HomePage(CrmService crm) {
        this.crm = crm;
    }

    @ModelData("benutzer")
    String benutzer(@UserId String owner) {
        return Team.anzeigename(owner);
    }

    @ModelData("stand")
    String stand() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    @ModelData("wiedervorlagen")
    List<Ansichten.WiedervorlageZeile> wiedervorlagen(@UserId String owner) {
        return crm.faelligeWiedervorlagen(owner, LocalDate.now());
    }

    @Action("erledigt")
    @Authenticated
    void erledigt(@UserId String owner, @ActionParameter("id") Long id) {
        crm.alsErledigtMarkieren(owner, id);
    }
}
