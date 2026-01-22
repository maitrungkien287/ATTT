package ATTT;

import java.nio.charset.StandardCharsets;

/**
 * Custom MD5 implementation (RFC 1321 style)
 * - NO use of java.security.MessageDigest
 * - Supports incremental update()
 * - digest() returns 16 bytes
 * - hexdigest() returns 32 hex chars
 */
public final class MD5 {
    private final byte[] buffer = new byte[64];
    private int bufferLen = 0;
    private long totalLenBytes = 0;

    private int A, B, C, D;

    // Shift amounts (s)
    private static final int[] S = new int[] {
            // Round 1
            7,12,17,22, 7,12,17,22, 7,12,17,22, 7,12,17,22,
            // Round 2
            5, 9,14,20, 5, 9,14,20, 5, 9,14,20, 5, 9,14,20,
            // Round 3
            4,11,16,23, 4,11,16,23, 4,11,16,23, 4,11,16,23,
            // Round 4
            6,10,15,21, 6,10,15,21, 6,10,15,21, 6,10,15,21
    };

    // K[i] = floor(2^32 * abs(sin(i+1)))
    private static final int[] K = new int[64];
    static {
        for (int i = 0; i < 64; i++) {
            double v = Math.abs(Math.sin(i + 1.0));
            long w = (long) Math.floor(v * 4294967296.0); // 2^32
            K[i] = (int) w;
        }
    }

    public MD5() { reset(); }

    public void reset() {
        A = 0x67452301;
        B = 0xefcdab89;
        C = 0x98badcfe;
        D = 0x10325476;
        bufferLen = 0;
        totalLenBytes = 0;
    }

    public void update(byte[] input, int off, int len) {
        if (input == null) throw new IllegalArgumentException("input is null");
        if (off < 0 || len < 0 || off + len > input.length) throw new IllegalArgumentException("bad off/len");

        totalLenBytes += len;

        int i = off;
        int remaining = len;
        while (remaining > 0) {
            int toCopy = Math.min(remaining, 64 - bufferLen);
            System.arraycopy(input, i, buffer, bufferLen, toCopy);
            bufferLen += toCopy;
            i += toCopy;
            remaining -= toCopy;

            if (bufferLen == 64) {
                processBlock(buffer, 0);
                bufferLen = 0;
            }
        }
    }

    public void update(byte[] input) {
        update(input, 0, input.length);
    }

    public byte[] digest() {
        MD5 copy = this.copy();

        long bitLen = copy.totalLenBytes * 8L;

        // padding: 0x80 then 0x00 until length ≡ 56 (mod 64)
        int padLen = (copy.bufferLen < 56) ? (56 - copy.bufferLen) : (56 + 64 - copy.bufferLen);
        byte[] pad = new byte[padLen];
        pad[0] = (byte) 0x80;
        copy.update(pad);

        // append original length in bits, 64-bit little-endian
        byte[] lenBytes = new byte[8];
        for (int i = 0; i < 8; i++) {
            lenBytes[i] = (byte) (bitLen >>> (8 * i));
        }
        copy.update(lenBytes);

        // output A,B,C,D little-endian
        byte[] out = new byte[16];
        encodeLE(copy.A, out, 0);
        encodeLE(copy.B, out, 4);
        encodeLE(copy.C, out, 8);
        encodeLE(copy.D, out, 12);
        return out;
    }

    public String hexdigest() {
        byte[] d = digest();
        StringBuilder sb = new StringBuilder(32);
        for (byte b : d) sb.append(String.format("%02x", b & 0xff));
        return sb.toString();
    }

    private MD5 copy() {
        MD5 c = new MD5();
        c.A = this.A; c.B = this.B; c.C = this.C; c.D = this.D;
        c.bufferLen = this.bufferLen;
        c.totalLenBytes = this.totalLenBytes;
        System.arraycopy(this.buffer, 0, c.buffer, 0, this.bufferLen);
        return c;
    }

    private void processBlock(byte[] block, int off) {
        int[] X = new int[16];
        for (int i = 0; i < 16; i++) {
            int j = off + i * 4;
            X[i] = ((block[j] & 0xff)) |
                   ((block[j + 1] & 0xff) << 8) |
                   ((block[j + 2] & 0xff) << 16) |
                   ((block[j + 3] & 0xff) << 24);
        }

        int a = A, b = B, c = C, d = D;

        for (int i = 0; i < 64; i++) {
            int f, g;

            if (i < 16) {
                f = F(b, c, d);
                g = i;
            } else if (i < 32) {
                f = G(b, c, d);
                g = (5 * i + 1) % 16;
            } else if (i < 48) {
                f = H(b, c, d);
                g = (3 * i + 5) % 16;
            } else {
                f = I(b, c, d);
                g = (7 * i) % 16;
            }

            int tmp = d;
            d = c;
            c = b;

            int sum = a + f + K[i] + X[g];
            b = b + Integer.rotateLeft(sum, S[i]);

            a = tmp;
        }

        A += a;
        B += b;
        C += c;
        D += d;
    }

    private static int F(int x, int y, int z) { return (x & y) | (~x & z); }
    private static int G(int x, int y, int z) { return (x & z) | (y & ~z); }
    private static int H(int x, int y, int z) { return x ^ y ^ z; }
    private static int I(int x, int y, int z) { return y ^ (x | ~z); }

    private static void encodeLE(int v, byte[] out, int off) {
        out[off]     = (byte) (v);
        out[off + 1] = (byte) (v >>> 8);
        out[off + 2] = (byte) (v >>> 16);
        out[off + 3] = (byte) (v >>> 24);
    }

    // Tiện test nhanh (không bắt buộc)
    public static boolean selfTest() {
        MD5 m1 = new MD5();
        m1.update("".getBytes(StandardCharsets.UTF_8));
        String h1 = m1.hexdigest();
        if (!h1.equals("d41d8cd98f00b204e9800998ecf8427e")) return false;

        MD5 m2 = new MD5();
        m2.update("abc".getBytes(StandardCharsets.UTF_8));
        String h2 = m2.hexdigest();
        return h2.equals("900150983cd24fb0d6963f7d28e17f72");
    }
}

