#!/usr/bin/env bash
# ============================================================================
# run.sh — Compile, initialise les bases, déploie et démarre l'application
#          « Inscription » (WAR Java EE / Jakarta EE) sur Tomcat.
#
# Ce script réalise, dans l'ordre, TOUT le démarrage du projet :
#   1. charge la configuration (bases PostgreSQL, Tomcat)
#   2. vérifie que les outils nécessaires sont présents (Maven, Tomcat…)
#   3. vérifie que PostgreSQL répond et crée/met à jour les deux bases
#   4. compile le projet avec Maven et produit target/inscription.war
#   5. arrête un éventuel Tomcat déjà en cours
#   6. copie le WAR dans Tomcat et écrit les variables d'environnement
#   7. démarre Tomcat et attend la fin du déploiement
#
# Usage :
#   ./run.sh
#
# Configuration : peut être surchargée par un fichier .env (au même dossier)
# ou par des variables d'environnement :
#   INSC_DB_USER, INSC_DB_PASS, INSC_TEMP_URL, INSC_OFF_URL, CATALINA_HOME, PORT
# ============================================================================

# set -e : arrête le script à la première commande en erreur
# set -u : erreur si une variable non définie est utilisée
# set -o pipefail : un échec au milieu d'un pipe fait échouer tout le pipe
set -euo pipefail

# ----------------------------------------------------------------------------
# 0. Emplacement du script
# ----------------------------------------------------------------------------
# On se place dans le dossier du script, quel que soit l'endroit d'où il est
# lancé (permet de lancer « ./run.sh » ou « /chemin/vers/run.sh » indifféremment).
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# ----------------------------------------------------------------------------
# 1. Configuration
# ----------------------------------------------------------------------------
# Si un fichier .env existe à côté du script, on le charge : il peut définir
# INSC_DB_USER, INSC_DB_PASS, INSC_TEMP_URL, INSC_OFF_URL, CATALINA_HOME, PORT…
if [ -f "$SCRIPT_DIR/.env" ]; then
  # shellcheck disable=SC1091
  . "$SCRIPT_DIR/.env"
fi

# Valeurs par défaut utilisées si la variable n'est pas déjà définie.
# « : "${VAR:=valeur}" » ne modifie VAR que si elle est vide ou non définie.
: "${INSC_DB_USER:=postgres}"                                              # utilisateur PostgreSQL
: "${INSC_DB_PASS:=postgres}"                                              # mot de passe PostgreSQL
: "${INSC_TEMP_URL:=jdbc:postgresql://127.0.0.1:5432/inscriptions_temp}"   # base de travail
: "${INSC_OFF_URL:=jdbc:postgresql://127.0.0.1:5432/gestion_inscriptions}" # base officielle
: "${CATALINA_HOME:=/opt/tomcat}"                                          # dossier d'installation de Tomcat

# On exporte ces variables pour qu'elles soient transmises aux commandes filles
# (psql, Maven, Tomcat…) et donc à l'application Java.
export INSC_DB_USER INSC_DB_PASS INSC_TEMP_URL INSC_OFF_URL CATALINA_HOME

# Nom de l'application (contexte web) et chemin du WAR produit par Maven.
APP="inscription"
WAR="$SCRIPT_DIR/target/$APP.war"
# Port HTTP sur lequel répond Tomcat (utilisé seulement pour l'affichage final).
PORT="${PORT:-8080}"

# Petites fonctions utilitaires :
#   die  : affiche un message d'erreur sur la sortie d'erreur et arrête le script
#   info : affiche une étape en cours
die() { echo "ERREUR : $*" >&2; exit 1; }
info() { echo "==> $*"; }

# ----------------------------------------------------------------------------
# 2. Vérification des prérequis
# ----------------------------------------------------------------------------
# Maven doit être installé (mvn dans le PATH) pour compiler le projet.
command -v mvn >/dev/null 2>&1 || die "Maven (mvn) est introuvable."
# Le dossier de Tomcat doit exister et contenir les scripts de démarrage/arrêt.
[ -d "$CATALINA_HOME" ] || die "CATALINA_HOME introuvable : $CATALINA_HOME"
[ -x "$CATALINA_HOME/bin/startup.sh" ] || die "Tomcat introuvable dans $CATALINA_HOME"
[ -x "$CATALINA_HOME/bin/shutdown.sh" ] || die "Tomcat introuvable dans $CATALINA_HOME"

