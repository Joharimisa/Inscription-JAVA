# Répartition du travail — Section « Inscription » (3 personnes)

> **Mise à jour architecture.** Base unique `scolarite`. Packages directs :
> `config/`, `util/`, `filtre/`, `listener/`, `servlet/`, `service/`,
> `dao/`, `dao/jdbc/`, `modele/`. `Flash` est dans `util/`, `Services` dans
> `service/`. SQL découpé en `inscription_source.sql` (P1),
> `inscription_temp.sql` (P2), `inscription_officiel.sql` (P3) et
> `inscription_donnees_test.sql` (P1). Guides détaillés :
> **`GUIDE-PUSH-P1.md`**, **`GUIDE-PUSH-P2.md`**, **`GUIDE-PUSH-P3.md`**.
> En cas de doute, les guides font foi.

Ce document décrit le partage **équitable par fonctionnalité** du projet, mis à jour
selon la répartition décidée par l'équipe :

| Personne | Fonctionnalité principale | Base de données |
|----------|---------------------------|-----------------|
| **P1** | **Connexion** + **affichage des résultats de préinscription** | **BDD préinscrits / source** (`inscriptions_temp`) |
| **P2** | **Formulaires Informations personnelles** + **section banque** (paiement / référence bancaire) | **BDD de travail / temp** (`inscriptions_temp`) |
| **P3** | **Système de suivi d'état de l'inscription** + **formulaire pièces justificatives** | **BDD officielle / inscrits** (`gestion_inscriptions`) |

> Remarque : l'application ne possède que **deux bases physiques**
> (`inscriptions_temp` et `gestion_inscriptions`), mais on distingue **trois périmètres
> logiques** de données (source, temp, officiel) pour attribuer clairement chaque table
> et chaque DAO à une personne. Voir §2.

---

## 1. Répartition en un coup d'œil

| | **P1** | **P2** | **P3** |
|---|---|---|---|
| **Domaine** | Connexion, filtres, session, affichage préinscription et filières | Informations personnelles, corrections, confirmation, banque | Suivi d'état, complétude, pièces justificatives, soumission |
| **BDD** | Source/préinscrits + état de connexion | Tables de travail (temp) | Tables officielles (inscrits) |
| **Fichiers Java** | config/socle, filtres, connexion, filières, AdmisDao | dossier, corrections, informations, Schema/Sql, banque | pièces, complétude, suivi, soumission, InscritDao |
| **JSP** | connexion, espace, layout, barre des filières | onglets informations + paiement | onglets suivi + pièces |
| **SQL / infra** | `sql/01` (source), `sql/03`, `web.xml`, `webapp/pom.xml`, `run.sh` | `sql/01` (partie temp, contribution), `Schema`, `Sql` | `sql/02` (officiel), déploiement |
| **Charge indicative*** | ~1 260 lignes (36 %) | ~1 125 lignes (32 %) | ~1 130 lignes (32 %) |

\* Voir le détail et le calcul au §7. La marge entre les trois colonnes reste faible
(< 12 %). La **section banque** de P2 est le principal poste encore à étoffer : elle
constitue la variable d'ajustement si l'écart doit être réduit.

---

## 2. Les trois périmètres de données

| Périmètre | Base | Tables | Propriétaire |
|-----------|------|--------|--------------|
| **Source / préinscription** | `inscriptions_temp` | `liste_admis`, `preinscrits_l1`, `preinscrits_m1`, `espace_etudiant` | **P1** |
| **Travail / temp** | `inscriptions_temp` | `temp_l1`, `temp_m1`, `temp_corrections`, `temp_pieces`* | **P2** |
| **Officiel / inscrits** | `gestion_inscriptions` | `inscrits_l1`, `inscrits_m1`, `pieces_inscrits` | **P3** |

\* `temp_pieces` est **créée** par le schéma temp de P2 (`Schema.ddlTemp()`), mais sa
**fonctionnalité** (dépôt/lecture des pièces) est portée par **P3** via `PieceDao`.
Il s'agit d'un point de recouvrement volontaire : P2 reste propriétaire du DDL, P3 du
comportement et de l'IHM.

