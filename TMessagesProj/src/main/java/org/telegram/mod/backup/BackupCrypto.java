package org.telegram.mod.backup;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** AES-256-GCM with a PBKDF2-HMAC-SHA256 key. Output: salt(16) | iv(12) | ciphertext and tag. */
public final class BackupCrypto {
    static final int ITERATIONS = 200_000;
    private static final int SALT = 16;
    private static final int IV = 12;

    private BackupCrypto() {
    }

    public static byte[] encrypt(String text, char[] password) throws GeneralSecurityException {
        byte[] salt = new byte[SALT];
        byte[] iv = new byte[IV];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        random.nextBytes(iv);
        byte[] body = cipher(Cipher.ENCRYPT_MODE, password, salt, iv).doFinal(text.getBytes(StandardCharsets.UTF_8));
        byte[] out = new byte[SALT + IV + body.length];
        System.arraycopy(salt, 0, out, 0, SALT);
        System.arraycopy(iv, 0, out, SALT, IV);
        System.arraycopy(body, 0, out, SALT + IV, body.length);
        return out;
    }

    /** Fails with an exception on a wrong password or any change to the data. */
    public static String decrypt(byte[] data, char[] password) throws GeneralSecurityException {
        if (data.length < SALT + IV + 16) throw new GeneralSecurityException("too short");
        Cipher cipher = cipher(Cipher.DECRYPT_MODE, password,
                Arrays.copyOfRange(data, 0, SALT), Arrays.copyOfRange(data, SALT, SALT + IV));
        return new String(cipher.doFinal(data, SALT + IV, data.length - SALT - IV), StandardCharsets.UTF_8);
    }

    private static Cipher cipher(int mode, char[] password, byte[] salt, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(pbkdf2(password, salt, ITERATIONS), "AES"), new GCMParameterSpec(128, iv));
        return cipher;
    }

    /** One 32-byte PBKDF2 block; written out because the platform factory needs Android 8. */
    static byte[] pbkdf2(char[] password, byte[] salt, int iterations) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(new String(password).getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        mac.update(salt);
        byte[] u = mac.doFinal(new byte[]{0, 0, 0, 1});
        byte[] result = u.clone();
        for (int i = 1; i < iterations; i++) {
            u = mac.doFinal(u);
            for (int j = 0; j < result.length; j++) result[j] ^= u[j];
        }
        return result;
    }
}
