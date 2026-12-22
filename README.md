# Vertriebs-CRM

Kleine Webanwendung für ein Vertriebsteam: Firmen, Ansprechpartner, Gesprächsnotizen und Wiedervorlagen.
Gebaut mit [MEAK 0.5.0](https://meak.dev/) (Java 17, MEAK Boot, H2). Alle Daten und Namen sind fiktiv.

![Fällige Wiedervorlagen im Demo-Konto von Anna](docs/uebersicht.png)

## Funktionen

- Anmeldung mit Benutzername und Passwort. Jede Person sieht nur die eigenen Firmen, Ansprechpartner, Notizen und Wiedervorlagen.
- Suche nach Firmenname oder Name eines Ansprechpartners.
- Firmen anlegen und bearbeiten, Ansprechpartner anlegen und bearbeiten.
- Gesprächsnotizen je Firma.
- Wiedervorlagen mit Fälligkeitsdatum. Die Startseite zeigt heute fällige und überfällige Wiedervorlagen, die ältesten zuerst, und lässt sie als erledigt markieren.
- Daten bleiben nach einem Neustart erhalten (H2-Datei unter `data/`).

## Starten

Voraussetzung: JDK 17. Die Gradle-Wrapper-Dateien liegen bei.

Beim ersten Start legt die Anwendung die Konten `anna`, `ben` und `clara` an. Dafür wird das Startpasswort aus der Umgebungsvariable `CRM_STARTPASSWORT` benutzt. Ohne sie gibt es keine Konten.

```bash
CRM_STARTPASSWORT='ein-langes-startpasswort' ./gradlew meakRun
```

Danach im Browser `http://localhost:8080/index.html` öffnen (Port mit `--port=9090` ändern). Beim ersten Start werden fiktive Beispieldaten angelegt, solange noch keine Firma existiert.

**Nur für lokale Demonstrationen mit fiktiven Daten.** Alle drei Konten teilen das Startpasswort. Es gibt keine Oberfläche zur Passwortänderung. Bei weiteren Starts bleiben vorhandene Passwörter erhalten.

## Tests

```bash
./gradlew meakValidate test
```

Eine neue Firma wird unter `/firma.html` angelegt. Eine vorhandene Firma wird über ihre ID geladen, etwa unter `/firma.html?id=7`. Auch `0` ist eine ID. Nur eine fehlende ID steht für eine Neuanlage.

## Aufbau

| Datei | Aufgabe |
| --- | --- |
| `CrmSchema.java` | Datenbankschema (Tabellen `companies`, `contacts`, `notes`, `reminders`) |
| `*Entity.java`, `*Repository.java` | SQL-Tabellen, Abfragen und Änderungen |
| `CrmService.java` | Fachlogik und Besitzprüfung |
| `HomePage.java` / `.html` | Startseite mit Wiedervorlagen |
| `FirmenPage.java` / `.html` | Firmenliste und Suche |
| `CompanyPage.java` / `.html` | Firmendetails, Ansprechpartner, Notizen, Wiedervorlagen |
| `Team.java` | Konten und Anmeldung |
| `Demodaten.java` | Fiktive Beispieldaten beim ersten Start |
| `src/main/resources/login.html` | Anmeldeseite |
| `src/main/resources/public/css/app.css` | Gestaltung |

## Hinweise

- Die Suche läuft in der Anwendung über die eigenen Datensätze. Für größere Datenmengen wäre eine SQL-Suche sinnvoll.
- Die Anwendung ist für ein kleines Team gedacht. Vor einem echten Einsatz sollten Konten, Passwörter und Sitzungen noch geprüft werden.

![Firmendetails mit Ansprechpartnern und Wiedervorlagen](docs/firma.png)
