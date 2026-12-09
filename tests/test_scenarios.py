"""Tests d'acceptation de l'itération 2 (PROMPT §10).

Usage : python3 tests/test_scenarios.py
Variables : INSC_TEST_URL, PGHOST, PGPORT, PGUSER, PGPASSWORD.

ATTENTION : les tables de travail sont vidées au démarrage.
"""
import http.cookiejar
import os
import re
import subprocess
import urllib.error
import urllib.parse
import urllib.request

RACINE = os.getenv("INSC_TEST_URL", "http://127.0.0.1:8080/inscription")
CONNEXION = RACINE + "/connexion"
ESPACE = RACINE + "/espace"
PSQL = ["psql", "-U", os.getenv("PGUSER", "postgres"),
        "-h", os.getenv("PGHOST", "127.0.0.1"),
        "-p", os.getenv("PGPORT", "55432"), "-At"]
reussis = []
echoues = []


def verifier(nom, condition, detail=""):
    (reussis if condition else echoues).append(nom)
    print(("PASS  " if condition else "FAIL  ") + nom + (("  -> " + detail) if detail and not condition else ""))


def sql(base, requete):
    environnement = dict(os.environ)
    environnement.setdefault("PGPASSWORD", "postgres")
    return subprocess.check_output(PSQL + ["-d", base, "-c", requete],
                                   env=environnement, text=True).strip()


class Client:
    def __init__(self):
        self.cookies = http.cookiejar.CookieJar()
        self.opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.cookies))
        self.jeton = None

    def get(self, url):
        return self.opener.open(url).read().decode("utf-8")

    def extrair_jeton(self, html):
        m = re.search(r'name="csrf" value="([^"]+)"', html)
        return m.group(1) if m else None

    def connexion(self, bac, niveau):
        html = self.get(CONNEXION)
        self.jeton = self.extrair_jeton(html)
        html = self.post(CONNEXION, {"niveau": niveau, "numeroBacc": bac})
        self.jeton = self.extrair_jeton(html)
        return html

    def post(self, url, champs, fichiers=None):
        donnees = dict(champs)
        if self.jeton:
            donnees["csrf"] = self.jeton
        if not fichiers:
            requete = urllib.request.Request(url, data=urllib.parse.urlencode(donnees).encode(),
                headers={"Content-Type": "application/x-www-form-urlencoded"})
            return self.opener.open(requete).read().decode("utf-8")
        limite = "----iteration2"
        corps = b""
        for cle, valeur in donnees.items():
            corps += ("--%s\r\nContent-Disposition: form-data; name=\"%s\"\r\n\r\n%s\r\n"
                      % (limite, cle, valeur)).encode("utf-8")
        for cle, (nom, contenu) in (fichiers or {}).items():
            corps += ("--%s\r\nContent-Disposition: form-data; name=\"%s\"; filename=\"%s\"\r\n"
                      "Content-Type: application/octet-stream\r\n\r\n" % (limite, cle, nom)).encode("utf-8")
            corps += contenu + b"\r\n"
        corps += ("--%s--\r\n" % limite).encode("utf-8")
        requete = urllib.request.Request(url, data=corps,
            headers={"Content-Type": "multipart/form-data; boundary=" + limite})
        return self.opener.open(requete).read().decode("utf-8")

    def espace(self, filiere=None, section=None):
        url = ESPACE
        if filiere or section:
            url += "?" + urllib.parse.urlencode({"filiere": filiere or "", "section": section or "suivi"})
        return self.get(url)

    def froncles(self, html):
        return [urllib.parse.unquote_plus(x) for x in re.findall(r'[?&]filiere=([^&"]+)', html)]

    def obligatoire(self, html, libelle):
        return (libelle + "</b> <span class=\"m\">· obligatoire") in html


def nettoyer():
    sql("inscriptions_temp", "TRUNCATE temp_l1, temp_m1, temp_pieces, temp_corrections, espace_etudiant RESTART IDENTITY CASCADE")
    sql("gestion_inscriptions", "TRUNCATE pieces_inscrits, inscrits_l1, inscrits_m1 RESTART IDENTITY CASCADE")


