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
