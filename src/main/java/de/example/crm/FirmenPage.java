package de.example.crm;

import dev.meak.Authenticated;
import dev.meak.ModelData;
import dev.meak.NullAllowed;
import dev.meak.Page;
import dev.meak.QueryParameter;
import dev.meak.UserId;
import java.util.List;

/** Firmenliste mit Suche nach Firmen- oder Ansprechpartner-Name. */
@Page("/firmen.html")
@Authenticated
class FirmenPage {
    private final CrmService crm;

    FirmenPage(CrmService crm) {
        this.crm = crm;
    }

    @ModelData("benutzer")
    String benutzer(@UserId String owner) {
        return Team.anzeigename(owner);
    }

    @ModelData("suchbegriff")
    String suchbegriff(@QueryParameter("q") @NullAllowed String q) {
        return q == null ? "" : q;
    }

    @ModelData("firmen")
    List<Ansichten.FirmaZeile> firmen(@UserId String owner, @QueryParameter("q") @NullAllowed String q) {
        return crm.firmenliste(owner, q);
    }
}
