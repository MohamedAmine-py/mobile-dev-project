/*
 * Projet : GarageManager
 * Fichier : PasswordUtil.java
 * Description : Hachage des mots de passe : le mot de passe en clair n'est jamais enregistré.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.util.Base64;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERATIONS = 20000;
    private static final int KEY_LENGTH = 160;

    // Retourne "sel:hash". Le sel aléatoire rend chaque hash différent.
    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return encode(salt) + ":" + encode(compute(password, salt));
    }

    // Refait le calcul avec le même sel et compare les deux résultats
    public static boolean check(String password, String saved) {
        if (saved == null || !saved.contains(":")) {
            return false;
        }
        String[] values = saved.split(":");
        byte[] salt = Base64.decode(values[0], Base64.NO_WRAP);
        byte[] expected = Base64.decode(values[1], Base64.NO_WRAP);
        return MessageDigest.isEqual(expected, compute(password, salt));
    }

    private static byte[] compute(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String encode(byte[] data) {
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }
}
