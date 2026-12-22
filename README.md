# Sales CRM with MEAK

Track companies, contacts, conversation notes and follow-ups for a small sales team. Each salesperson sees only their own records. The example uses [MEAK Boot 0.5.0](https://meak.dev/), Java 17 and H2. The interface is in German and all sample data is fictional.

![Anna’s dashboard showing follow-ups due today and overdue](docs/uebersicht.png)

## Run locally

Install JDK 17. The repository includes the Gradle wrapper. On first start, supply a demo password through `CRM_STARTPASSWORT`. Without it, the application skips account creation.

```bash
read -rs -p "Demo password: " CRM_STARTPASSWORT
echo
CRM_STARTPASSWORT="$CRM_STARTPASSWORT" ./gradlew meakRun
unset CRM_STARTPASSWORT
```

Open [localhost:8080/index.html](http://localhost:8080/index.html) and sign in as **anna**, **ben** or **clara**. To use a different port, append `--port=9090` to the Gradle command. The application adds sample data when there are no companies.

## Try the workflow

1. Sign in as **anna**. The **Wiedervorlagen** dashboard lists overdue follow-ups and those due today, oldest first. Choose **Als erledigt markieren** to mark one as complete.
2. Open **Firmen** to search by company or contact name. Choose **Neue Firma** to add a company.
3. Open a company to edit its details, add or update contacts, record a conversation and schedule a follow-up.
4. Sign in as **ben** in another browser profile to check that Anna’s records stay private.

![Company details with contacts and follow-ups](docs/firma.png)

## Code guide

| File | Responsibility |
| --- | --- |
| [CrmSchema.java](src/main/java/de/example/crm/CrmSchema.java) | Creates the `companies`, `contacts`, `notes` and `reminders` tables. |
| [CompanyEntity.java](src/main/java/de/example/crm/CompanyEntity.java) and [CompanyRepository.java](src/main/java/de/example/crm/CompanyRepository.java) | Show how entities map to tables and repositories query and update data. |
| [CrmService.java](src/main/java/de/example/crm/CrmService.java) | Applies business rules and checks record ownership. |
| [HomePage](src/main/java/de/example/crm/HomePage.java) and [template](src/main/java/de/example/crm/HomePage.html) | Display follow-ups and handle completion. |
| [FirmenPage](src/main/java/de/example/crm/FirmenPage.java) and [template](src/main/java/de/example/crm/FirmenPage.html) | List and search companies. |
| [CompanyPage](src/main/java/de/example/crm/CompanyPage.java) and [template](src/main/java/de/example/crm/CompanyPage.html) | Manage company details, contacts, notes and follow-ups. |
| [Team.java](src/main/java/de/example/crm/Team.java) and [login.html](src/main/resources/login.html) | Define demo accounts and handle sign-in. |
| [Demodaten.java](src/main/java/de/example/crm/Demodaten.java) | Adds the sample records. |
| [app.css](src/main/resources/public/css/app.css) | Styles the application. |

The company page illustrates an optional query parameter. Opening `/firma.html` starts a new record. Opening `/firma.html?id=7` loads an existing company. Zero is a valid ID. Only an absent ID means “new company.”

## Validate and test

```bash
./gradlew meakValidate test
```

## Scope and local data

Use fictional data only. The three demo accounts share the initial password. Existing passwords survive restarts, and the demo has no password change screen. Keep the H2 files under `data/` private.

The application searches the signed-in user’s records in memory. For larger datasets, move the search into SQL. Review account, password and session management before deploying beyond a local demo.
