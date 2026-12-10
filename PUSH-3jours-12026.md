# Push en 3 jours — Module Inscription (P3 + correctif `Dossier` P2)

> **À exécuter dans l'ordre.** Tu pousses **ton lot P3** + le **correctif
> `Dossier.java`** (fichier P2, accord obtenu). Les trois guides complets
> (P1, P2, P3) sont en annexe à la fin de ce fichier.

## 0. Variables et règles

```bash
export REF=~/Téléchargements/INSCRIPTION/inscription
export OFF=~/Téléchargements/INSCRIPTION/FullcriptionRange3
export SRC=$REF/webapp/src/main/java/mg/scolarite/inscription
export DST=webapp/src/main/java/mg/scolarite/inscription   # relatif à $OFF
```

- Ne jamais pousser directement sur `main`, `develop` ou `feature/inscription`.
- Chaque jour : commit + push sur ta branche ; la PR se met à jour toute seule.
- Build : `mvn -q -f webapp/pom.xml clean package` (depuis `$OFF`).
- Le build complet ne sera vert qu'après intégration des 3 lots (P1 + P2 + P3).
- Le socle P3 du Jour 1 est vert **à condition que le correctif `Dossier` soit mergé**.

## 1. Vue d'ensemble

| Jour | Branche | Contenu | Résultat attendu |
|---|---|---|---|
| **1 — aujourd'hui** | `fix/inscription-dossier` puis `feature/inscription-p3` | Correctif `Dossier` + socle P3 | Socle P3 compile si le correctif est mergé |
| **2 — demain** | `feature/inscription-p3` | DAO JDBC + services P3 | PR draft mise à jour |
| **3 — après-demain** | `feature/inscription-p3` | Servlets + JSP P3 | PR prête, build d'intégration |

---

## Jour 1 — Aujourd'hui

### 1.1 Débloquer `Dossier.java` (P2, accord obtenu)

La version du dépôt ne compile pas : `infosConfirmees`, `sansCin`, `soumis` sont
`final` alors que les setters les modifient. On applique le correctif minimal
(une seule ligne), pour garder un diff propre.

```bash
cd "$OFF"
git fetch origin --prune
git switch -c fix/inscription-dossier origin/feature/inscription

sed -i 's/private final boolean infosConfirmees, sansCin, soumis;/private boolean infosConfirmees, sansCin, soumis;/' \
  webapp/src/main/java/mg/scolarite/inscription/modele/Dossier.java

git diff -- webapp/src/main/java/mg/scolarite/inscription/modele/Dossier.java
```

Attendu : **1 fichier, 1 ligne changée** :

```diff
-    private final boolean infosConfirmees, sansCin, soumis;
+    private boolean infosConfirmees, sansCin, soumis;
```

```bash
git add webapp/src/main/java/mg/scolarite/inscription/modele/Dossier.java
git commit -m "fix(inscription): rendre Dossier compilable (champs non final)"
git push -u origin fix/inscription-dossier
```

Ouvre la PR de correctif :

```bash
gh pr create \
  --base feature/inscription \
  --head fix/inscription-dossier \
  --title "fix(inscription): Dossier.java compilable" \
  --body "Corrige les champs final modifies par les setters. Debloque le build de feature/inscription."
```

Merge rapide si tu as les droits (sinon demande le merge et continue) :

```bash
gh pr merge --squash --delete-branch fix/inscription-dossier
```

### 1.2 Socle P3

```bash
git switch feature/inscription-p3
# Si la branche n'existe pas :
# git switch -c feature/inscription-p3 origin/feature/inscription

git fetch origin --prune
git rebase origin/feature/inscription

cp "$REF/sql/inscription_officiel.sql" sql/

cp "$SRC/modele/Etat.java" \
   "$SRC/modele/PieceDef.java" \
   "$SRC/modele/PieceVue.java" \
   "$SRC/modele/PieceContenu.java" \
   "$DST/modele/"

cp "$SRC/dao/PieceDao.java" "$SRC/dao/InscritDao.java" "$DST/dao/"

git add sql/inscription_officiel.sql \
        "$DST/modele/Etat.java" \
        "$DST/modele/PieceDef.java" \
        "$DST/modele/PieceVue.java" \
        "$DST/modele/PieceContenu.java" \
        "$DST/dao/PieceDao.java" \
        "$DST/dao/InscritDao.java"

git commit -m "feat(inscription): socle P3 (SQL officiel, modeles et interfaces DAO)"
git push -u origin feature/inscription-p3
```

