package util;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2 hashing. Stored form: iterations:salt:hash */
public final class PasswordUtil {
    private static final int ITERATIONS = 120_000;

    public static String hash(char[] password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder b = Base64.getEncoder();
        return ITERATIONS + ":" + b.encodeToString(salt) + ":" + b.encodeToString(derive(password, salt, ITERATIONS));
    }

    public static boolean verify(char[] password, String stored) {
        String[] s = stored.split(":");
        Base64.Decoder d = Base64.getDecoder();
        return MessageDigest.isEqual(d.decode(s[2]), derive(password, d.decode(s[1]), Integer.parseInt(s[0])));
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(password, salt, iterations, 256)).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
