package com.qixing.hud.phone;

/** Run with a plain JDK to check TTS WAV parsing and corrupt input handling. */
public final class WavTest {
    private static void put16(byte[] b, int at, int value) {
        b[at] = (byte) value;
        b[at + 1] = (byte) (value >> 8);
    }

    private static void put32(byte[] b, int at, int value) {
        put16(b, at, value);
        put16(b, at + 2, value >> 16);
    }

    private static byte[] sample() {
        byte[] b = new byte[46];
        System.arraycopy("RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, b, 0, 4);
        System.arraycopy("WAVEfmt ".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, b, 8, 8);
        put32(b, 16, 16);
        put16(b, 20, 1);
        put16(b, 22, 1);
        put32(b, 24, 24000);
        put16(b, 34, 16);
        System.arraycopy("data".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, b, 36, 4);
        put32(b, 40, 2);
        put16(b, 44, 1234);
        return b;
    }

    public static void main(String[] args) {
        byte[] b = sample();
        Wav.Pcm pcm = Wav.parse(b);
        if (pcm == null || pcm.rate != 24000 || pcm.data.length != 2
                || (pcm.data[0] & 255) != (1234 & 255)) throw new AssertionError("valid WAV");
        b[8] = 'X';
        if (Wav.parse(b) != null) throw new AssertionError("non-WAVE RIFF");
        b = sample();
        put32(b, 16, 4);
        if (Wav.parse(b) != null) throw new AssertionError("short format chunk");
        b = sample();
        put32(b, 40, Integer.MAX_VALUE);
        if (Wav.parse(b) != null) throw new AssertionError("oversized data chunk");
        System.out.println("WavTest OK");
    }
}
