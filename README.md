# Section « Inscription » — Faculté des Sciences, Université d'Antananarivo

> **Architecture alignée sur le dépôt officiel** : package `mg.scolarite.inscription`,
> URLs `/inscription/...`, JSP dans `webapp/src/main/webapp/inscription/`, base unique
> `scolarite`. Pour établir l'architecture et pousser, suivre
> **[GUIDE-ARCHITECTURE-PUSH.md](GUIDE-ARCHITECTURE-PUSH.md)**.
>
> Les sections historiques de ce README qui parlent de deux bases
> (`inscriptions_temp` + `gestion_inscriptions`) et des chemins `mg.univ.inscription`
> sont conservées pour mémoire ; elles ne décrivent plus l'arborescence actuelle.

Application web de **suivi et de soumission des dossiers d'inscription administrative**
(Licence 1 et Master 1). Elle permet à un candidat préinscrit de choisir sa filière,
de vérifier ses informations, de déposer ses pièces justificatives et de soumettre
son dossier. Le dossier soumis est ensuite écrit dans la base officielle de la scolarité.

- **Packaging** : WAR Java EE / Jakarta EE
- **Stack** : Java 17+, Servlet 6, JSP + JSTL, JDBC, PostgreSQL
- **Serveur** : Tomcat 10.1+
- **Sans framework**, **sans JavaScript** (HTML/CSS/JSP uniquement)

> Répartition du travail dans l'équipe : voir **[Partage.md](Partage.md)**.

---

## Sommaire