# ----------------------------------------------------------------------------
# 3. PostgreSQL : vérification de la connexion et initialisation des bases
# ----------------------------------------------------------------------------
info "Vérification de PostgreSQL"

# On extrait l'hôte et le port depuis l'URL JDBC de la base de travail.
# Exemple : jdbc:postgresql://127.0.0.1:5432/inscriptions_temp
#   → PG_HOST = 127.0.0.1   ;   PG_PORT = 5432
PG_HOST="$(echo "$INSC_TEMP_URL" | sed -E 's#.*//([^:/]+).*#\1#')"
PG_PORT="$(echo "$INSC_TEMP_URL" | sed -E 's#.*:([0-9]+)/.*#\1#')"

# pg_isready teste si le serveur PostgreSQL écoute à cette adresse/port.
# Si ce n'est pas le cas, on s'arrête avec un message clair.
pg_isready -h "$PG_HOST" -p "$PG_PORT" >/dev/null 2>&1 \
  || die "PostgreSQL n'est pas joignable (vérifiez qu'il est démarré)."

# On tente une connexion réelle avec les identifiants configurés.
# PGPASSWORD fournit le mot de passe sans prompt interactif ; -w interdit
# toute demande de mot de passe ; -tAc exécute une requête et renvoie le résultat.
if PGPASSWORD="$INSC_DB_PASS" psql -h "$PG_HOST" -p "$PG_PORT" -U "$INSC_DB_USER" \
     -d postgres -w -tAc "SELECT 1" >/dev/null 2>&1; then
  info "Connexion PostgreSQL OK ($INSC_DB_USER@$PG_HOST:$PG_PORT)"

  # Base de travail (inscriptions_temp) : tables source + dossiers en cours.
  # Le script SQL est idempotent (CREATE ... IF NOT EXISTS), on peut le rejouer.
  if [ -f "$SCRIPT_DIR/sql/01_base_temporaire.sql" ]; then
    info "Initialisation de la base de travail"
    PGPASSWORD="$INSC_DB_PASS" psql -q -h "$PG_HOST" -p "$PG_PORT" \
      -U "$INSC_DB_USER" -v ON_ERROR_STOP=1 \
      -f "$SCRIPT_DIR/sql/01_base_temporaire.sql" >/dev/null
  fi

  # Base officielle (gestion_inscriptions) : inscrits définitifs + pièces.
  if [ -f "$SCRIPT_DIR/sql/02_base_officielle.sql" ]; then
    info "Initialisation de la base officielle"
    PGPASSWORD="$INSC_DB_PASS" psql -q -h "$PG_HOST" -p "$PG_PORT" \
      -U "$INSC_DB_USER" -v ON_ERROR_STOP=1 \
      -f "$SCRIPT_DIR/sql/02_base_officielle.sql" >/dev/null
  fi
else
  # La connexion échoue : on prévient mais on continue (le déploiement peut
  # servir à diagnostiquer). L'application, elle, ne démarrera pas sans base.
  echo "AVERTISSEMENT : connexion PostgreSQL impossible avec $INSC_DB_USER@$PG_HOST:$PG_PORT."
  echo "               Vérifiez INSC_DB_USER / INSC_DB_PASS dans .env."
  echo "               Le déploiement continue, mais l'application ne pourra pas démarrer"
  echo "               tant que la base n'est pas accessible."
fi

# ----------------------------------------------------------------------------
# 4. Compilation du projet
# ----------------------------------------------------------------------------
# « mvn clean package » nettoie target/, compile les sources Java et fabrique
# le WAR (packaging déclaré dans pom.xml). -q = sortie silencieuse (erreurs seules).
info "Compilation du projet (mvn clean package)"
mvn -q clean package

# On vérifie que le WAR a bien été généré avant d'aller plus loin.
[ -f "$WAR" ] || die "Le WAR n'a pas été produit : $WAR"

