package mg.scolarite.inscription.util;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.modele.Champ;

public final class Validateurs {
    private Validateurs() {}

    public static boolean manquant(Champ c, String brute) {
        if (!c.isRequis()) return false;
        if (brute == null || brute.trim().isEmpty()) return true;
        try {
            normaliser(c, brute);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static Object normaliser(Champ c, String brute) {
        String v = brute == null ? "" : brute.trim();
        for (int i = 0; i < v.length(); i++) {
            if (v.charAt(i) < 32)
                throw new IllegalArgumentException("Caractères non autorisés dans « " + c.getLabel() + " ».");
        }
        if (v.isEmpty()) {
            if (c.isRequis()) throw new IllegalArgumentException("« " + c.getLabel() + " » est obligatoire.");
            return null;
        }
        switch (c.getType()) {
            case "DATE":
                try {
                    LocalDate d = LocalDate.parse(v);
                    if (d.isAfter(LocalDate.now()) || d.getYear() < ReglesMetier.ANNEE_NAISSANCE_MIN)
                        throw new IllegalArgumentException("« " + c.getLabel() + " » n’est pas une date plausible.");
                    return java.sql.Date.valueOf(d);
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("« " + c.getLabel() + " » : date invalide.");
                }
            case "SEXE":
                if (v.equals("Masculin") || v.equals("Feminin")) return v;
                throw new IllegalArgumentException("Choisissez Masculin ou Féminin.");
            case "INT":
                try {
                    int n = Integer.parseInt(v);
                    if (n < ReglesMetier.ANNEE_MIN || n > ReglesMetier.ANNEE_MAX)
                        throw new IllegalArgumentException("« " + c.getLabel() + " » doit être entre "
                            + ReglesMetier.ANNEE_MIN + " et " + ReglesMetier.ANNEE_MAX + ".");
                    return n;
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("« " + c.getLabel() + " » doit être un nombre.");
                }
            case "EMAIL":
                if (!ReglesMetier.EMAIL.matcher(v).matches())
                    throw new IllegalArgumentException("Adresse électronique invalide.");
                break;
            case "TEL":
                if (!ReglesMetier.TEL.matcher(v).matches())
                    throw new IllegalArgumentException("Numéro de téléphone invalide.");
                break;
            default:
                break;
        }
        if (v.length() > c.getMax())
            throw new IllegalArgumentException("« " + c.getLabel() + " » est trop long (" + c.getMax() + " caractères maximum).");
        return v;
    }

    public static Object typee(Champ c, String s) {
        if (s == null || s.trim().isEmpty()) return null;
        if ("DATE".equals(c.getType())) return java.sql.Date.valueOf(LocalDate.parse(s));
        if ("INT".equals(c.getType())) return Integer.valueOf(s);
        return s;
    }

    public static String normaliserSexe(String s) {
        if (s == null) return null;
        String t = s.trim().toLowerCase();
        if (t.equals("masculin") || t.equals("m") || t.equals("homme")) return "Masculin";
        if (t.equals("feminin") || t.equals("féminin") || t.equals("f") || t.equals("femme")) return "Feminin";
        return s.trim();
    }

    public static String detecterMime(byte[] b) {
        if (b.length >= 4 && b[0] == 0x25 && b[1] == 0x50 && b[2] == 0x44 && b[3] == 0x46) return "application/pdf";
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47
            && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) return "image/png";
        return null;
    }

    public static String nomSur(String brut, String mime) {
        String n = brut == null ? "" : brut;
        n = n.substring(Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\')) + 1);
        n = n.replaceAll("\\.[^.]*$", "").replaceAll("[^A-Za-z0-9_-]", "_");
        if (n.length() > 100) n = n.substring(0, 100);
        if (n.isEmpty()) n = "piece";
        String ext = "application/pdf".equals(mime) ? ".pdf" : "image/png".equals(mime) ? ".png" : ".jpg";
        return n + ext;
    }

    public static void lier(PreparedStatement ps, int i, Object o) throws SQLException {
        if (o == null) ps.setNull(i, Types.NULL); else ps.setObject(i, o);
    }
}
