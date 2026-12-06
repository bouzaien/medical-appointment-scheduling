Description du besoin

C'est une application persistante pour la gestion d’un cabinet médical. Le logiciel réalisé permet de :

    Gérer les patients d’un cabinet
    Gérer les médecins du cabinet
    Gérer les rendez-vous des médecins avec les patients
    Gérer les consultations (visites) réalisées
    Gérer les prescriptions de médicaments réalisées lors des consultations
    Gérer les actes médicaux effectués lors des consultations


## Lancer l'application

Prérequis : Java 21 et Maven. La base PostgreSQL se prépare comme indiqué dans `src/dao/DBUtil.java`
(base `soins`, utilisateur `user`, script `src/dao/install_database_soins.sql`).

```bash
mvn javafx:run
```

Les paramètres de connexion peuvent être changés sans toucher au code, par variables d'environnement
(`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) ou propriétés système (`-Ddb.host=...`).

## Tests de l'interface

Les tests pilotent la vraie interface JavaFX avec [TestFX](https://github.com/TestFX/TestFX), sans écran
(Monocle), contre un vrai PostgreSQL embarqué remis à zéro avant chaque test à partir du script
`install_database_soins.sql`. Aucune base ni Docker à installer.

```bash
mvn verify                                        # tous les tests (~2 min)
mvn test -Dtest=PatientsTabTest                   # un seul onglet
mvn test -Dscreenshots -Dtest=ScreenshotsTest     # captures dans target/screenshots/
```

| Fichier | Ce qui est vérifié |
|---|---|
| `test/ui/SmokeTest.java` | les quatre onglets et les données d'exemple |
| `test/ui/PatientsTabTest.java` | recherche, création, modification, annulation, suppression, rattachements |
| `test/ui/DoctorsTabTest.java` | recherche, création, modification, suppression, médecin référent |
| `test/ui/VisitsTabTest.java` | recherche, création, modification du prix, suppression |
| `test/ui/PrescriptionsTabTest.java` | création liée à une visite, saisie invalide, modification, suppression |

Les tests tournent aussi sur GitHub Actions (`.github/workflows/ui-tests.yml`) à chaque push.
