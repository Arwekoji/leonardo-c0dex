/**
 * Криптографический модуль клиента (зеркало Java PacketCipher.java).
 * Использует SHA-256 для генерации публичного tokenId и AES-256-GCM для шифрования пакетов.
 */
const CoreCrypto = (() => {
    const encoder = new TextEncoder();
    const decoder = new TextDecoder();

    async function sha256Buffer(text) {
        return await crypto.subtle.digest('SHA-256', encoder.encode(text));
    }

    async function deriveAesKey(rawToken) {
        const keyMaterial = await sha256Buffer(rawToken);
        return await crypto.subtle.importKey(
            'raw',
            keyMaterial,
            { name: 'AES-GCM' },
            false,
            ['encrypt', 'decrypt']
        );
    }

    function arrayBufferToBase64(buffer) {
        const bytes = new Uint8Array(buffer);
        let binary = '';
        for (let i = 0; i < bytes.byteLength; i++) {
            binary += String.fromCharCode(bytes[i]);
        }
        return btoa(binary);
    }

    function base64ToUint8Array(base64) {
        const binary = atob(base64);
        const bytes = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
            bytes[i] = binary.charCodeAt(i);
        }
        return bytes;
    }

    return {
        /**
         * Вычисляет публичный 16-символьный ID токена для безопасной передачи в URL
         */
        async getTokenId(rawToken) {
            const hashBuffer = await sha256Buffer(rawToken);
            const hashArray = Array.from(new Uint8Array(hashBuffer));
            const hex = hashArray.map(b => b.toString(16).padStart(2, '0')).join('');
            return hex.substring(0, 16);
        },

        /**
         * Шифрует JSON-строку в формат Base64(IV [12 байт] + CipherText + GCM Tag)
         */
        async encrypt(plainText, rawToken) {
            const key = await deriveAesKey(rawToken);
            const iv = crypto.getRandomValues(new Uint8Array(12));
            const encrypted = await crypto.subtle.encrypt(
                { name: 'AES-GCM', iv: iv, tagLength: 128 },
                key,
                encoder.encode(plainText)
            );

            const combined = new Uint8Array(iv.byteLength + encrypted.byteLength);
            combined.set(iv, 0);
            combined.set(new Uint8Array(encrypted), iv.byteLength);
            return arrayBufferToBase64(combined.buffer);
        },

        /**
         * Расшифровывает входящий Base64-пакет от сервера
         */
        async decrypt(base64Payload, rawToken) {
            const key = await deriveAesKey(rawToken);
            const combined = base64ToUint8Array(base64Payload);
            const iv = combined.slice(0, 12);
            const cipherText = combined.slice(12);

            const decrypted = await crypto.subtle.decrypt(
                { name: 'AES-GCM', iv: iv, tagLength: 128 },
                key,
                cipherText
            );
            return decoder.decode(decrypted);
        }
    };
})();
