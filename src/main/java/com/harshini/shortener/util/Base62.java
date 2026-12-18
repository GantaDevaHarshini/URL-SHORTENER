package com.harshini.shortener.util;

/**
 * Base62 encoder/decoder (0-9, A-Z, a-z).
 *
 * Short codes are derived from the row's unique auto-increment ID, so two different
 * links can never produce the same code (collision-free by construction).
 * An offset of 62^5 is added to the ID so every code is at least 6 characters long.
 */
public final class Base62 {

    private static final String ALPHABET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = ALPHABET.length();

    /** 62^5 = 916,132,832 -> smallest number that needs 6 Base62 digits. */
    public static final long OFFSET = 916_132_832L;

    private Base62() {}

    public static String encode(long number) {
        if (number < 0) throw new IllegalArgumentException("number must be >= 0");
        if (number == 0) return String.valueOf(ALPHABET.charAt(0));
        StringBuilder sb = new StringBuilder();
        while (number > 0) {
            sb.append(ALPHABET.charAt((int) (number % BASE)));
            number /= BASE;
        }
        return sb.reverse().toString();
    }

    public static long decode(String code) {
        long result = 0;
        for (char c : code.toCharArray()) {
            int idx = ALPHABET.indexOf(c);
            if (idx < 0) throw new IllegalArgumentException("Invalid Base62 character: " + c);
            result = result * BASE + idx;
        }
        return result;
    }

    /** ID -> 6+ character short code. */
    public static String fromId(long id) {
        return encode(id + OFFSET);
    }

    /** Short code -> ID. */
    public static long toId(String code) {
        return decode(code) - OFFSET;
    }
}
