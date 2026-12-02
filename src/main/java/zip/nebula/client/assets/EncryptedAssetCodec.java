package zip.nebula.client.assets;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import kotlin.io.CloseableKt;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

final class EncryptedAssetCodec {
    static final EncryptedAssetCodec INSTANCE = new EncryptedAssetCodec();
    private static final byte[] ENVELOPE_MAGIC = new byte[]{78, 65, 83, 49};
    private static final int KEY_LENGTH = 32;
    private static final int HEADER_LENGTH = 16;
    private static final int GCM_TAG_LENGTH = 16;
    private static final int GCM_TAG_BITS = 128;

    private EncryptedAssetCodec() {
    }

    byte[] decryptCachedAsset(Path path, byte[] keyBytes, byte[] contextBytes) {
        try {
            if (keyBytes.length != KEY_LENGTH) {
                throw new IllegalArgumentException("Invalid asset key");
            }
            long totalSize = Files.size(path);
            if (totalSize < (long) (HEADER_LENGTH + GCM_TAG_LENGTH)) {
                throw new IllegalArgumentException("Invalid asset envelope");
            }

            Closeable streamCloseable = Files.newInputStream(path);
            Throwable readErr = null;
            try {
                InputStream inputStream = (InputStream) streamCloseable;
                byte[] header = inputStream.readNBytes(HEADER_LENGTH);
                Cipher cipher = this.initDecryptCipher(header, keyBytes, contextBytes);
                byte[] ciphertext = new byte[Math.toIntExact(totalSize - (long) HEADER_LENGTH)];
                if (inputStream.readNBytes(ciphertext, 0, ciphertext.length) != ciphertext.length
                    || inputStream.read() != -1) {
                    throw new IllegalArgumentException("Asset changed while reading");
                }
                return decryptPayloadBuffer(cipher, ciphertext);
            } catch (Throwable t) {
                readErr = t;
                throw t;
            } finally {
                CloseableKt.closeFinally(streamCloseable, readErr);
            }
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private static byte[] decryptPayloadBuffer(Cipher cipher, byte[] ciphertext) throws Exception {
        byte[] plaintext = new byte[ciphertext.length - GCM_TAG_LENGTH];
        try {
            int written = cipher.doFinal(ciphertext, 0, ciphertext.length, plaintext, 0);
            if (written != plaintext.length) {
                throw new IllegalStateException("Invalid asset length");
            }
            return plaintext;
        } catch (Throwable t) {
            KotlinStdlib.fillBytes(plaintext, (byte) 0, 0, 0, 6);
            throw t;
        }
    }

    Cipher initDecryptCipher(byte[] header, byte[] keyBytes, byte[] contextBytes) {
        try {
            if (keyBytes.length != KEY_LENGTH) {
                throw new IllegalArgumentException("Invalid asset key");
            }
            if (!hasValidEnvelopeHeader(header)) {
                throw new IllegalArgumentException("Invalid asset envelope");
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                Cipher.DECRYPT_MODE,
                new SecretKeySpec(keyBytes, "AES"),
                new GCMParameterSpec(GCM_TAG_BITS, header, ENVELOPE_MAGIC.length, HEADER_LENGTH - ENVELOPE_MAGIC.length)
            );
            cipher.updateAAD(contextBytes);
            return cipher;
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private static boolean hasValidEnvelopeHeader(byte[] header) {
        if (header.length != HEADER_LENGTH) {
            return false;
        }
        for (int i = 0; i < ENVELOPE_MAGIC.length; i++) {
            if (header[i] != ENVELOPE_MAGIC[i]) {
                return false;
            }
        }
        return true;
    }

    static final class StreamingDecryptor implements Closeable {
        private final Cipher cipher;
        private long bytesProcessed;
        private final WipingByteArrayOutputStream buffer;

        StreamingDecryptor(byte[] header, byte[] keyBytes, byte[] contextBytes) {
            this.cipher = EncryptedAssetCodec.INSTANCE.initDecryptCipher(header, keyBytes, contextBytes);
            this.buffer = new WipingByteArrayOutputStream();
        }

        void updateChunk(byte[] chunk, int length) {
            try {
                this.bytesProcessed += (long) length;
                if (this.bytesProcessed > (long) Integer.MAX_VALUE) {
                    throw new IllegalArgumentException("Asset is too large");
                }
                byte[] decryptedChunk = this.cipher.update(chunk, 0, length);
                if (decryptedChunk != null) {
                    try {
                        this.buffer.write(decryptedChunk);
                    } finally {
                        KotlinStdlib.fillBytes(decryptedChunk, (byte) 0, 0, 0, 6);
                    }
                }
            } catch (Throwable sneaky) {
                throw KotlinResultUtils.sneakyThrow(sneaky);
            }
        }

        byte[] finishDecryption() {
            try {
                if (this.bytesProcessed < (long) HEADER_LENGTH) {
                    throw new IllegalArgumentException("Truncated asset");
                }
                byte[] tail = this.cipher.doFinal();
                if (this.buffer.size() == 0) {
                    return tail;
                }
                try {
                    this.buffer.write(tail);
                    return this.buffer.toByteArray();
                } finally {
                    KotlinStdlib.fillBytes(tail, (byte) 0, 0, 0, 6);
                }
            } catch (Throwable sneaky) {
                throw KotlinResultUtils.sneakyThrow(sneaky);
            }
        }

        @Override
        public void close() {
            this.buffer.close();
        }

        private static final class WipingByteArrayOutputStream extends ByteArrayOutputStream {
            WipingByteArrayOutputStream() {
                super(0);
            }

            @Override
            public void close() {
                KotlinStdlib.fillBytes(this.buf, (byte) 0, 0, 0, 6);
                this.reset();
            }
        }
    }
}
