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
