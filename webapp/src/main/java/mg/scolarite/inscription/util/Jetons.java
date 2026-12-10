package mg.scolarite.inscription.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class Jetons {
    private Jetons() {}

    private static final SecureRandom HASARD = new SecureRandom();

    public static String nouveau() {
        byte[] octets = new byte[24];
        HASARD.nextBytes(octets);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }

    public static boolean valide(String attendu, String recu) {
        return attendu != null && recu != null && MessageDigest.isEqual(
            attendu.getBytes(StandardCharsets.UTF_8), recu.getBytes(StandardCharsets.UTF_8));
    }
}
