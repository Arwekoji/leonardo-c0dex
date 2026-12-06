package org.maven.network.client.access;

import org.maven.config.section.Network;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Криптографический модуль для преобразования сетевых пакетов (AES-256-GCM)
 */
public final class PacketCipher {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PacketCipher() {}// Утилитарный класс, экземпляры не создаются

    /**
     * Формирует безопасный публичный идентификатор токена (первые 16 hex-символов SHA-256).
     * Используется при рукопожатии, чтобы не передавать секретный токен в URL открытым текстом.
     */
    public static String getTokenId(String rawToken) {
        if (rawToken == null || rawToken.isBlank())
            throw new IllegalArgumentException("Токен не может быть пустым");

        byte[] hash = sha256(rawToken);
        return HexFormat.of().formatHex(hash, 0, 8); // Первые 8 байт = 16 символов
    }

    /**
     * Преобразует текстовый токен устройства в 256-битный ключ шифрования AES.
     */
    public static SecretKey deriveKey(String rawToken) {
        if (rawToken == null || rawToken.isBlank())
            throw new IllegalArgumentException("Токен не может быть пустым");

        byte[] keyBytes = sha256(rawToken); // SHA-256 всегда дает ровно 32 байта (256 бит)
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Шифрует строку JSON в формат Base64([12 байт IV][Шифротекст + GCM Tag]).
     */
    public static String encrypt(String plainText, SecretKey key) throws GeneralSecurityException {
        if (plainText == null || key == null)
            throw new IllegalArgumentException("Данные и ключ для шифрования обязательны");

        byte[] iv = new byte[Network.GCM_IV_LENGTH];
        SECURE_RANDOM.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(Network.CIPHER_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(Network.GCM_TAG_LENGTH_BITS, iv));

        byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Склеиваем IV и зашифрованные данные в один массив
        byte[] packetBytes = new byte[Network.GCM_IV_LENGTH + cipherText.length];
        System.arraycopy(iv, 0, packetBytes, 0, Network.GCM_IV_LENGTH);
        System.arraycopy(cipherText, 0, packetBytes, Network.GCM_IV_LENGTH, cipherText.length);

        return Base64.getEncoder().encodeToString(packetBytes);
    }

    /**
     * Расшифровывает строку Base64 обратно в чистый JSON.
     * Выбросит GeneralSecurityException, если ключ неверный или пакет был изменен по дороге.
     */
    public static String decrypt(String base64Payload, SecretKey key) throws GeneralSecurityException {
        if (base64Payload == null || base64Payload.isBlank() || key == null)
            throw new IllegalArgumentException("Шифротекст и ключ обязательны");

        byte[] packetBytes = Base64.getDecoder().decode(base64Payload);
        if (packetBytes.length <= Network.GCM_IV_LENGTH + (Network.GCM_TAG_LENGTH_BITS / 8))
            throw new GeneralSecurityException("Пакет поврежден или слишком короткий");

        byte[] iv = Arrays.copyOfRange(packetBytes, 0, Network.GCM_IV_LENGTH);
        byte[] cipherText = Arrays.copyOfRange(packetBytes, Network.GCM_IV_LENGTH, packetBytes.length);

        Cipher cipher = Cipher.getInstance(Network.CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(Network.GCM_TAG_LENGTH_BITS, iv));

        byte[] plainBytes = cipher.doFinal(cipherText);
        return new String(plainBytes, StandardCharsets.UTF_8);
    }

    private static byte[] sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 не поддерживается текущей JVM", e);
        }
    }
}