**Règles de lecture/écriture**

- P1 lit la base source ; il n'écrit que dans `espace_etudiant` (état de connexion).
- P2 possède toute la base de travail (dossiers + corrections) ; P3 y écrit les pièces
  (`temp_pieces`) et les supprime après soumission.
- P3 est le seul à écrire dans la base officielle (soumission transactionnelle).
- Personne ne modifie le DDL d'une table appartenant à un autre sans PR validée par le
  propriétaire.

---

## 3. P1 — Connexion + Affichage des résultats de préinscription

**Objectif** : faire entrer l'étudiant (niveau + numéro de bac), sécuriser la session,
puis afficher les données de préinscription et les filières auxquelles il est admis.

**Fonctionnalités**

- Formulaire de connexion, validation du niveau et du numéro de bac, messages d'erreur.
- Session, régénération après connexion, déconnexion, protection **CSRF**.
- Filtres d'encodage, d'authentification et d'en-têtes de sécurité.
- Lecture de `liste_admis` et `preinscrits_l1/m1` : plusieurs filières admises ou non,
  indicateur `liste_vue` (filières non admises visibles à la première connexion).
- Barre latérale des filières, ouverture automatique de la filière unique.
- Affichage du dossier de préinscription (données lues) et de l'avancement global.
- Socle technique : câblage des services, layout, CSS, `web.xml`, build et déploiement.

**Fichiers (propriétaire)**

```
config/ConfigBd.java, config/Constantes.java, config/Messages.java
util/Jetons.java
util/Flash.java, service/Services.java
listener/InitialisationListener.java
filtre/EncodageFiltre.java, AuthFiltre.java, CsrfFiltre.java, EnTetesSecuriteFiltre.java
servlet/ConnexionServlet.java, DeconnexionServlet.java, EspaceServlet.java, Contexte.java
service/FiliereService.java, FiliereServiceImpl.java
dao/AdmisDao.java, dao/jdbc/AdmisDaoJdbc.java
modele/Candidature.java, EntreeFiliere.java
webapp/src/main/webapp/inscription/connexion.jsp
webapp/src/main/webapp/inscription/espace.jsp
webapp/src/main/webapp/inscription/fragments/entete.jsp
webapp/src/main/webapp/inscription/fragments/bandeau.jsp
webapp/src/main/webapp/inscription/fragments/messages.jsp
webapp/src/main/webapp/inscription/fragments/barre-filieres.jsp
webapp/src/main/webapp/css/inscription.css
webapp/src/main/webapp/WEB-INF/web.xml
pom.xml, .gitignore, tomcat-setenv.sh.example, run.sh
sql/inscription_source.sql
sql/inscription_donnees_test.sql
README.md                    (propriétaire ; tous contribuent par PR)
Partage.md                   (mis à jour à chaque réunion)
```

**Dépendances** : `EspaceServlet` **intègre** les trois périmètres (il lit les filières,
ouvre le dossier via P2 et charge pièces/état via P3). P1 en est le propriétaire mais
doit merger les évolutions de P2/P3 par PR.

---

## 4. P2 — Formulaires Informations personnelles + Banque

**Objectif** : permettre à l'étudiant de vérifier/corriger ses informations de
préinscription, de les confirmer, puis de renseigner la section **banque / paiement**.

**Fonctionnalités**

- Onglet **Informations** : affichage des champs, détection des valeurs
  manquantes/invalides.
- Correction **champ par champ** avec motif et **journalisation** (`temp_corrections`).
- Confirmation explicite des informations (prérequis de la soumission).
- Gestion M1 : licence et année de licence.
- **Section banque (à finaliser)** : aujourd'hui simple onglet informatif `paiement.jsp`.
  Objectif : coordonnées bancaires, montant, référence de virement/transaction, preuve
  éventuelle, statut « en attente de vérification ».
- **Base de travail** : schéma temp, DAO dossiers/corrections, connexions JDBC.

**Fichiers (propriétaire)**

