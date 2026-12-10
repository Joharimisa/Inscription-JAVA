# Guide — Établir l'architecture puis pousser

## Décision retenue

- **Je pousse uniquement l'architecture** : les dossiers vides avec un `.gitkeep`.
- **Aucun fichier de code métier** (Java, JSP, CSS, SQL) n'est poussé à cette étape.
- J'utilise la branche déjà créée par mon collègue : **`origin/feature/inscription`**.
- **Je ne crée pas une deuxième branche `feature/inscription`**.
- Ensuite, **P1, P2 et P3 créent chacun leurs fichiers** dans leurs propres sous-branches,
  à partir de `feature/inscription`.
- La refonte complète corrigée dans `/home/mit/Téléchargements/INSCRIPTION/inscription`
  reste une **référence locale** : on ne la pousse pas en bloc.

---

## Étape 0 — Vérifier la branche du collègue

```bash
cd ~/Téléchargements/INSCRIPTION/FullcriptionRange3
git fetch origin --prune
git branch -r | grep 'feature/inscription'
```

Tu dois voir :

```
origin/feature/inscription
```

> Cette branche contient déjà `modele/Dossier.java` (fichier de P2). ⚠️ Cette
> version ne compile pas (`final` sur des champs modifiés par les setters) : P2
> doit la corriger, voir `GUIDE-PUSH-P2.md`. Ne pas la supprimer.

---

## Étape 1 — Créer la branche d'architecture

```bash
git switch -c feature/inscription-archi origin/feature/inscription
```

---

## Étape 2 — Créer uniquement les dossiers manquants

Dossiers **déjà présents** dans `feature/inscription` (ne pas recréer) :

```
webapp/src/main/java/mg/scolarite/inscription/dao/
webapp/src/main/java/mg/scolarite/inscription/modele/   (+ Dossier.java)
webapp/src/main/java/mg/scolarite/inscription/service/
webapp/src/main/java/mg/scolarite/inscription/servlet/
webapp/src/main/webapp/inscription/
webapp/src/main/webapp/css/
webapp/src/main/resources/
```

Créer les dossiers manquants :

```bash
mkdir -p webapp/src/main/java/mg/scolarite/inscription/{config,util,filtre,listener,dao/jdbc}
mkdir -p webapp/src/main/webapp/inscription/fragments/onglets

for d in config util filtre listener dao/jdbc; do
  touch "webapp/src/main/java/mg/scolarite/inscription/$d/.gitkeep"
done
touch webapp/src/main/webapp/inscription/fragments/.gitkeep
touch webapp/src/main/webapp/inscription/fragments/onglets/.gitkeep
```

---

## Étape 3 — Vérifier avant de committer

```bash
git status
find webapp/src/main/java/mg/scolarite/inscription -type f | sort
find webapp/src/main/webapp/inscription -type f | sort
```

Attendu : **uniquement des `.gitkeep` ajoutés** (et les fichiers déjà présents dans la
branche, comme `Dossier.java` et les `README.md`).

---

## Étape 4 — Commit et push

```bash
git add webapp/src/main/java/mg/scolarite/inscription \
        webapp/src/main/webapp/inscription

git commit -m "chore(inscription): arborescence du module (dossiers vides)"
git push -u origin feature/inscription-archi
```

---

## Étape 5 — Ouvrir la PR vers la branche du module

```bash
gh pr create \
  --base feature/inscription \
  --head feature/inscription-archi \
  --title "chore(inscription): arborescence du module" \
  --body "Ajout des dossiers vides : config, util, filtre, listener, dao/jdbc et fragments/onglets. Aucun code métier."
```

Si `gh` n'est pas configuré, ouvre la PR sur GitHub : base **`feature/inscription`**,
comparer **`feature/inscription-archi`**.

### Variante : push direct sur `feature/inscription`

Uniquement si ton collègue est d'accord :

```bash
git switch feature/inscription
git pull origin feature/inscription
# refaire l'étape 2, puis :
git add webapp/src/main/java/mg/scolarite/inscription \
        webapp/src/main/webapp/inscription
git commit -m "chore(inscription): arborescence du module (dossiers vides)"
git push origin feature/inscription
```

---

## Étape 6 — Après fusion : chacun crée sa sous-branche

Une fois l'architecture fusionnée dans `feature/inscription` :

```bash
git fetch origin

# P1
git switch -c feature/inscription-p1 origin/feature/inscription

# P2
git switch -c feature/inscription-p2 origin/feature/inscription

# P3 (toi)
git switch -c feature/inscription-p3 origin/feature/inscription
```

