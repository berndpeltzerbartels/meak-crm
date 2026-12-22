package de.example.crm;

import dev.meak.context.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Fachlogik des CRM. Jede Methode bekommt den angemeldeten Besitzer und prüft,
 * dass nur eigene Firmen, Ansprechpartner, Notizen und Wiedervorlagen berührt werden.
 */
@Component
class CrmService {
    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter ZEITPUNKT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final CompanyRepository firmen;
    private final ContactRepository kontakte;
    private final NoteRepository notizen;
    private final ReminderRepository wiedervorlagen;

    CrmService(CompanyRepository firmen, ContactRepository kontakte,
               NoteRepository notizen, ReminderRepository wiedervorlagen) {
        this.firmen = firmen;
        this.kontakte = kontakte;
        this.notizen = notizen;
        this.wiedervorlagen = wiedervorlagen;
    }

    // ---------- Firmen ----------

    boolean hatFirmen(String owner) {
        return !firmen.findByOwner(owner).isEmpty();
    }

    /** Suche nach Firmenname oder Ansprechpartner-Name, ohne Groß-/Kleinschreibung. */
    List<Ansichten.FirmaZeile> firmenliste(String owner, String suche) {
        String begriff = suche == null ? "" : suche.strip().toLowerCase(Locale.GERMAN);
        var eigeneKontakte = kontakte.findByOwner(owner);
        return firmen.findByOwner(owner).stream()
                .filter(f -> begriff.isEmpty() || passtZurSuche(f, eigeneKontakte, begriff))
                .map(f -> new Ansichten.FirmaZeile(
                        f.id,
                        f.name,
                        leerWennNull(f.city),
                        leerWennNull(f.industry),
                        ansprechpartnerText(f.id, eigeneKontakte)))
                .toList();
    }

    Optional<CompanyEntity> firmaFuer(String owner, long id) {
        return firmen.findById(id).filter(f -> owner.equals(f.ownerId));
    }

    Optional<String> firmenname(String owner, long id) {
        return firmaFuer(owner, id).map(f -> f.name);
    }

    Formulare.Firma firmaFormular(String owner, long id) {
        return firmaFuer(owner, id)
                .map(f -> new Formulare.Firma(
                        f.name, leerWennNull(f.city), leerWennNull(f.industry),
                        leerWennNull(f.phone), leerWennNull(f.website)))
                .orElse(Formulare.Firma.leer());
    }

    /** Legt eine Firma an (id = null) oder ändert eine eigene. Gibt die Firmen-ID zurück. */
    long firmaSpeichern(String owner, Long id, Formulare.Firma form) {
        CompanyEntity f = id == null ? new CompanyEntity() : eigeneFirma(owner, id);
        if (id == null) {
            f.ownerId = owner;
        }
        f.name = form.name().strip();
        f.city = leerZuNull(form.ort());
        f.industry = leerZuNull(form.branche());
        f.phone = leerZuNull(form.telefon());
        f.website = leerZuNull(form.webseite());
        firmen.save(f);
        return f.id;
    }

    private CompanyEntity eigeneFirma(String owner, long id) {
        return firmaFuer(owner, id).orElseThrow(() -> new IllegalArgumentException("Die Firma wurde nicht gefunden."));
    }

    // ---------- Ansprechpartner ----------

    List<Ansichten.KontaktZeile> kontakteZuFirma(String owner, long firmaId) {
        return kontakte.findByCompany(owner, firmaId).stream()
                .map(k -> new Ansichten.KontaktZeile(
                        k.id,
                        k.firstName + " " + k.lastName,
                        leerWennNull(k.email),
                        leerWennNull(k.phone),
                        leerWennNull(k.funktion)))
                .toList();
    }

    Formulare.Kontakt kontaktFormular(String owner, long firmaId, Long kontaktId) {
        if (kontaktId == null) {
            return Formulare.Kontakt.leer();
        }
        return eigenerKontakt(owner, firmaId, kontaktId)
                .map(k -> new Formulare.Kontakt(
                        k.firstName, k.lastName, leerWennNull(k.email),
                        leerWennNull(k.phone), leerWennNull(k.funktion)))
                .orElse(Formulare.Kontakt.leer());
    }

