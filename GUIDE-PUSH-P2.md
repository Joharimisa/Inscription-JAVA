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