```
config/ReglesMetier.java, config/Sql.java, config/Schema.java
util/Validateurs.java                     (champs ; voir §8 pour extraire Fichiers.java)
modele/Dossier.java, Champ.java, ChampVue.java
dao/DossierDao.java,   dao/jdbc/DossierDaoJdbc.java
dao/CorrectionDao.java, dao/jdbc/CorrectionDaoJdbc.java
dao/EspaceDao.java,    dao/jdbc/EspaceDaoJdbc.java
dao/jdbc/Connexions.java
service/DossierService.java, DossierServiceImpl.java
servlet/InformationsServlet.java
webapp/src/main/webapp/inscription/fragments/onglets/informations.jsp
webapp/src/main/webapp/inscription/fragments/onglets/paiement.jsp
sql/inscription_temp.sql
tests/test_scenarios.py                   (propriétaire ; chacun ajoute ses scénarios)
```

> ⚠️ `modele/Dossier.java` existe déjà sur `feature/inscription` mais ne compile
> pas (`final` sur des champs modifiés par les setters). P2 doit le corriger
> (retirer `final` sur `infosConfirmees`, `sansCin`, `soumis`).

**À créer (section banque)** — proposition minimale :

```
modele/ReferenceBancaire.java
dao/ReferenceBancaireDao.java, dao/jdbc/ReferenceBancaireDaoJdbc.java
service/ReferenceBancaireService.java, ReferenceBancaireServiceImpl.java
servlet/ReferenceBancaireServlet.java
webapp/src/main/webapp/inscription/fragments/onglets/reference-bancaire.jsp   (remplace paiement.jsp)
sql/04_reference_bancaire.sql   (table temp_references_bancaires)
```

**Décisions à prendre ensemble (P2 pilote)** : la référence bancaire est-elle
obligatoire pour soumettre ? simple référence saisie ou justificatif uploadé ? table
dédiée ou réutilisation de `pieces_inscrits` ?

---

## 5. P3 — Suivi d'état + Formulaire pièces justificatives

**Objectif** : calculer et afficher l'état d'avancement du dossier, gérer le dépôt des
pièces, puis écrire le dossier complet dans la base officielle.

**Fonctionnalités**

- Onglet **Suivi** : complétude (informations, confirmation, pièces), pourcentage,
  éléments manquants, boutons d'action contextuels.
- Onglet **Pièces** : dépôt PDF/JPG/PNG (5 Mo max), contrôle du type réel (magic bytes),
  remplacement, consultation, case « pas encore de CIN ».
- Règle des pièces obligatoires (CIN, acte de naissance, bac, quittance, photos, diplôme M1).
- **Soumission** : contrôles serveur, écriture transactionnelle dans
  `gestion_inscriptions`, copie des pièces requises, numéro d'inscription, verrouillage.
- **Base officielle** : `inscrits_l1`, `inscrits_m1`, `pieces_inscrits`.

**Fichiers (propriétaire)**

```
modele/Etat.java, PieceDef.java, PieceVue.java, PieceContenu.java
dao/PieceDao.java,    dao/jdbc/PieceDaoJdbc.java
dao/InscritDao.java,  dao/jdbc/InscritDaoJdbc.java
service/CompletudeService.java, CompletudeServiceImpl.java
service/PieceService.java,      PieceServiceImpl.java
service/SoumissionService.java, SoumissionServiceImpl.java
servlet/PiecesServlet.java, PieceFichierServlet.java, SoumissionServlet.java
webapp/src/main/webapp/inscription/fragments/onglets/suivi.jsp
webapp/src/main/webapp/inscription/fragments/onglets/pieces.jsp
sql/inscription_officiel.sql
```

**Notes**

- P3 écrit dans `temp_pieces` (DDL appartient à P2) et copie vers `pieces_inscrits`.
- Le DDL officiel (`Schema.ddlOfficiel()` et `sql/02`) relève de P3 ; P2 reste
  propriétaire du fichier `Schema.java`, P3 y ajoute ses instructions par PR (voir §8).