Chacun ajoute **uniquement ses propres fichiers** dans les dossiers déjà en place, puis :

```bash
git add <ses fichiers précis>
git commit -m "feat(inscription): ..."
git push -u origin feature/inscription-p1   # ou p2 / p3
```

Puis une PR **vers `feature/inscription`** (pas `develop`, pas `main`).

---

## Répartition des fichiers (d'après `Partage.md`)

### P1 — Connexion + affichage préinscription

```
config/ConfigBd.java, Constantes.java, Messages.java
util/Jetons.java, Flash.java
filtre/EncodageFiltre.java, AuthFiltre.java, CsrfFiltre.java, EnTetesSecuriteFiltre.java
listener/InitialisationListener.java
servlet/ConnexionServlet.java, DeconnexionServlet.java, EspaceServlet.java, Contexte.java
service/FiliereService.java, FiliereServiceImpl.java, Services.java
dao/AdmisDao.java, dao/jdbc/AdmisDaoJdbc.java
modele/Candidature.java, EntreeFiliere.java
webapp/src/main/webapp/inscription/connexion.jsp
webapp/src/main/webapp/inscription/espace.jsp
webapp/src/main/webapp/inscription/fragments/entete.jsp, bandeau.jsp, messages.jsp, barre-filieres.jsp
webapp/src/main/webapp/css/inscription.css
sql/inscription_source.sql  (tables source)
```

### P2 — Informations personnelles + banque

```
config/ReglesMetier.java, Sql.java, Schema.java
util/Validateurs.java
modele/Dossier.java (déjà présent), Champ.java, ChampVue.java
dao/DossierDao.java, CorrectionDao.java, EspaceDao.java
dao/jdbc/DossierDaoJdbc.java, CorrectionDaoJdbc.java, EspaceDaoJdbc.java, Connexions.java
service/DossierService.java, DossierServiceImpl.java
servlet/InformationsServlet.java
webapp/src/main/webapp/inscription/fragments/onglets/informations.jsp
webapp/src/main/webapp/inscription/fragments/onglets/paiement.jsp
sql/inscription_temp.sql  (tables de travail)
tests/test_scenarios.py
```

### P3 — Suivi + pièces + soumission officielle (toi)

```
modele/Etat.java, PieceDef.java, PieceVue.java, PieceContenu.java
dao/PieceDao.java, InscritDao.java
dao/jdbc/PieceDaoJdbc.java, InscritDaoJdbc.java
service/CompletudeService.java, CompletudeServiceImpl.java
service/PieceService.java, PieceServiceImpl.java
service/SoumissionService.java, SoumissionServiceImpl.java
servlet/PiecesServlet.java, PieceFichierServlet.java, SoumissionServlet.java
webapp/src/main/webapp/inscription/fragments/onglets/suivi.jsp
webapp/src/main/webapp/inscription/fragments/onglets/pieces.jsp
sql/inscription_officiel.sql  (tables officielles)
```

### Fichiers partagés — PR séparée ou accord du propriétaire

```
commun/
docs/CONTRAT.md
sql/schema.sql
webapp/pom.xml
webapp/src/main/webapp/WEB-INF/web.xml
webapp/src/main/webapp/Admission.jsp
```

---

## À ne pas faire

- Ne pas pousser la refonte complète (`/home/mit/Téléchargements/INSCRIPTION/inscription`)
  en bloc.
- Ne pas créer une deuxième branche `feature/inscription`.
- Ne pas écraser `modele/Dossier.java` sans accord : il appartient à P2. ⚠️ La
  version actuelle ne compile pas ; P2 doit la corriger (`GUIDE-PUSH-P2.md`).
- Ne pas modifier seul `web.xml`, `pom.xml`, `sql/schema.sql`, `commun/`, `docs/CONTRAT.md`.
- Ne jamais pousser directement sur `main`.
- Ne pas résoudre seul un conflit sur un fichier partagé.

---

## Vérification finale de l'étape architecture

```bash
# seuls des .gitkeep doivent apparaître
git diff --name-only origin/feature/inscription

# build de contrôle (aucun code ajouté, doit passer)
mvn -q -f webapp/pom.xml clean package
```

Si `git diff --name-only` affiche autre chose que des `.gitkeep`, tu as poussé trop de
choses : retire les fichiers concernés avant de committer.
