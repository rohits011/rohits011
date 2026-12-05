package com.careerforge.shared.crypto;

import com.careerforge.shared.config.CareerForgeProperties;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

/**
 * AES-256-GCM encryption for secrets at rest (BYOK API keys). Output layout: version(1) | iv(12) | ciphertext+tag.
 * The key comes from configuration (a mounted secret), never from the database.
 */
@Component
public class SecretCipher {
    private static final byte VERSION = 1;
    private static final int IV_LEN = 12;
    private final SecretKeySpec key;
    private final SecureRandom random = new SecureRandom();

    public SecretCipher(CareerForgeProperties props) {
        String b64 = props.crypto() == null ? null : props.crypto().keyEncryptionKey();
        this.key = b64 == null || b64.isBlank() ? null : toKey(b64);
    }

    private static SecretKeySpec toKey(String b64) {
        byte[] raw = Base64.getDecoder().decode(b64.trim());
        if (raw.length != 32) throw new IllegalStateException("careerforge.crypto.key-encryption-key must be 32 bytes (base64)");
        return new SecretKeySpec(raw, "AES");
    }

    public boolean isConfigured() {
        return key != null;
    }

    public byte[] encrypt(String plaintext, String associatedData) {
        requireKey();
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            c.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            byte[] ct = c.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return ByteBuffer.allocate(1 + IV_LEN + ct.length).put(VERSION).put(iv).put(ct).array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    public String decrypt(byte[] blob, String associatedData) {
        requireKey();
        try {
            ByteBuffer buf = ByteBuffer.wrap(blob);
            if (buf.get() != VERSION) throw new IllegalStateException("Unknown ciphertext version");
            byte[] iv = new byte[IV_LEN];
            buf.get(iv);
            byte[] ct = new byte[buf.remaining()];
            buf.get(ct);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            c.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
            return new String(c.doFinal(ct), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    private void requireKey() {
        if (key == null) throw new IllegalStateException("Secret encryption key is not configured");
    }
}
