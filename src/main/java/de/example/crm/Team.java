package de.example.crm;

import dev.meak.auth.LocalCredentialRepository;
import dev.meak.auth.LocalCredentialService;
import dev.meak.auth.UserAccountImpl;
import dev.meak.auth.UserAccountService;
import dev.meak.context.AppContextInitializedEvent;
import dev.meak.context.Component;
import dev.meak.context.EventListener;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Die Vertriebsmitarbeitenden, die sich anmelden dürfen. Alle Namen sind fiktiv.
 * Beim ersten Start erhalten fehlende Konten das Startpasswort aus der
 * Umgebungsvariable CRM_STARTPASSWORT. Danach bitte das Passwort ersetzen.
 */
@Component
class Team implements UserAccountService<UserAccountImpl> {
    static final Map<String, String> MITGLIEDER = Map.of(
            "anna", "Anna Albrecht",
            "ben", "Ben Berger",
            "clara", "Clara Conrad");

    private final LocalCredentialRepository zugangsdaten;
    private final LocalCredentialService passwoerter;

    Team(LocalCredentialRepository zugangsdaten, LocalCredentialService passwoerter) {
        this.zugangsdaten = zugangsdaten;
        this.passwoerter = passwoerter;
    }

    @EventListener
    public void kontenEinrichten(AppContextInitializedEvent event) {
        String startpasswort = System.getenv("CRM_STARTPASSWORT");
        if (startpasswort == null || startpasswort.isBlank()) {
            System.err.println("CRM_STARTPASSWORT ist nicht gesetzt: Es werden keine Konten angelegt.");
            return;
        }
        for (String id : MITGLIEDER.keySet()) {
            if (zugangsdaten.findByUserId(id).isEmpty()) {
                passwoerter.setPassword(id, startpasswort);
            }
        }
    }

    static String anzeigename(String userId) {
        return MITGLIEDER.getOrDefault(userId, userId);
    }

    @Override
    public Optional<UserAccountImpl> getUserAccount(String userId) {
        if (userId == null || !MITGLIEDER.containsKey(userId)) {
            return Optional.empty();
        }
        var konto = new UserAccountImpl();
        konto.setUserId(userId);
        konto.setPreferredUsername(MITGLIEDER.get(userId));
        konto.setRoles(Set.of("VERTRIEB"));
        return Optional.of(konto);
    }

    @Override
    public void saveUserAccount(UserAccountImpl user) {
        throw new UnsupportedOperationException("Konten werden nur über die Anmeldung gepflegt.");
    }
}
