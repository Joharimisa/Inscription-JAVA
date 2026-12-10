# Push en 3 jours — Lot P2 (Informations personnelles + banque)

> **À exécuter dans l'ordre.** Ce plan pousse le lot **P2** en 3 jours, du plus
> indépendant vers le plus dépendant. Le guide P2 complet est en annexe.

## 0. Variables et règles

```bash
export REF=~/Téléchargements/INSCRIPTION/inscription
export OFF=~/Téléchargements/INSCRIPTION/FullcriptionRange3
export SRC=$REF/webapp/src/main/java/mg/scolarite/inscription
export SRC_WEB=$REF/webapp/src/main/webapp
export DST=webapp/src/main/java/mg/scolarite/inscription   # relatif à $OFF
```

- Ne jamais pousser directement sur `main`, `develop` ou `feature/inscription`.
- Chaque jour : commit + push sur `feature/inscription-p2` ; la PR se met à jour.
- Build : `mvn -q -f webapp/pom.xml clean package` (depuis `$OFF`).
- Le build complet ne sera vert qu'après intégration P1 + P2 + P3.

## Prérequis (ordre inter-équipes)

1. **Correctif `Dossier.java` mergé** (`fix/inscription-dossier`) : sinon rien ne compile.
2. **Socle P3 mergé** : `ReglesMetier` (P2) importe `PieceDef` (P3). Sans lui, le Jour 1
   reste rouge.
3. Pour les Jours 2 et 3, P1 doit avoir fourni `ConfigBd`, `Candidature`, `Messages`,
   `Constantes`, `Flash`, `Services`. Sinon, la branche P2 reste rouge : c'est normal,
   garde la PR en draft.

## 1. Vue d'ensemble

| Jour | Contenu | Dépendances | Résultat |
|---|---|---|---|
| **1 — aujourd'hui** | Modèles + config + SQL temp | `Dossier` corrigé, `PieceDef` (P3) | Socle P2 vert |
| **2 — demain** | `Validateurs`, `Connexions`, DAO interfaces + JDBC | P1 `ConfigBd`, `Candidature` | PR draft mise à jour |
| **3 — après-demain** | Service + servlet + JSP + tests | P1 `Messages`, `Constantes`, `Flash`, `Services` | PR prête, intégration |

---

## Jour 1 — Aujourd'hui

### 1.1 Se mettre à jour

```bash
cd "$OFF"
git fetch origin --prune
git switch feature/inscription-p2
# Si la branche n'existe pas :
# git switch -c feature/inscription-p2 origin/feature/inscription

git rebase origin/feature/inscription
```

Vérifie que le correctif `Dossier` est bien présent :

```bash
grep -n "private boolean infosConfirmees" \
  webapp/src/main/java/mg/scolarite/inscription/modele/Dossier.java
```

Si tu ne vois rien, le correctif n'est pas mergé : applique-le d'abord (voir annexe §3)
ou attends le merge de `fix/inscription-dossier`.

### 1.2 Copier le socle P2

```bash
cp "$SRC/modele/Champ.java" \
   "$SRC/modele/ChampVue.java" \
   "$DST/modele/"

cp "$SRC/config/Sql.java" \
   "$SRC/config/Schema.java" \
   "$SRC/config/ReglesMetier.java" \
   "$DST/config/"

cp "$REF/sql/inscription_temp.sql" sql/
```

### 1.3 Commit + push

```bash
git add "$DST/modele/Champ.java" \
        "$DST/modele/ChampVue.java" \
        "$DST/config/Sql.java" \
        "$DST/config/Schema.java" \
        "$DST/config/ReglesMetier.java" \
        sql/inscription_temp.sql

git commit -m "feat(inscription): socle P2 (modeles, config et SQL temporaire)"
git push -u origin feature/inscription-p2
```

### 1.4 Vérification

```bash
mvn -q -f webapp/pom.xml clean package
```

- **OK** : le socle P2 est bon (correctif `Dossier` + `PieceDef` présents).
- **Échec sur `PieceDef`** : le socle P3 n'est pas mergé ; attends/rebase.
- **Échec sur `Dossier`** : le correctif n'est pas mergé ; attends/rebase.

---

## Jour 2 — Demain

### 2.1 Couche accès données

```bash
cd "$OFF"
git switch feature/inscription-p2
git fetch origin --prune
git rebase origin/feature/inscription

# util
cp "$SRC/util/Validateurs.java" "$DST/util/"

# connexions JDBC (dépend de ConfigBd, P1)
cp "$SRC/dao/jdbc/Connexions.java" "$DST/dao/jdbc/"

# interfaces DAO
cp "$SRC/dao/DossierDao.java" \
   "$SRC/dao/CorrectionDao.java" \
   "$SRC/dao/EspaceDao.java" \
   "$DST/dao/"

# implémentations JDBC (dépendent de Connexions et Candidature, P1)
cp "$SRC/dao/jdbc/DossierDaoJdbc.java" \
   "$SRC/dao/jdbc/CorrectionDaoJdbc.java" \
   "$SRC/dao/jdbc/EspaceDaoJdbc.java" \
   "$DST/dao/jdbc/"
```

### 2.2 Commit + push

```bash
git add "$DST/util/Validateurs.java" \
        "$DST/dao/jdbc/Connexions.java" \
        "$DST/dao/DossierDao.java" \
        "$DST/dao/CorrectionDao.java" \
        "$DST/dao/EspaceDao.java" \
        "$DST/dao/jdbc/DossierDaoJdbc.java" \
        "$DST/dao/jdbc/CorrectionDaoJdbc.java" \
        "$DST/dao/jdbc/EspaceDaoJdbc.java"

git commit -m "feat(inscription): acces donnees P2 (DAO et connexions)"
git push
```

> **Normal** : cette étape ne compile pas seule tant que P1 n'a pas fourni
> `ConfigBd` (pour `Connexions`) et `Candidature` (pour `DossierDao`).
> La PR reste en draft.

---

## Jour 3 — Après-demain

### 3.1 Service + formulaire

```bash
cd "$OFF"
git switch feature/inscription-p2
git fetch origin --prune
git rebase origin/feature/inscription

cp "$SRC/service/DossierService.java" \
   "$SRC/service/DossierServiceImpl.java" \
   "$DST/service/"

cp "$SRC/servlet/InformationsServlet.java" "$DST/servlet/"

cp "$SRC_WEB/inscription/fragments/onglets/informations.jsp" \
   "$SRC_WEB/inscription/fragments/onglets/paiement.jsp" \
   webapp/src/main/webapp/inscription/fragments/onglets/

mkdir -p tests
cp "$REF/tests/test_scenarios.py" tests/
```

### 3.2 Commit + push

```bash
git add "$DST/service/DossierService.java" \
        "$DST/service/DossierServiceImpl.java" \
        "$DST/servlet/InformationsServlet.java" \
        webapp/src/main/webapp/inscription/fragments/onglets/informations.jsp \
        webapp/src/main/webapp/inscription/fragments/onglets/paiement.jsp \
        tests/test_scenarios.py

git commit -m "feat(inscription): service dossier, formulaire informations et tests (P2)"
git push
```

### 3.3 Build d'intégration

Quand P1 et P3 ont aussi poussé leurs branches :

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
- **Échec** : corriger sur la branche responsable, rebase, push, puis refaire le build.

### 3.4 PR prête

```bash
gh pr ready feature/inscription-p2
```

Après merge des 3 lots : PR `feature/inscription → develop`.

---

# Annexe — Guide P2 complet

> Si le correctif `Dossier` n'est pas encore mergé, applique-le d'abord (voir §3).

---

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