- La partie « déploiement / finition » (`run.sh`, `webapp/pom.xml`) est rattachée à P3 pour
  équilibrer la charge, même si elle concerne tout le monde.

---

## 6. Matrice de propriété des fichiers transverses

| Fichier | Propriétaire | Règle |
|---------|--------------|-------|
| `config/Constantes.java` | **P1** | ajouts en fin de bloc, PR |
| `config/Messages.java` | **P1** | un bloc par module, PR |
| `config/ConfigBd.java` | **P1** | URLs et identifiants des bases |
| `config/ReglesMetier.java` | **P2** | P3 demande les ajouts de champs via PR |
| `config/Sql.java` | **P2** | requêtes par module ; à découper (voir §8) |
| `config/Schema.java` | **P2** | `ddlTemp()` ; `ddlOfficiel()` co-signé par P3 |
| `dao/jdbc/Connexions.java` | **P2** | connexions temp + officiel, lecture seule pour P3 |
| `service/Services.java` | **P1** | câblage ; P2/P3 fournissent leurs services |
| `listener/InitialisationListener.java` | **P1** | câblage ; PR pour nouveaux services |
| `servlet/EspaceServlet.java` | **P1** | intégration des 3 périmètres, PR obligatoires |
| `servlet/Contexte.java` | **P1** | helper partagé, lecture seule pour P2/P3 |
| `webapp/src/main/webapp/WEB-INF/web.xml` | **P1** | ordre des filtres, encodage |
| `webapp/pom.xml` | **P3** | dépendances et build |
| `run.sh` | **P3** | compilation, initialisation BDD, déploiement Tomcat |
| `README.md` | **P1** | tous contribuent par PR |
| `Partage.md` | **P1** | mis à jour à chaque réunion |
| `tests/test_scenarios.py` | **P2** | chacun ajoute ses scénarios par PR |

---

## 7. Équilibrage de la charge

Estimation à partir du code actuel (les lignes sont un indicateur, pas une finalité).
Les documents (`README.md`, `Partage.md`) ne sont pas comptés.

| Bloc | Détail | P1 | P2 | P3 |
|------|--------|----|----|----|
| Java | config, dao, service, servlet, filtres | 797 | 813 | 646 |
| JSP / CSS / web.xml | pages et fragments | 259 | 75 | 95 |
| SQL | scripts d'initialisation | 207 | — | 97 |
| Tests | `tests/test_scenarios.py` | — | 237 | — |
| Build / déploiement | `webapp/pom.xml`, `run.sh`, exemples | — | — | 291 |
| **Total** | | **1 263** | **1 125** | **1 129** |
| **Part** | | **≈ 36 %** | **≈ 32 %** | **≈ 32 %** |

**Lecture** : l'écart maximal est d'environ **12 %**, ce qui reste raisonnable. Si le
groupe souhaite resserrer davantage, on peut :

1. répartir `sql/inscription_source.sql` (P1) et `sql/inscription_temp.sql` (P2) dans le décompte
   vers P2 ;
2. répartir `tests/test_scenarios.py` en trois fichiers (`test_p1…`, `test_p2…`,
   `test_p3…`) ;
3. laisser P2 réduire ou étendre la section banque selon l'avancement.

---

## 8. Recommandations pour réduire les conflits

Trois fichiers mélangent aujourd'hui plusieurs périmètres. Un découpage simple les rend
indépendants :

| Fichier actuel | Découpage conseillé | Bénéfice |
|----------------|---------------------|----------|
| `config/Sql.java` | `SqlSource` (P1), `SqlTemp` (P2), `SqlOfficiel` (P3) | une personne par requête/bases |
| `config/Schema.java` | `SchemaTemp` (P2), `SchemaOfficiel` (P3) | DDL temp ≠ DDL officiel |
| `util/Validateurs.java` | `Validateurs` (P2, champs) + `Fichiers` (P3, MIME/noms) | validation ≠ upload |

En attendant ce découpage :

- garder dans `Messages`, `Sql`, `Schema`, `Constantes` des **blocs séparés par module** ;
- n'accepter que des **ajouts** (pas de réécriture) sur un fichier transverse ;
- un seul propriétaire fusionne les PR d'un fichier transverse.