Crée la PR P3 en **draft** (si elle n'existe pas encore) :

```bash
gh pr create --draft \
  --base feature/inscription \
  --head feature/inscription-p3 \
  --title "feat(inscription): suivi, pieces et soumission officielle (P3)" \
  --body "Socle P3 : SQL officiel, modeles pieces et interfaces DAO. Suite : DAO JDBC, services, servlets, JSP."
```

Vérification du Jour 1 :

```bash
mvn -q -f webapp/pom.xml clean package
```

- **OK** : le correctif `Dossier` est mergé et le socle P3 est bon.
- **Échec sur `Dossier.java`** : le correctif n'est pas encore mergé ; attends/rebase,
  puis relance. Le socle P3 lui-même est correct.

---

## Jour 2 — Demain

### 2.1 DAO JDBC

```bash
cd "$OFF"
git switch feature/inscription-p3
git fetch origin --prune
git rebase origin/feature/inscription

cp "$SRC/dao/jdbc/PieceDaoJdbc.java" \
   "$SRC/dao/jdbc/InscritDaoJdbc.java" \
   "$DST/dao/jdbc/"

git add "$DST/dao/jdbc/PieceDaoJdbc.java" \
        "$DST/dao/jdbc/InscritDaoJdbc.java"

git commit -m "feat(inscription): DAO JDBC des pieces et des inscrits (P3)"
```

### 2.2 Services

```bash
cp "$SRC/service/CompletudeService.java" \
   "$SRC/service/CompletudeServiceImpl.java" \
   "$SRC/service/PieceService.java" \
   "$SRC/service/PieceServiceImpl.java" \
   "$SRC/service/SoumissionService.java" \
   "$SRC/service/SoumissionServiceImpl.java" \
   "$DST/service/"

git add "$DST/service/CompletudeService.java" \
        "$DST/service/CompletudeServiceImpl.java" \
        "$DST/service/PieceService.java" \
        "$DST/service/PieceServiceImpl.java" \
        "$DST/service/SoumissionService.java" \
        "$DST/service/SoumissionServiceImpl.java"

git commit -m "feat(inscription): services de completude, pieces et soumission (P3)"
git push
```

> **Normal** : ces fichiers ne compilent pas seuls tant que P1/P2 ne sont pas
> intégrés (`Connexions`, `Constantes`, `Dossier`, etc.). La PR reste en draft.

---

## Jour 3 — Après-demain

### 3.1 Servlets + JSP

```bash
cd "$OFF"
git switch feature/inscription-p3
git fetch origin --prune
git rebase origin/feature/inscription

cp "$SRC/servlet/PiecesServlet.java" \
   "$SRC/servlet/PieceFichierServlet.java" \
   "$SRC/servlet/SoumissionServlet.java" \
   "$DST/servlet/"

cp "$REF/webapp/src/main/webapp/inscription/fragments/onglets/suivi.jsp" \
   "$REF/webapp/src/main/webapp/inscription/fragments/onglets/pieces.jsp" \
   webapp/src/main/webapp/inscription/fragments/onglets/

git add "$DST/servlet/PiecesServlet.java" \
        "$DST/servlet/PieceFichierServlet.java" \
        "$DST/servlet/SoumissionServlet.java" \
        webapp/src/main/webapp/inscription/fragments/onglets/suivi.jsp \
        webapp/src/main/webapp/inscription/fragments/onglets/pieces.jsp

git commit -m "feat(inscription): servlets et vues suivi/pieces (P3)"
git push
```

### 3.2 Build d'intégration

Quand P1 et P2 ont aussi poussé leurs branches :

```bash
git fetch origin
git switch -c temp/inscription-integration origin/feature/inscription
git merge --no-ff origin/feature/inscription-p1
git merge --no-ff origin/feature/inscription-p2
git merge --no-ff origin/feature/inscription-p3

mvn -q -f webapp/pom.xml clean package
```

- **OK** : merge les 3 PR dans `feature/inscription`, puis :
  ```bash
  git switch feature/inscription
  git pull origin feature/inscription
  mvn -q -f webapp/pom.xml clean package
  python3 -m py_compile tests/test_scenarios.py
  ```
- **Échec** : corriger sur la branche responsable, rebase, push, puis refaire
  le build d'intégration.

### 3.3 PR prête pour relecture

```bash
gh pr ready feature/inscription-p3
```

Après merge des 3 lots, ouvrir la PR finale :

```
feature/inscription → develop
```

---

# Annexes — Guides complets

Les trois guides ci-dessous sont la version complète, pour référence (P1, P2, P3).


---

# Annexe A — Guide P1 complet

# Guide de push — P1 (Connexion + affichage préinscription)

## 1. Prérequis

- La branche **`feature/inscription`** contient déjà l'architecture
  (dossiers `config/`, `util/`, `filtre/`, `listener/`, `servlet/`, `service/`,
  `dao/`, `dao/jdbc/`, `modele/`, `webapp/inscription/fragments/onglets/`).
- Le dépôt officiel est cloné dans `~/Téléchargements/INSCRIPTION/FullcriptionRange3`.
- La refonte de référence est dans `~/Téléchargements/INSCRIPTION/inscription`.

## 2. Créer ta branche

```bash
cd ~/Téléchargements/INSCRIPTION/FullcriptionRange3
git fetch origin --prune
git switch -c feature/inscription-p1 origin/feature/inscription
```

## 3. Copier uniquement tes fichiers

```bash
SRC=~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/java/mg/scolarite/inscription
DST=webapp/src/main/java/mg/scolarite/inscription

# config
cp "$SRC/config/ConfigBd.java" \
   "$SRC/config/Constantes.java" \
   "$SRC/config/Messages.java" \
   "$DST/config/"

# util
cp "$SRC/util/Jetons.java" "$SRC/util/Flash.java" "$DST/util/"

# filtres + listener
cp "$SRC/filtre/"*.java "$DST/filtre/"
cp "$SRC/listener/InitialisationListener.java" "$DST/listener/"

# servlets P1
cp "$SRC/servlet/ConnexionServlet.java" \
   "$SRC/servlet/DeconnexionServlet.java" \
   "$SRC/servlet/EspaceServlet.java" \
   "$SRC/servlet/Contexte.java" \
   "$DST/servlet/"

# services P1 + câblage
cp "$SRC/service/FiliereService.java" \
   "$SRC/service/FiliereServiceImpl.java" \
   "$SRC/service/Services.java" \
   "$DST/service/"

# DAO + modèle P1
cp "$SRC/dao/AdmisDao.java" "$DST/dao/"
cp "$SRC/dao/jdbc/AdmisDaoJdbc.java" "$DST/dao/jdbc/"
cp "$SRC/modele/Candidature.java" "$SRC/modele/EntreeFiliere.java" "$DST/modele/"
```

JSP, CSS et SQL :

```bash
SRC_WEB=~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/webapp

cp "$SRC_WEB/inscription/connexion.jsp" "$SRC_WEB/inscription/espace.jsp" \
   webapp/src/main/webapp/inscription/

cp "$SRC_WEB/inscription/fragments/entete.jsp" \
   "$SRC_WEB/inscription/fragments/bandeau.jsp" \
   "$SRC_WEB/inscription/fragments/messages.jsp" \
   "$SRC_WEB/inscription/fragments/barre-filieres.jsp" \
   webapp/src/main/webapp/inscription/fragments/

cp "$SRC_WEB/css/inscription.css" webapp/src/main/webapp/css/

cp ~/Téléchargements/INSCRIPTION/inscription/sql/inscription_source.sql \
   ~/Téléchargements/INSCRIPTION/inscription/sql/inscription_donnees_test.sql \
   sql/
```

`web.xml` (fichier partagé, mais P1 en est le propriétaire pour les filtres) :

```bash
cp ~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/webapp/WEB-INF/web.xml \
   webapp/src/main/webapp/WEB-INF/web.xml
```

> Règle `CONTRIBUTING.md` : `web.xml` est partagé. Fais-le valider par le chef de
> projet ou ouvre une PR séparée uniquement sur ce fichier.

## 4. Fichiers que tu ne dois pas copier

```
modele/Dossier.java          (déjà présent, appartient à P2)
modele/Champ*.java           (P2)
dao/Dossier*, Correction*, Espace*, Inscrit*, Piece*  (P2/P3)
dao/jdbc/Connexions.java     (P2)
config/ReglesMetier, Sql, Schema (P2)
service/Dossier*, Piece*, Completude*, Soumission*    (P2/P3)
servlet/InformationsServlet, PiecesServlet, PieceFichierServlet, SoumissionServlet (P2/P3)
sql/inscription_temp.sql, sql/inscription_officiel.sql (P2/P3)
webapp/pom.xml               (partagé, déjà à jour)
sql/schema.sql               (partagé)
docs/CONTRAT.md              (partagé)
commun/                      (partagé)
Admission.jsp                (partagé)
```

## 5. Build

```bash
mvn -q -f webapp/pom.xml clean package
```

**Important** : ta branche ne compilera pas complètement seule, car `Services.java` et
`EspaceServlet.java` utilisent les classes P2/P3 (`Dossier`, `DossierService`,
`PieceService`, etc.). C'est normal : le build final se fait sur `feature/inscription`
après fusion des trois parties. Pour vérifier ta syntaxe, coordonne-toi avec P2/P3 ou
travaille sur une branche d'intégration temporaire.

## 6. Commit

```bash
git add webapp/src/main/java/mg/scolarite/inscription/config \
        webapp/src/main/java/mg/scolarite/inscription/util \
        webapp/src/main/java/mg/scolarite/inscription/filtre \
        webapp/src/main/java/mg/scolarite/inscription/listener \
        webapp/src/main/java/mg/scolarite/inscription/servlet \
        webapp/src/main/java/mg/scolarite/inscription/service/FiliereService.java \
        webapp/src/main/java/mg/scolarite/inscription/service/FiliereServiceImpl.java \
        webapp/src/main/java/mg/scolarite/inscription/service/Services.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/AdmisDao.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/AdmisDaoJdbc.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/Candidature.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/EntreeFiliere.java \
        webapp/src/main/webapp/inscription \
        webapp/src/main/webapp/css/inscription.css \
        webapp/src/main/webapp/WEB-INF/web.xml \
        sql/inscription_source.sql \
        sql/inscription_donnees_test.sql

git commit -m "feat(inscription): connexion et affichage des résultats (P1)"
```

## 7. Rebase, push, PR

```bash
git fetch origin
git rebase origin/feature/inscription
git push -u origin feature/inscription-p1

gh pr create \
  --base feature/inscription \
  --head feature/inscription-p1 \
  --title "feat(inscription): connexion et affichage des résultats (P1)" \
  --body "P1 : connexion, session/CSRF, filtres, affichage préinscription et filières.
Fichiers : config, util, filtre, listener, servlet, FiliereService, AdmisDao, JSP connexion/espace, CSS, SQL source."
```

## 8. Vérifications

```bash
git diff --name-only origin/feature/inscription
git status
```

Tu ne dois voir que **tes** fichiers. Ne pousse jamais sur `main`.

---

# Annexe B — Guide P2 complet

# Guide de push — P2 (Informations personnelles + banque)

## 1. Prérequis

- La branche **`feature/inscription`** contient déjà l'architecture
  (dossiers `config/`, `util/`, `filtre/`, `listener/`, `servlet/`, `service/`,
  `dao/`, `dao/jdbc/`, `modele/`, `webapp/inscription/fragments/onglets/`).
- `modele/Dossier.java` est **déjà présent** dans `feature/inscription`, mais la
  version du dépôt **ne compile pas** (`final` sur `infosConfirmees`, `sansCin`,
  `soumis` alors que les setters les modifient). P2 doit la corriger (voir §3).
- Le dépôt officiel : `~/Téléchargements/INSCRIPTION/FullcriptionRange3`.
- La refonte de référence : `~/Téléchargements/INSCRIPTION/inscription`.

## 2. Créer ta branche

```bash
cd ~/Téléchargements/INSCRIPTION/FullcriptionRange3
git fetch origin --prune
git switch -c feature/inscription-p2 origin/feature/inscription
```

## 3. Copier uniquement tes fichiers

```bash
SRC=~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/java/mg/scolarite/inscription
DST=webapp/src/main/java/mg/scolarite/inscription

# config
cp "$SRC/config/ReglesMetier.java" \
   "$SRC/config/Sql.java" \
   "$SRC/config/Schema.java" \
   "$DST/config/"

# util
cp "$SRC/util/Validateurs.java" "$DST/util/"

# modèles
cp "$SRC/modele/Champ.java" "$SRC/modele/ChampVue.java" "$DST/modele/"

# Dossier.java : correctif minimal (le fichier du dépôt ne compile pas)
sed -i 's/private final boolean infosConfirmees, sansCin, soumis;/private boolean infosConfirmees, sansCin, soumis;/' \
  "$DST/modele/Dossier.java"

# DAO + connexions
cp "$SRC/dao/DossierDao.java" \
   "$SRC/dao/CorrectionDao.java" \
   "$SRC/dao/EspaceDao.java" \
   "$DST/dao/"

cp "$SRC/dao/jdbc/DossierDaoJdbc.java" \
   "$SRC/dao/jdbc/CorrectionDaoJdbc.java" \
   "$SRC/dao/jdbc/EspaceDaoJdbc.java" \
   "$SRC/dao/jdbc/Connexions.java" \
   "$DST/dao/jdbc/"

# service P2
cp "$SRC/service/DossierService.java" \
   "$SRC/service/DossierServiceImpl.java" \
   "$DST/service/"

# servlet P2
cp "$SRC/servlet/InformationsServlet.java" "$DST/servlet/"
```

JSP et SQL :

```bash
SRC_WEB=~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/webapp

cp "$SRC_WEB/inscription/fragments/onglets/informations.jsp" \
   "$SRC_WEB/inscription/fragments/onglets/paiement.jsp" \
   webapp/src/main/webapp/inscription/fragments/onglets/

cp ~/Téléchargements/INSCRIPTION/inscription/sql/inscription_temp.sql sql/
```

Tests (P2 est propriétaire de `tests/test_scenarios.py`, chacun y ajoute ses scénarios) :

```bash
mkdir -p tests
cp ~/Téléchargements/INSCRIPTION/inscription/tests/test_scenarios.py tests/
```

## 4. Fichiers que tu ne dois pas copier

```
modele/Dossier.java          (c'est le tien : corriger la version du dépôt, voir §3)
config/ConfigBd, Constantes, Messages (P1)
util/Jetons, Flash           (P1)
filtre/                      (P1)
listener/                    (P1)
servlet/Connexion, Deconnexion, Espace, Contexte, Pieces, PieceFichier, Soumission (P1/P3)
service/Filiere*, Services, Piece*, Completude*, Soumission* (P1/P3)
dao/AdmisDao, PieceDao, InscritDao + jdbc           (P1/P3)
sql/inscription_source.sql, sql/inscription_officiel.sql (P1/P3)
webapp/pom.xml               (partagé, déjà à jour)
web.xml                      (P1)
sql/schema.sql               (partagé)
docs/CONTRAT.md              (partagé)
commun/                      (partagé)
Admission.jsp                (partagé)
```

## 5. Point de coordination avec P3

`config/Schema.java` t'appartient, mais il contient aussi `ddlOfficiel()` (partie P3).
P3 ne doit pas modifier ce fichier seul : il te fournit ses instructions par PR.

## 6. Build

```bash
mvn -q -f webapp/pom.xml clean package
```

**Important** : ta branche ne compilera pas complètement seule, car `Services.java`
(P1), `InitialisationListener` (P1) et les servlets P3 utilisent tes classes et
inversement. C'est normal : le build final se fait sur `feature/inscription` après
fusion des trois parties.

## 7. Commit

```bash
git add webapp/src/main/java/mg/scolarite/inscription/config/ReglesMetier.java \
        webapp/src/main/java/mg/scolarite/inscription/config/Sql.java \
        webapp/src/main/java/mg/scolarite/inscription/config/Schema.java \
        webapp/src/main/java/mg/scolarite/inscription/util/Validateurs.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/Dossier.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/Champ.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/ChampVue.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/DossierDao.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/CorrectionDao.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/EspaceDao.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/DossierDaoJdbc.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/CorrectionDaoJdbc.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/EspaceDaoJdbc.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/Connexions.java \
        webapp/src/main/java/mg/scolarite/inscription/service/DossierService.java \
        webapp/src/main/java/mg/scolarite/inscription/service/DossierServiceImpl.java \
        webapp/src/main/java/mg/scolarite/inscription/servlet/InformationsServlet.java \
        webapp/src/main/webapp/inscription/fragments/onglets/informations.jsp \
        webapp/src/main/webapp/inscription/fragments/onglets/paiement.jsp \
        sql/inscription_temp.sql \
        tests/test_scenarios.py

git commit -m "feat(inscription): informations personnelles et banque (P2)"
```

## 8. Rebase, push, PR

```bash
git fetch origin
git rebase origin/feature/inscription
git push -u origin feature/inscription-p2

gh pr create \
  --base feature/inscription \
  --head feature/inscription-p2 \
  --title "feat(inscription): informations personnelles et banque (P2)" \
  --body "P2 : dossier de travail, corrections, confirmation, onglets informations/paiement, connexions JDBC, SQL temp, tests."
```

## 9. Vérifications

```bash
git diff --name-only origin/feature/inscription
git status
```

Tu ne dois voir que **tes** fichiers. Ne pousse jamais sur `main`.

---

# Annexe C — Guide P3 complet

# Guide de push — P3 (Suivi + pièces + soumission officielle)

## 1. Prérequis

- La branche **`feature/inscription`** contient déjà l'architecture
  (dossiers `config/`, `util/`, `filtre/`, `listener/`, `servlet/`, `service/`,
  `dao/`, `dao/jdbc/`, `modele/`, `webapp/inscription/fragments/onglets/`).
- Le dépôt officiel : `~/Téléchargements/INSCRIPTION/FullcriptionRange3`.
- La refonte de référence : `~/Téléchargements/INSCRIPTION/inscription`.

> **Blocage connu** : `modele/Dossier.java` (P2) présent sur
> `feature/inscription` ne compile pas (`final` + setters). P2 doit le corriger.
> Tant que ce n'est pas fait, aucune branche ne sera verte. Le socle P3
> (SQL + modèles + interfaces DAO) compile dès que ce fichier est corrigé.

## 2. Créer ta branche

```bash
cd ~/Téléchargements/INSCRIPTION/FullcriptionRange3
git fetch origin --prune
git switch -c feature/inscription-p3 origin/feature/inscription
```

## 3. Copier uniquement tes fichiers

```bash
SRC=~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/java/mg/scolarite/inscription
DST=webapp/src/main/java/mg/scolarite/inscription

# modèles
cp "$SRC/modele/Etat.java" \
   "$SRC/modele/PieceDef.java" \
   "$SRC/modele/PieceVue.java" \
   "$SRC/modele/PieceContenu.java" \
   "$DST/modele/"

# DAO
cp "$SRC/dao/PieceDao.java" \
   "$SRC/dao/InscritDao.java" \
   "$DST/dao/"

cp "$SRC/dao/jdbc/PieceDaoJdbc.java" \
   "$SRC/dao/jdbc/InscritDaoJdbc.java" \
   "$DST/dao/jdbc/"

# services P3
cp "$SRC/service/CompletudeService.java" \
   "$SRC/service/CompletudeServiceImpl.java" \
   "$SRC/service/PieceService.java" \
   "$SRC/service/PieceServiceImpl.java" \
   "$SRC/service/SoumissionService.java" \
   "$SRC/service/SoumissionServiceImpl.java" \
   "$DST/service/"

# servlets P3
cp "$SRC/servlet/PiecesServlet.java" \
   "$SRC/servlet/PieceFichierServlet.java" \
   "$SRC/servlet/SoumissionServlet.java" \
   "$DST/servlet/"
```

JSP et SQL :

```bash
SRC_WEB=~/Téléchargements/INSCRIPTION/inscription/webapp/src/main/webapp

cp "$SRC_WEB/inscription/fragments/onglets/suivi.jsp" \
   "$SRC_WEB/inscription/fragments/onglets/pieces.jsp" \
   webapp/src/main/webapp/inscription/fragments/onglets/

cp ~/Téléchargements/INSCRIPTION/inscription/sql/inscription_officiel.sql sql/
```

## 4. Fichiers que tu ne dois pas copier

```
modele/Dossier.java          (P2 ; ⚠️ la version actuelle du dépôt ne compile pas, P2 doit la corriger)
modele/Champ*.java           (P2)
config/ConfigBd, Constantes, Messages (P1)
config/ReglesMetier, Sql, Schema     (P2)
util/Jetons, Flash, Validateurs      (P1/P2)
filtre/, listener/                   (P1)
servlet/Connexion, Deconnexion, Espace, Contexte, Informations (P1/P2)
service/Filiere*, Dossier*, Services (P1/P2)
dao/AdmisDao, Dossier*, Correction*, Espace* + jdbc (P1/P2)
dao/jdbc/Connexions.java             (P2)
sql/inscription_source.sql, sql/inscription_temp.sql (P1/P2)
webapp/pom.xml               (partagé, déjà à jour)
web.xml                      (P1)
sql/schema.sql               (partagé)
docs/CONTRAT.md              (partagé)
commun/                      (partagé)
Admission.jsp                (partagé)
```

## 5. Point de coordination avec P2

Les tables officielles (`inscrits_l1`, `inscrits_m1`, `pieces_inscrits`) sont créées :

- par `sql/inscription_officiel.sql` (ton fichier) ;
- et par `Schema.ddlOfficiel()` dans `config/Schema.java`, qui appartient à **P2**.

Tu ne modifies pas `Schema.java` seul : tu fournis les instructions à P2 via PR.

## 6. Build

```bash
mvn -q -f webapp/pom.xml clean package
```

**Important** : ta branche ne compilera pas complètement seule, car tes servlets et
services utilisent `Connexions` (P2), `Contexte`, `Constantes`, `Services`, `Flash`
(P1) et `Dossier` (P2). C'est normal : le build final se fait sur `feature/inscription`
après fusion des trois parties.

## 7. Commit

```bash
git add webapp/src/main/java/mg/scolarite/inscription/modele/Etat.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/PieceDef.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/PieceVue.java \
        webapp/src/main/java/mg/scolarite/inscription/modele/PieceContenu.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/PieceDao.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/InscritDao.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/PieceDaoJdbc.java \
        webapp/src/main/java/mg/scolarite/inscription/dao/jdbc/InscritDaoJdbc.java \
        webapp/src/main/java/mg/scolarite/inscription/service/CompletudeService.java \
        webapp/src/main/java/mg/scolarite/inscription/service/CompletudeServiceImpl.java \
        webapp/src/main/java/mg/scolarite/inscription/service/PieceService.java \
        webapp/src/main/java/mg/scolarite/inscription/service/PieceServiceImpl.java \
        webapp/src/main/java/mg/scolarite/inscription/service/SoumissionService.java \
        webapp/src/main/java/mg/scolarite/inscription/service/SoumissionServiceImpl.java \
        webapp/src/main/java/mg/scolarite/inscription/servlet/PiecesServlet.java \
        webapp/src/main/java/mg/scolarite/inscription/servlet/PieceFichierServlet.java \
        webapp/src/main/java/mg/scolarite/inscription/servlet/SoumissionServlet.java \
        webapp/src/main/webapp/inscription/fragments/onglets/suivi.jsp \
        webapp/src/main/webapp/inscription/fragments/onglets/pieces.jsp \
        sql/inscription_officiel.sql

git commit -m "feat(inscription): suivi, pièces et soumission officielle (P3)"
```

## 8. Rebase, push, PR

```bash
git fetch origin
git rebase origin/feature/inscription
git push -u origin feature/inscription-p3

gh pr create \
  --base feature/inscription \
  --head feature/inscription-p3 \
  --title "feat(inscription): suivi, pièces et soumission officielle (P3)" \
  --body "P3 : onglets suivi/pièces, upload avec contrôle MIME, complétude, soumission transactionnelle, numéro d'inscription, SQL officiel."
```

## 9. Vérifications

```bash
git diff --name-only origin/feature/inscription
git status
```

Tu ne dois voir que **tes** fichiers. Ne pousse jamais sur `main`.
