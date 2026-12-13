package org.telegram.mod.backup;

import java.security.GeneralSecurityException;

public final class BackupCryptoTest {
    private static boolean fails(byte[] data, String password) {
        try {
            BackupCrypto.decrypt(data, password.toCharArray());
            return false;
        } catch (GeneralSecurityException e) {
            return true;
        }
    }

    private static String hex(byte[] data) {
        StringBuilder out = new StringBuilder();
        for (byte b : data) out.append(String.format("%02x", b & 0xff));
        return out.toString();
    }

    public static void main(String[] args) throws Exception {
        // Published PBKDF2-HMAC-SHA256 vector: "password", "salt", 2 iterations.
        if (!hex(BackupCrypto.pbkdf2("password".toCharArray(), "salt".getBytes(), 2))
                .equals("ae4d0c95af6b46d32d0adff928f06dd02a303f8ef3c251dfd6e2d85a95474c43")) throw new AssertionError("pbkdf2");
        byte[] data = BackupCrypto.encrypt("секрет\n", "password1".toCharArray());
        if (!BackupCrypto.decrypt(data, "password1".toCharArray()).equals("секрет\n")) throw new AssertionError("round trip");
        if (!fails(data, "password2")) throw new AssertionError("wrong password accepted");
        data[data.length - 1] ^= 1;
        if (!fails(data, "password1")) throw new AssertionError("tampering accepted");
        System.out.println("OK: backup crypto");
    }
}