# ----------------------------------------------------------------------------
# 5. Arrêt d'un Tomcat déjà en cours d'exécution
# ----------------------------------------------------------------------------
# pgrep détecte si le processus Java de Tomcat tourne déjà. Si oui, on l'arrête
# proprement avec shutdown.sh, puis on force l'arrêt (pkill) après 30 s si besoin.
if pgrep -f "org.apache.catalina.startup.Bootstrap" >/dev/null 2>&1; then
  info "Arrêt de Tomcat"
  "$CATALINA_HOME/bin/shutdown.sh" 2>/dev/null || true

  # Attente de l'arrêt effectif, au maximum 30 secondes.
  for _ in $(seq 1 30); do
    pgrep -f "org.apache.catalina.startup.Bootstrap" >/dev/null 2>&1 || break
    sleep 1
  done

  # Dernier recours si le processus résiste.
  pkill -f "org.apache.catalina.startup.Bootstrap" 2>/dev/null || true
fi

# ----------------------------------------------------------------------------
# 6. Déploiement du WAR et variables d'environnement de Tomcat
# ----------------------------------------------------------------------------
# On supprime l'ancienne version déployée (dossier + WAR) pour forcer un
# redéploiement propre, puis on copie le nouveau WAR dans webapps/.
info "Déploiement du WAR"
rm -rf "$CATALINA_HOME/webapps/$APP" "$CATALINA_HOME/webapps/$APP.war"
cp "$WAR" "$CATALINA_HOME/webapps/$APP.war"

# Tomcat lit $CATALINA_HOME/bin/setenv.sh au démarrage. On y écrit les
# variables que l'application (ConfigBd.java) utilisera pour se connecter aux
# deux bases PostgreSQL via System.getenv().
info "Création de $CATALINA_HOME/bin/setenv.sh"
cat > "$CATALINA_HOME/bin/setenv.sh" <<EOF
export INSC_TEMP_URL="$INSC_TEMP_URL"
export INSC_OFF_URL="$INSC_OFF_URL"
export INSC_DB_USER="$INSC_DB_USER"
export INSC_DB_PASS="$INSC_DB_PASS"
EOF
chmod +x "$CATALINA_HOME/bin/setenv.sh"

# ----------------------------------------------------------------------------
# 7. Démarrage de Tomcat et attente du déploiement
# ----------------------------------------------------------------------------
info "Démarrage de Tomcat"
"$CATALINA_HOME/bin/startup.sh"

# On attend que Tomcat écrive dans catalina.out la ligne confirmant la fin du
# déploiement du WAR (max 60 s). Si le processus meurt entre-temps, on s'arrête.
info "Attente du déploiement (max 60 s)"
for _ in $(seq 1 60); do
  if grep -q "Le déploiement de l'archive.*\[$APP.war\].*s'est terminé" \
       "$CATALINA_HOME/logs/catalina.out" 2>/dev/null; then
    break
  fi
  if ! pgrep -f "org.apache.catalina.startup.Bootstrap" >/dev/null 2>&1; then
    die "Tomcat s'est arrêté. Consultez $CATALINA_HOME/logs/catalina.out"
  fi
  sleep 1
done

# ----------------------------------------------------------------------------
# 8. Fin : affichage de l'URL et de l'emplacement des journaux
# ----------------------------------------------------------------------------
echo
echo "Application démarrée : http://localhost:$PORT/$APP/connexion"
echo "Journaux : tail -f $CATALINA_HOME/logs/catalina.out"

# ----------------------------------------------------------------------------
# 9. Comptes de test (jeu de données sql/03_donnees_test.sql)
# ----------------------------------------------------------------------------
# Affichage des utilisateurs de démonstration utilisables sur la page de
# connexion : choisir le niveau (L1 ou M1) puis saisir le numéro de bac.
cat <<'EOF'

============================================================================
 COMPTES DE TEST (page de connexion : niveau + numéro de baccalauréat)
============================================================================
 Niveau | Numéro de bac | Profil
--------+---------------+---------------------------------------------------
   L1   | TEST-L1-001   | 2 filières admises (Informatique, Physique)
   L1   | TEST-L1-002   | 1 admise (Physique) + 1 non admise (Chimie)
   L1   | TEST-L1-003   | admise en Chimie, mineure (née en 2010)
   M1   | TEST-M1-001   | admise en Chimie (M1, avec licence)
   L1   | INCONNU-999   | aucune candidature (test d'erreur)
============================================================================
 Pour (re)charger ces comptes : psql -U postgres -h 127.0.0.1 \
   -f sql/03_donnees_test.sql
 (attention : ce script vide les tables de travail)
============================================================================
EOF
