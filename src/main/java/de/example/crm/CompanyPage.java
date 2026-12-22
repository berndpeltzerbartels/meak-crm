package de.example.crm;

import dev.meak.Action;
import dev.meak.ActionParameter;
import dev.meak.Authenticated;
import dev.meak.FormData;
import dev.meak.ModelData;
import dev.meak.NullAllowed;
import dev.meak.Page;
import dev.meak.PageResponse;
import dev.meak.PageUrlResponse;
import dev.meak.QueryParameter;
import dev.meak.UserId;
import java.time.LocalDate;
import java.util.List;

/**
 * Firmenseite: Stammdaten, Ansprechpartner, Gesprächsnotizen und Wiedervorlagen.
 * /firma.html legt eine neue Firma an, ?id=5 zeigt Firma 5, ?id=5&amp;kontakt=3 bearbeitet Ansprechpartner 3.
 */
@Page("/firma.html")
@Authenticated
class CompanyPage {
    private final CrmService crm;

    CompanyPage(CrmService crm) {
        this.crm = crm;
    }

    @ModelData("benutzer")
    String benutzer(@UserId String owner) {
        return Team.anzeigename(owner);
    }

    @ModelData("firmaId")
    Long firmaId(@QueryParameter("id") @NullAllowed Long id) {
        return id;
    }

    @ModelData("neu")
    boolean neu(@QueryParameter("id") @NullAllowed Long id) {
        return id == null;
    }

    @ModelData("gefunden")
    boolean gefunden(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id != null && crm.firmaFuer(owner, id).isPresent();
    }

    @ModelData("nichtGefunden")
    boolean nichtGefunden(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id != null && crm.firmaFuer(owner, id).isEmpty();
    }

    @ModelData("firmenname")
    String firmenname(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id == null ? "Neue Firma" : crm.firmenname(owner, id).orElse("Firma nicht gefunden");
    }

    @FormData("firma")
    Formulare.Firma firma(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id == null ? Formulare.Firma.leer() : crm.firmaFormular(owner, id);
    }

    @ModelData("kontakte")
    List<Ansichten.KontaktZeile> kontakte(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id == null ? List.of() : crm.kontakteZuFirma(owner, id);
    }

    @ModelData("kontaktBearbeiten")
    boolean kontaktBearbeiten(@QueryParameter("kontakt") @NullAllowed Long kontakt) {
        return kontakt != null;
    }

    @FormData("kontakt")
    Formulare.Kontakt kontakt(@UserId String owner,
                              @QueryParameter("id") @NullAllowed Long id,
                              @QueryParameter("kontakt") @NullAllowed Long kontakt) {
        return id == null ? Formulare.Kontakt.leer() : crm.kontaktFormular(owner, id, kontakt);
    }

    @ModelData("notizen")
    List<Ansichten.NotizZeile> notizen(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id == null ? List.of() : crm.notizenZuFirma(owner, id);
    }

    @FormData("notiz")
    Formulare.Notiz notiz() {
        return new Formulare.Notiz("");
    }

    @ModelData("wiedervorlagen")
    List<Ansichten.WiedervorlageZeile> wiedervorlagen(@UserId String owner, @QueryParameter("id") @NullAllowed Long id) {
        return id == null ? List.of() : crm.wiedervorlagenZuFirma(owner, id, LocalDate.now());
    }

    @FormData("wiedervorlage")
    Formulare.Wiedervorlage wiedervorlage() {
        return new Formulare.Wiedervorlage("", LocalDate.now().plusDays(7));
    }

    @Action("firmaSpeichern")
    @Authenticated
    PageResponse firmaSpeichern(@UserId String owner,
                                @QueryParameter("id") @NullAllowed Long firmaId,
                                @FormData("firma") Formulare.Firma form) {
        long id = crm.firmaSpeichern(owner, firmaId, form);
        return new PageResponse(CompanyPage.class).queryParameter("id", id);
    }

    @Action("kontaktSpeichern")
    @Authenticated
    void kontaktSpeichern(@UserId String owner, @QueryParameter("id") long firmaId,
                          @FormData("kontakt") Formulare.Kontakt form) {
        crm.kontaktSpeichern(owner, firmaId, null, form);
    }

    @Action("kontaktAendern")
    @Authenticated
    PageUrlResponse kontaktAendern(@UserId String owner, @QueryParameter("id") long firmaId,
                                   @QueryParameter("kontakt") long kontaktId,
                                   @FormData("kontakt") Formulare.Kontakt form) {
        crm.kontaktSpeichern(owner, firmaId, kontaktId, form);
        return new PageUrlResponse("/firma.html?id=" + firmaId);
    }

    @Action("notizSpeichern")
    @Authenticated
    void notizSpeichern(@UserId String owner,
                        @QueryParameter("id") long firmaId,
                        @FormData("notiz") Formulare.Notiz form) {
        crm.notizSpeichern(owner, firmaId, form);
    }

    @Action("wiedervorlageSpeichern")
    @Authenticated
    void wiedervorlageSpeichern(@UserId String owner,
                                @QueryParameter("id") long firmaId,
                                @FormData("wiedervorlage") Formulare.Wiedervorlage form) {
        crm.wiedervorlageSpeichern(owner, firmaId, form);
    }

    @Action("erledigt")
    @Authenticated
    void erledigt(@UserId String owner, @ActionParameter("id") Long id) {
        crm.alsErledigtMarkieren(owner, id);
    }
}