def main():
    nettoyer()
    c = Client()
    pdf = b"%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\n%%EOF\n"

    html = c.get(CONNEXION)
    verifier("page connexion + jeton CSRF", "Accéder à mon espace" in html and c.extrair_jeton(html))

    html = c.connexion("INCONNU-999", "L1")
    verifier("candidature introuvable", "Aucune candidature trouvée" in html)

    # Deux filières admises : pas d'ouverture automatique
    html = c.connexion("TEST-L1-001", "L1")
    verifier("2 filières admises : choix proposé", "Choisissez une filière" in html)
    clefs = c.froncles(html)
    verifier("2 entrées cliquables", len(set(clefs)) >= 2, str(set(clefs)))
    verifier("aucune entrée non admise", "Non admis(e)" not in html)

    # Dossier créé au clic, mention/parcours non modifiables
    cle_info = next(k for k in clefs if k.startswith("Informatique"))
    html = c.espace(cle_info, "informations")
    verifier("dossier créé au clic", "RAKOTO" in html and "Informatique générale" in html)
    verifier("mention/parcours non modifiables", 'name="champ" value="mention"' not in html
             and 'name="champ" value="parcours"' not in html)
    verifier("sexe F normalisé", "Féminin" in html or "Masculin" in html)

    # Pièces : ordre et suppression
    html = c.espace(cle_info, "pieces")
    positions = [html.find(x) for x in ["CIN</b>", "Acte de naissance</b>", "Baccalauréat (original",
                                        "Quittance des droits", "Photos d’identité</b>"]]
    verifier("ordre CIN, acte, bac, quittance, photos", all(p >= 0 for p in positions)
             and positions == sorted(positions), str(positions))
    verifier("anciennes pièces absentes", "Fiche de préinscription" not in html
             and "Fiche de renseignements" not in html)
    verifier("majeur avec CIN : acte non demandé",
             c.obligatoire(html, "CIN") and not c.obligatoire(html, "Acte de naissance"))

    # Case « pas de CIN »
    html = c.post(ESPACE + "/pieces", {"action": "sansCin", "filiere": cle_info, "sansCin": "on"})
    verifier("case sans CIN enregistrée", "enregistré" in html)
    html = c.espace(cle_info, "pieces")
    verifier("ligne CIN masquée", 'name="code" value="CIN"' not in html)
    verifier("acte devenu obligatoire", c.obligatoire(html, "Acte de naissance"))
    c.post(ESPACE + "/pieces", {"action": "sansCin", "filiere": cle_info})
    html = c.espace(cle_info, "pieces")
    verifier("retrait de la case recalcule", 'name="code" value="CIN"' in html
             and not c.obligatoire(html, "Acte de naissance"))

    # Pièce invalide et soumission refusée si incomplet
    html = c.post(ESPACE + "/pieces", {"action": "upload", "filiere": cle_info, "code": "BACCALAUREAT"},
                  {"fichier": ("faux.pdf", b"pas un pdf")})
    verifier("faux PDF refusé", "Format refusé" in html)
    html = c.post(ESPACE + "/soumission", {"filiere": cle_info, "certifie": "on"})
    verifier("soumission incomplète refusée", "Dossier incomplet" in html)

    # Confirmation, pièces utiles + une inutile, soumission
    html = c.post(ESPACE + "/informations", {"action": "confirmer", "filiere": cle_info})
    verifier("informations confirmées", "confirmées" in html)
    for code in ["CIN", "BACCALAUREAT", "QUITTANCE", "PHOTOS", "ACTE_NAISSANCE"]:
        c.post(ESPACE + "/pieces", {"action": "upload", "filiere": cle_info, "code": code},
               {"fichier": (code.lower() + ".pdf", pdf)})
    html = c.espace(cle_info, "pieces")
    verifier("acte déposé mais facultatif", not c.obligatoire(html, "Acte de naissance"))
    html = c.post(ESPACE + "/soumission", {"filiere": cle_info, "certifie": "on"})
    verifier("numéro d’inscription affiché", "UAO0001-2027L1" in html)
    ligne = sql("gestion_inscriptions", "SELECT mention, parcours FROM inscrits_l1 WHERE numero_bacc='TEST-L1-001'")
    verifier("bonne filière en base officielle", ligne == "Informatique|Informatique générale", ligne)
    codes = sql("gestion_inscriptions", "SELECT string_agg(code_piece, ',' ORDER BY code_piece) FROM pieces_inscrits WHERE numero_inscription='UAO0001-2027L1'")
    verifier("pièce inutile non copiée", codes == "BACCALAUREAT,CIN,PHOTOS,QUITTANCE", codes)
    code_autre = next(k for k in clefs if k.startswith("Physique"))
    html = c.espace(code_autre, "suivi")
    verifier("autre filière verrouillée", "Verrouillée" in html)

    # Une admise + une non admise, puis disparition à la 2e connexion
    c2 = Client()
    html = c2.connexion("TEST-L1-002", "L1")
    verifier("filière admise ouverte automatiquement", "Suivi de mon dossier" in html)
    verifier("non admise visible à la 1re connexion", "Non admis(e)" in html)
    verifier("nom du dossier prérempli", "RAZAFY" in html)
    cle_phys = next(k for k in c2.froncles(html) if k.startswith("Physique"))
    c2.post(RACINE + "/deconnexion", {})
    html = c2.connexion("TEST-L1-002", "L1")
    verifier("non admise absente à la 2e connexion", "Non admis(e)" not in html)

    html = c2.espace("Chimie|Chimie analytique", "suivi")
    verifier("filière non autorisée refusée", "ne vous est pas autorisée" in html)
    html = c2.espace(cle_phys, "informations")
    verifier("adresse et téléphone non renseignés", html.count("Non renseigné") >= 2)
    verifier("sexe F normalisé en Féminin", "Féminin" in html)
    c2.post(ESPACE + "/informations", {"action": "corriger", "filiere": cle_phys,
            "champ": "adresse", "valeur": "Lot 99 Antananarivo", "motif": "adresse exacte"})
    c2.post(ESPACE + "/informations", {"action": "corriger", "filiere": cle_phys,
            "champ": "telephone", "valeur": "034 00 000 02", "motif": "numéro exact"})
    html = c2.espace(cle_phys, "informations")
    verifier("corrections enregistrées", "Lot 99 Antananarivo" in html and "034 00 000 02" in html)
    n = sql("inscriptions_temp", "SELECT count(*) FROM temp_corrections")
    verifier("corrections journalisées", n == "2", n)

    # Mineur : CIN et acte exigés ; correction de la date
    c3 = Client()
    html = c3.connexion("TEST-L1-003", "L1")
    cle_chimie = next(k for k in c3.froncles(html) if k.startswith("Chimie"))
    html = c3.espace(cle_chimie, "pieces")
    verifier("mineur avec CIN : CIN et acte exigés",
             c.obligatoire(html, "CIN") and c.obligatoire(html, "Acte de naissance"))
    c3.post(ESPACE + "/informations", {"action": "corriger", "filiere": cle_chimie,
            "champ": "date_naissance", "valeur": "2005-05-12", "motif": "date exacte"})
    html = c3.espace(cle_chimie, "pieces")
    verifier("correction de date recalcule les pièces",
             c.obligatoire(html, "CIN") and not c.obligatoire(html, "Acte de naissance"))

    # Reprise après fermeture, M1, CSRF
    c4 = Client()
    c4.connexion("TEST-L1-002", "L1")
    c4.post(RACINE + "/deconnexion", {})
    html = c4.connexion("TEST-L1-002", "L1")
    verifier("reprise des données", "RAZAFY" in html)
    c5 = Client()
    html = c5.connexion("TEST-M1-001", "M1")
    cle_m1 = next(k for k in c5.froncles(html) if k.startswith("Chimie"))
    html = c5.espace(cle_m1, "informations")
    verifier("M1 : rubrique licence", "Diplôme de licence" in html and "Licence en Chimie" in html)
    html = c5.espace(cle_m1, "pieces")
    verifier("M1 : pièce de licence", "Diplôme ou attestation de licence" in html)
    c6 = Client()
    c6.get(CONNEXION)
    requete = urllib.request.Request(CONNEXION, data=urllib.parse.urlencode({
        "niveau": "L1", "numeroBacc": "TEST-L1-001"}).encode(),
        headers={"Content-Type": "application/x-www-form-urlencoded"})
    c6.opener.open(requete)
    verifier("POST sans CSRF ignoré", "Accéder à mon espace" in c6.get(CONNEXION))

    print("\n%d PASS, %d FAIL" % (len(reussis), len(echoues)))
    if echoues:
        print("Échecs : " + ", ".join(echoues))
        raise SystemExit(1)


if __name__ == "__main__":
    main()