    /** Legt einen Ansprechpartner an (kontaktId = null) oder ändert einen eigenen dieser Firma. */
    void kontaktSpeichern(String owner, long firmaId, Long kontaktId, Formulare.Kontakt form) {
        eigeneFirma(owner, firmaId);
        ContactEntity k = kontaktId == null
                ? new ContactEntity()
                : eigenerKontakt(owner, firmaId, kontaktId)
                        .orElseThrow(() -> new IllegalArgumentException("Der Ansprechpartner wurde nicht gefunden."));
        k.ownerId = owner;
        k.companyId = firmaId;
        k.firstName = form.vorname().strip();
        k.lastName = form.nachname().strip();
        k.email = leerZuNull(form.email());
        k.phone = leerZuNull(form.telefon());
        k.funktion = leerZuNull(form.funktion());
        kontakte.save(k);
    }

    private Optional<ContactEntity> eigenerKontakt(String owner, long firmaId, long kontaktId) {
        return kontakte.findById(kontaktId)
                .filter(k -> owner.equals(k.ownerId) && Objects.equals(k.companyId, firmaId));
    }

    // ---------- Gesprächsnotizen ----------

    List<Ansichten.NotizZeile> notizenZuFirma(String owner, long firmaId) {
        return notizen.findByCompany(owner, firmaId).stream()
                .map(n -> new Ansichten.NotizZeile(ZEITPUNKT.format(n.createdAt), n.inhalt))
                .toList();
    }

    void notizSpeichern(String owner, long firmaId, Formulare.Notiz form) {
        eigeneFirma(owner, firmaId);
        var n = new NoteEntity();
        n.ownerId = owner;
        n.companyId = firmaId;
        n.inhalt = form.inhalt().strip();
        n.createdAt = LocalDateTime.now();
        notizen.save(n);
    }

    // ---------- Wiedervorlagen ----------

    List<Ansichten.WiedervorlageZeile> wiedervorlagenZuFirma(String owner, long firmaId, LocalDate heute) {
        String name = firmenname(owner, firmaId).orElse("");
        return wiedervorlagen.findOpenByCompany(owner, firmaId).stream()
                .map(w -> zeile(w, name, heute))
                .toList();
    }

    /** Heute fällige und überfällige offene Wiedervorlagen, die ältesten zuerst. */
    List<Ansichten.WiedervorlageZeile> faelligeWiedervorlagen(String owner, LocalDate heute) {
        Map<Long, String> namen = firmen.findByOwner(owner).stream()
                .collect(Collectors.toMap(f -> f.id, f -> f.name, (a, b) -> a, HashMap::new));
        return wiedervorlagen.findOpenDueUntil(owner, heute).stream()
                .map(w -> zeile(w, namen.getOrDefault(w.companyId, ""), heute))
                .toList();
    }

    void wiedervorlageSpeichern(String owner, long firmaId, Formulare.Wiedervorlage form) {
        eigeneFirma(owner, firmaId);
        var w = new ReminderEntity();
        w.ownerId = owner;
        w.companyId = firmaId;
        w.title = form.titel().strip();
        w.dueDate = form.faellig();
        w.done = false;
        wiedervorlagen.save(w);
    }

    void alsErledigtMarkieren(String owner, long id) {
        if (wiedervorlagen.markDone(id, owner) == 0) {
            throw new IllegalArgumentException("Die Wiedervorlage wurde nicht gefunden oder ist schon erledigt.");
        }
    }

    private static Ansichten.WiedervorlageZeile zeile(ReminderEntity w, String firmenname, LocalDate heute) {
        boolean ueberfaellig = w.dueDate.isBefore(heute);
        String status = ueberfaellig ? "Überfällig" : w.dueDate.isEqual(heute) ? "Heute fällig" : "Geplant";
        return new Ansichten.WiedervorlageZeile(
                w.id, w.title, firmenname, w.companyId,
                w.dueDate.format(DATUM), status, ueberfaellig);
    }

    // ---------- Hilfsfunktionen ----------

    private static boolean passtZurSuche(CompanyEntity f, List<ContactEntity> alleKontakte, String begriff) {
        if (f.name.toLowerCase(Locale.GERMAN).contains(begriff)) {
            return true;
        }
        return alleKontakte.stream()
                .filter(k -> Objects.equals(k.companyId, f.id))
                .map(k -> (k.firstName + " " + k.lastName).toLowerCase(Locale.GERMAN))
                .anyMatch(name -> name.contains(begriff));
    }

    private static String ansprechpartnerText(Long firmaId, List<ContactEntity> alleKontakte) {
        return alleKontakte.stream()
                .filter(k -> Objects.equals(k.companyId, firmaId))
                .map(k -> k.firstName + " " + k.lastName)
                .collect(Collectors.joining(", "));
    }

    private static String leerWennNull(String wert) {
        return wert == null ? "" : wert;
    }

    private static String leerZuNull(String wert) {
        return wert == null || wert.isBlank() ? null : wert.strip();
    }
}