---

## 9. Contrats d'interface (à figer au démarrage)

Pour travailler en parallèle, ces signatures sont stables (elles existent déjà) :

```java
// P1 — filières et préinscription
List<Candidature> candidatures(String niveau, String numeroBacc)
List<EntreeFiliere> entrees(String niveau, String numeroBacc, boolean listeVue, String cle)
Candidature autorisee(String niveau, String numeroBacc, String cle)
Dossier ouvrir(String niveau, String numeroBacc, Candidature candidature)
String cleUniqueAdmise(String niveau, String numeroBacc)

// P2 — informations personnelles et dossier temp
List<ChampVue> vues(Dossier dossier)
void corriger(Dossier dossier, String champ, String valeur, String motif)
void confirmer(Dossier dossier)
void sansCin(Dossier dossier, boolean valeur)

// P3 — pièces, suivi, soumission officielle
Set<String> piecesRequises(Dossier dossier)
List<PieceVue> pieces(Dossier dossier)
Etat etat(Dossier dossier, List<PieceVue> pieces)
String soumettre(Dossier dossier)
```

Chaque personne écrit d'abord **l'interface** de son service puis l'implémentation ; les
autres codent contre l'interface avec des données de test.

---

## 10. Tests — répartition

Un seul fichier existe aujourd'hui (`tests/test_scenarios.py`, 38 scénarios). Il est
confié à **P2** (propriétaire), mais **chaque personne ajoute ses scénarios par PR** :

| Scénarios | Responsable |
|-----------|-------------|
| Connexion, session, CSRF, filières, affichage préinscription | **P1** |
| Corrections, confirmation, informations, banque | **P2** |
| Pièces, upload, complétude, suivi, soumission, verrouillage | **P3** |

Évolution conseillée : découper en `test_p1.py`, `test_p2.py`, `test_p3.py` + un
`client.py` commun (harnais HTTP).

---

## 11. Workflow Git, définition de « terminé » et risques

**Git**

- Branches : `main` (protégée), `feat/p1-…`, `feat/p2-…`, `feat/p3-…`.
- Une **pull request par fonctionnalité**, relue à tour de rôle (P1 → P2 → P3 → P1).
- Commits explicites (`feat(pieces): …`, `fix(csrf): …`) ; rebase avant PR.
- Le propriétaire d'un fichier résout les conflits ; aucun push direct sur `main`.

**Terminé lorsque**

1. `mvn clean package` passe ;
2. les tests concernés passent ;
3. la fonctionnalité est vérifiée dans le navigateur (desktop + mobile) ;
4. les sorties JSP sont échappées (`<c:out>`) et les requêtes sont préparées ;
5. la PR est relue et fusionnée ; `README.md` / ce fichier mis à jour si nécessaire.

**Risques**

| Risque | Impact | Mitigation |
|--------|--------|------------|
| Section banque mal définie | Retard P2 | Trancher les 3 décisions du §4 dès le départ |
| Modifications simultanées de `Sql`/`Schema`/`Messages` | Conflits Git | Propriétaire unique + blocs séparés + PR |
| Recouvrement `temp_pieces` (P2 DDL / P3 fonctionnel) | Incohérence | DDL figé par P2, comportement P3, revue croisée |
| `EspaceServlet` modifié par tous | Conflits | P1 propriétaire, PR obligatoires |
| Pas de pool de connexions | Charge | Hors périmètre pédagogique, à noter dans le README |

---

## 12. Résumé en une phrase par personne

- **P1** : « Je connecte l'étudiant et je lui affiche ses résultats de préinscription et ses filières. »
- **P2** : « Je lui fais vérifier et corriger ses informations personnelles et je gère la partie banque. »
- **P3** : « Je lui montre l'état de son dossier, je reçois ses pièces et je l'inscris officiellement. »

> Cette répartition couvre l'ensemble du dépôt (Java, JSP, SQL, tests, build,
> déploiement, documentation) et peut être ajustée après le cadrage de la section banque.