1. [Fonctionnalités](#1-fonctionnalités)
2. [Règles métier](#2-règles-métier)
3. [Architecture](#3-architecture)
4. [Routes HTTP](#4-routes-http)
5. [Bases de données](#5-bases-de-données)
6. [Scripts SQL](#6-scripts-sql)
7. [Sécurité](#7-sécurité)
8. [Prérequis](#8-prérequis)
9. [Installation et déploiement](#9-installation-et-déploiement)
10. [Tests d'acceptation](#10-tests-dacceptation)
11. [Arborescence du dépôt](#11-arborescence-du-dépôt)
12. [Hypothèses et limites](#12-hypothèses-et-limites)

---

## 1. Fonctionnalités

### 1.1 Connexion

- Formulaire public accessible sur `/connexion`.
- Identification par **niveau** (`L1` ou `M1`) et **numéro de baccalauréat**.
- Les données de préinscription et la liste des filières admises sont lues en base.
- Messages d'erreur explicites : niveau invalide, numéro invalide, candidature introuvable.
- Session régénérée après connexion (protection contre la fixation de session).
- Jeton CSRF présent sur tous les formulaires.

### 1.2 Choix de la filière

- Un candidat peut être **admis dans plusieurs filières**.
- Une **barre latérale** liste les filières du candidat :
  - filières admises : cliquables, avec pourcentage d'avancement du dossier ;
  - filières non admises : visibles **uniquement à la première connexion**, puis masquées ;
  - filières déjà soumises : marquées « Soumise » avec le numéro d'inscription ;
  - autres filières après une soumission : marquées « Verrouillée ».
- S'il n'y a **qu'une seule filière admise**, elle est ouverte automatiquement.
- La filière sélectionnée est mémorisée **en session** : elle reste active lors des
  navigations et des retours, sans dépendre d'un paramètre d'URL.
- Un **dossier distinct** est créé par couple `(numéro de bac, mention, parcours)` au
  premier clic sur la filière.

### 1.3 Onglet « Suivi »

- État global du dossier : informations complètes, informations confirmées,
  pièces obligatoires déposées.
- Barre de progression et liste des éléments manquants.
- Boutons d'action contextuels (compléter, confirmer, déposer, soumettre).
- Bloc de soumission : possible uniquement quand le dossier est **complet**,
  avec case de certification obligatoire.

### 1.4 Onglet « Informations »

- Affichage des données de préinscription et des champs manquants/invalides.
- **Correction champ par champ** avec motif facultatif (journalisée).
- Validation côté serveur : date plausible, sexe, email, téléphone, année, longueurs.
- Normalisation du sexe (`F`, `féminin`, `femme` → `Feminin`).
- Les champs `mention` et `parcours` sont **non modifiables** (ils définissent la filière).
- Confirmation explicite des informations (obligatoire avant soumission).
- Champs M1 supplémentaires : **nom de la licence** et **année d'obtention**.

### 1.5 Onglet « Paiement »

- Page **informative** : elle ne réalise aucun paiement.
- Rappelle que la quittance est déposée dans l'onglet « Pièces » et vérifiée par la scolarité.

### 1.6 Onglet « Pièces justificatives »

- Dépôt de fichiers **PDF, JPG/JPEG ou PNG**, **5 Mo maximum**, par pièce.
- Contrôle du **type réel** par signature binaire (magic bytes), pas seulement l'extension.
- Case **« Je n'ai pas encore de CIN »** : adapte dynamiquement les pièces exigées.
- Une pièce déjà déposée peut être remplacée ; elle reste consultable/téléchargeable.
- Les pièces sont supprimées de la base de travail après soumission (copie officielle).

### 1.7 Soumission

- Contrôles serveur : informations complètes **et** confirmées **et** toutes les pièces
  obligatoires déposées, certification cochée.
- Écriture **transactionnelle** dans la base officielle :
  1. insertion de l'inscrit (numéro d'inscription généré par PostgreSQL) ;
  2. copie des seules pièces **requises** ;
  3. suppression des pièces temporaires ;
  4. marquage du dossier comme soumis.
- Le numéro d'inscription est affiché (`UAO0001-2027L1`, `UAO0001-2027M1`, ...).
- Un dossier déjà soumis n'est plus modifiable.

### 1.8 Reprise et déconnexion

- Tout est conservé : le candidat peut fermer l'onglet et reprendre plus tard.
- Déconnexion par `POST /deconnexion` (session invalidée).

---

## 2. Règles métier

### 2.1 Pièces obligatoires

| Code               | Libellé                                       | L1  | M1  | Condition |
|--------------------|-----------------------------------------------|-----|-----|-----------|
| `CIN`              | CIN                                           | oui | oui | sauf si « pas encore de CIN » |
| `ACTE_NAISSANCE`   | Acte de naissance                             | oui | oui | si pas de CIN **ou** âge < 18 ans |
| `BACCALAUREAT`     | Baccalauréat (original ou copie certifiée)    | oui | oui | toujours |
| `QUITTANCE`        | Quittance des droits d'inscription            | oui | oui | toujours |
| `PHOTOS`           | Photos d'identité                             | oui | oui | toujours |
| `DIPLOME_LICENCE`  | Diplôme ou attestation de licence             | —   | oui | M1 uniquement |

> Règle centralisée dans `PieceServiceImpl.piecesRequises(Dossier)`.

### 2.2 Complétude et progression

Un dossier est **complet** lorsque :

1. tous les champs obligatoires sont renseignés et valides ;
2. les informations sont **confirmées** par le candidat ;
3. toutes les pièces obligatoires sont déposées.

Le pourcentage affiché = moyenne de trois composantes :
`informations complètes`, `informations confirmées`, `pièces déposées / pièces requises`.

### 2.3 Validation des champs

| Champ              | Type   | Contrainte |
|--------------------|--------|------------|
| `nom`, `prenom`    | texte  | requis, longueur max |
| `date_naissance`   | date   | requise, non future, année ≥ 1900 |
| `sexe`             | liste  | `Masculin` / `Feminin` (normalisé) |
| `annee_univ`       | texte  | requis |
| `adresse`          | texte  | requis |
| `cin`              | texte  | facultatif |
| `email`            | email  | facultatif, format contrôlé |
| `telephone`        | texte  | requis, format contrôlé |
| `annee_bacc`       | entier | requis, entre 1950 et 2100 |
| `licence`          | texte  | requis en M1 |
| `annee_licence`    | entier | requis en M1, entre 1950 et 2100 |

---

## 3. Architecture

### 3.1 Vue en couches

```
Navigateur
   │  HTTP (HTML, formulaires, multipart)
   ▼
Filtres (web.xml : encodage → auth → CSRF → en-têtes)
   ▼
Servlets (web.servlet)         ← contrôleurs : lecture requête, redirections PRG
   ▼
Services (service)             ← règles métier, orchestration
   ▼
DAO (dao + dao.jdbc)           ← JDBC / SQL préparé
   ▼
PostgreSQL : inscriptions_temp  +  gestion_inscriptions
```

Principes :

- **Interfaces** pour tous les DAO et services (injection manuelle au démarrage).
- **Une responsabilité par servlet** (connexion, espace, informations, pièces, fichier,
  soumission, déconnexion).
- **Post/Redirect/Get** systématique après toute action.
- Aucune logique métier dans les JSP ni dans les servlets.
- Fichiers courts : servlets, DAO et services ≤ ~150 lignes.

### 3.2 Rôle des packages

| Package | Contenu | Rôle |
|---------|---------|------|
| `config` | `Constantes`, `ConfigBd`, `ReglesMetier`, `Messages`, `Sql`, `Schema` | Constantes, règles, messages, DDL, SQL |
| `modele` | `Candidature`, `Dossier`, `Champ`, `ChampVue`, `PieceDef`, `PieceVue`, `PieceContenu`, `Etat`, `EntreeFiliere` | Objets métier immuables ou transport |
| `dao` | interfaces `AdmisDao`, `EspaceDao`, `DossierDao`, `PieceDao`, `CorrectionDao`, `InscritDao` | Contrats d'accès aux données |
| `dao.jdbc` | implémentations + `Connexions` | Requêtes JDBC et connexions PostgreSQL |
| `service` | `FiliereService`, `DossierService`, `PieceService`, `CompletudeService`, `SoumissionService` (+ impl) | Règles métier |
| `util` | `Validateurs`, `Jetons` | Validation/normalisation, CSRF |
| `web` | `Services`, `Flash` | Localisateur de services, messages flash |
| `web.listener` | `InitialisationListener` | Création des tables + câblage des services |
| `web.filtre` | `EncodageFiltre`, `AuthFiltre`, `CsrfFiltre`, `EnTetesSecuriteFiltre` | Encodage, authentification, CSRF, en-têtes |
| `web.servlet` | 7 servlets + `Contexte` | Contrôleurs HTTP |

### 3.3 Démarrage de l'application

1. Tomcat charge le WAR.
2. `InitialisationListener` exécute le DDL idempotent (`Schema.ddlTemp()` et
   `Schema.ddlOfficiel()`) puis construit les DAO/services et les publie via `Services`.
3. La base officielle (`gestion_inscriptions`) doit déjà contenir `inscrits_l1`,
   `inscrits_m1` et `pieces_inscrits` (voir `02_base_officielle.sql`).

### 3.4 Flux d'une requête type

```
GET /espace?section=pieces
  → EspaceServlet : résout la filière (session), ouvre/charge le dossier
  → FiliereService, DossierService, PieceService, CompletudeService
  → forwards vers /WEB-INF/jsp/espace.jsp + fragments
```

```
POST /espace/pieces (multipart)
  → CsrfFiltre (jeton)
  → PiecesServlet : Contexte.dossier() → PieceService.deposer()
  → Flash + redirection GET /espace?section=pieces&filiere=...
```

---

## 4. Routes HTTP

| Méthode | Chemin | Rôle |
|---------|--------|------|
| GET  | `/connexion` | Formulaire de connexion |
| POST | `/connexion` | Authentifie le candidat |
| POST | `/deconnexion` | Ferme la session |
| GET  | `/espace` | Espace candidat (`?filiere=`, `?section=`) |
| POST | `/espace/informations` | Correction d'un champ ou confirmation |
| POST | `/espace/pieces` | Enregistrement « pas de CIN » ou dépôt d'un fichier (multipart) |
| GET  | `/espace/piece` | Téléchargement/consultation d'une pièce (`?code=`) |
| POST | `/espace/soumission` | Soumission du dossier complet |
| GET  | `/assets/inscription.css` | Feuille de styles |

Sections : `suivi`, `informations`, `paiement`, `pieces`.

---

## 5. Bases de données

L'application utilise **deux bases PostgreSQL distinctes**.

### 5.1 `inscriptions_temp` — base de travail

Contient les données source et les dossiers en cours.

| Table | Rôle | Créée par |
|-------|------|-----------|
| `liste_admis` | Candidats admis par filière (plusieurs lignes possibles par bac) | Faculté / script 01 |
| `preinscrits_l1` | Données de préinscription L1 (1 ligne par bac) | Faculté / script 01 |
| `preinscrits_m1` | Données de préinscription M1 (+ licence) | Faculté / script 01 |
| `espace_etudiant` | État de connexion : `liste_vue` (non-admis déjà affichés) | App + script 01 |
| `temp_l1` | Dossiers L1 en cours | App + script 01 |
| `temp_m1` | Dossiers M1 en cours | App + script 01 |
| `temp_pieces` | Pièces justificatives (contenu `BYTEA`) | App + script 01 |
| `temp_corrections` | Journal des corrections demandées | App + script 01 |

Clés et contraintes principales :

- `liste_admis` : PK `(numero_bacc, niveau, mention, parcours)`.
- `preinscrits_l1/m1` : PK `numero_bacc`.
- `temp_l1/m1` : PK `id` (SERIAL), UNIQUE `(numero_bacc, mention, parcours)`.
- `temp_pieces` : PK `(niveau, dossier_id, code_piece)`.
- `espace_etudiant` : PK `(numero_bacc, niveau)`.

### 5.2 `gestion_inscriptions` — base officielle

Contient les inscrits définitifs et les pièces transmises.

| Table | Rôle |
|-------|------|
| `inscrits_l1` | Inscrits L1 définitifs ; `numero_inscription` **généré** |
| `inscrits_m1` | Inscrits M1 définitifs (+ `licence`, `annee_licence`) |
| `pieces_inscrits` | Copie des pièces requises d'un dossier soumis |

Génération du numéro d'inscription :

```sql
'UAO' || LPAD(id::TEXT, 4, '0') || '-2027L1'   -- L1
'UAO' || LPAD(id::TEXT, 4, '0') || '-2027M1'   -- M1
```

### 5.3 Cycle de vie des données

```
liste_admis / preinscrits_*
        │  (à la première ouverture d'une filière)
        ▼
temp_l1 / temp_m1  ◄── corrections ──  temp_corrections
        │  │
        │  └── temp_pieces (uploads)
        │
        ▼  (soumission transactionnelle)
inscrits_l1 / inscrits_m1  +  pieces_inscrits
        │
        └── suppression des pièces temporaires, dossier marqué « soumis »
```

---

## 6. Scripts SQL

Les scripts sont dans `sql/` et s'exécutent avec **psql** (ils utilisent `\gexec` et
`\connect`).

| Fichier | Base | Contenu |
|---------|------|---------|
| `sql/01_base_temporaire.sql` | `inscriptions_temp` | Création de la base, tables source et tables de travail |
| `sql/02_base_officielle.sql` | `gestion_inscriptions` | Création de la base, tables `inscrits_*` et `pieces_inscrits` |
| `sql/03_donnees_test.sql` | `inscriptions_temp` | Jeu de données de démonstration/recette |

```bash
psql -U postgres -h 127.0.0.1 -f sql/01_base_temporaire.sql
psql -U postgres -h 127.0.0.1 -f sql/02_base_officielle.sql
psql -U postgres -h 127.0.0.1 -f sql/03_donnees_test.sql   # optionnel (démo)
```

> `03_donnees_test.sql` **vide** les tables de travail : ne pas l'exécuter en production.

---

## 7. Sécurité

- **CSRF** : jeton aléatoire en session (`Jetons`), vérifié par `CsrfFiltre` sur tous
  les `POST`, comparaison à temps constant (`MessageDigest.isEqual`).
- **Authentification** : `AuthFiltre` protège `/espace/*` ; session `30 min`.
- **Encodage** : `web.xml` force `UTF-8` en requête et en réponse ; ordre des filtres
  explicite (`encodage → auth → CSRF → en-têtes`) pour éviter tout décodage incorrect
  des formulaires multipart.
- **En-têtes** : `Cache-Control: no-store`, `X-Content-Type-Options: nosniff`.
- **SQL** : uniquement des `PreparedStatement` (pas de concaténation de valeurs).
- **Uploads** : taille max 5 Mo, type MIME détecté par signature binaire,
  nom de fichier assaini.
- **XSS** : toutes les sorties JSP passent par `<c:out>` / échappement EL.
- **PRG** : redirections après POST pour éviter les doubles soumissions.

---

## 8. Prérequis

| Composant | Version minimale |
|-----------|------------------|
| JDK | 17 (testé sur 21) |
| Maven | 3.8+ |
| Tomcat | 10.1 (Jakarta EE 9+, Servlet 6) |
| PostgreSQL | 14+ (`ON CONFLICT`, colonnes générées, `BYTEA`) |

---

## 9. Installation et déploiement

### 9.1 Base de données

```bash
psql -U postgres -h 127.0.0.1 -f sql/01_base_temporaire.sql
psql -U postgres -h 127.0.0.1 -f sql/02_base_officielle.sql
# données de démonstration uniquement :
psql -U postgres -h 127.0.0.1 -f sql/03_donnees_test.sql
```

### 9.2 Variables d'environnement

À définir dans l'environnement de Tomcat **avant** le démarrage
(voir `tomcat-setenv.sh.example`) :

| Variable | Valeur par défaut | Description |
|----------|-------------------|-------------|
| `INSC_TEMP_URL` | `jdbc:postgresql://localhost:5432/inscriptions_temp` | URL base de travail |
| `INSC_OFF_URL` | `jdbc:postgresql://localhost:5432/gestion_inscriptions` | URL base officielle |
| `INSC_DB_USER` | `postgres` | Utilisateur PostgreSQL |
| `INSC_DB_PASS` | `postgres` | Mot de passe PostgreSQL |

Exemple `setenv.sh` pour Tomcat :

```bash
export INSC_TEMP_URL="jdbc:postgresql://127.0.0.1:5432/inscriptions_temp"
export INSC_OFF_URL="jdbc:postgresql://127.0.0.1:5432/gestion_inscriptions"
export INSC_DB_USER="inscription"
export INSC_DB_PASS="mot-de-passe-solide"
```

### 9.3 Compilation

```bash
mvn clean package
# produit target/inscription.war
```

### 9.4 Déploiement

```bash
cp target/inscription.war "$CATALINA_HOME/webapps/inscription.war"
"$CATALINA_HOME/bin/shutdown.sh"
"$CATALINA_HOME/bin/startup.sh"
```

Accès : `http://localhost:8080/inscription/connexion`

---

## 10. Tests d'acceptation

Le script `tests/test_scenarios.py` couvre 38 scénarios (connexion, filières,
règles de pièces, uploads, corrections, soumission, verrouillage, sécurité CSRF).

Prérequis : application déployée, base `inscriptions_temp` accessible, client `psql`.

```bash
python3 tests/test_scenarios.py
```

Variables optionnelles : `INSC_TEST_URL`, `PGHOST`, `PGPORT`, `PGUSER`, `PGPASSWORD`
(par défaut : `127.0.0.1:55432`, utilisateur/mot de passe `postgres`).

> Le script **vide les tables de travail** au démarrage : à réserver à un environnement de test.

---

## 11. Arborescence du dépôt

```
inscription/
├── pom.xml
├── README.md
├── .gitignore
├── tomcat-setenv.sh.example
├── sql/
│   ├── 01_base_temporaire.sql
│   ├── 02_base_officielle.sql
│   └── 03_donnees_test.sql
├── tests/
│   └── test_scenarios.py
└── src/main/
    ├── java/mg/univ/inscription/
    │   ├── config/      (6 classes)
    │   ├── modele/      (9 classes)
    │   ├── dao/         (6 interfaces)
    │   ├── dao/jdbc/    (6 implémentations + Connexions)
    │   ├── service/     (5 interfaces + 5 implémentations)
    │   ├── util/        (Validateurs, Jetons)
    │   └── web/
    │       ├── Services.java, Flash.java
    │       ├── listener/InitialisationListener.java
    │       ├── filtre/ (4 filtres)
    │       └── servlet/ (7 servlets + Contexte)
    └── webapp/
        ├── assets/inscription.css
        └── WEB-INF/
            ├── web.xml
            └── jsp/
                ├── connexion.jsp
                ├── espace.jsp
                └── fragments/
                    ├── entete.jsp, bandeau.jsp, messages.jsp, barre-filieres.jsp
                    └── onglets/ (suivi, informations, paiement, pieces)
```

---

## 12. Hypothèses et limites

- **Contrat des tables source** : `liste_admis`, `preinscrits_l1`, `preinscrits_m1`
  sont une hypothèse. Si le schéma réel diffère, seuls `sql/01_base_temporaire.sql` et
  `AdmisDaoJdbc` / `DossierDaoJdbc` sont à adapter.
- **Un seul préinscrit par bac** : `preinscrits_*` a une PK sur `numero_bacc` ; un bac
  ne peut donc avoir qu'une ligne de préinscription (les filières sont dans `liste_admis`).
- **Pool de connexions** : `Connexions` ouvre une connexion JDBC par appel. Pour une
  charge importante, ajouter un pool (HikariCP / DataSource JNDI).
- **Verrouillage inter-filières** : la barre latérale marque les autres filières comme
  « Verrouillée » après une soumission ; l'accès direct par URL à une autre filière
  admise n'est pas bloqué côté serveur.
- **Paiement** : non intégré (page informative uniquement).
- **Année universitaire / numéro d'inscription** : le millésime `2027` est codé dans
  la colonne générée des tables officielles ; à ajuster chaque année.
- **Suppression des pièces temporaires** après soumission : les pièces restent
  disponibles dans `pieces_inscrits`.
