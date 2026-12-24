package com.blackclient.utilities;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-1 verification helper used by the launcher when validating downloaded Mojang artifacts.
 */
public final class HashUtil {
    private HashUtil() {
    }

    public static String sha1Hex(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            try (InputStream in = Files.newInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    digest.update(buffer, 0, read);
                }
            }
            byte[] hash = digest.digest();
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 algorithm unavailable", e);
        }
    }

    public static boolean matchesSha1(Path file, String expectedSha1) {
        if (expectedSha1 == null || expectedSha1.isBlank() || !Files.exists(file)) {
            return false;
        }
        try {
            return expectedSha1.equalsIgnoreCase(sha1Hex(file));
        } catch (IOException e) {
            return false;
        }
    }
}
