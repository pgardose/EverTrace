package com.clothingstore.inventory.util;

import java.security.SecureRandom;

/**
 * One-time account recovery codes.
 * <p>
 * A code is shown to the owner once -- at setup, and whenever they create a new
 * one -- and only a PBKDF2 hash of it is ever stored (see {@code AuthService}),
 * so a lost code can never be read back out of the database; it can only be
 * replaced.
 * <p>
 * Display format is four groups of four characters, e.g. {@code K7Q2-M4XP-9BTR-WD3F}.
 * The alphabet is Crockford base32 ({@code 0-9 A-Z} without I, L, O and U), so
 * 16 symbols carry 16 &times; 5 = 80 bits of entropy -- far beyond anything that
 * could be guessed, while staying short enough to write on a sticky note.
 * {@link #normalize} folds the easy-to-confuse look-alikes back in (O&rarr;0,
 * I and L&rarr;1) and ignores case and separators, so the owner can type the
 * code back without fussing over "was that a zero or an oh".
 */
public final class RecoveryCode {

    /** Crockford base32: digits and uppercase letters minus I, L, O, U. */
    private static final char[] ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();
    private static final int GROUPS = 4;
    private static final int GROUP_SIZE = 4;
    private static final SecureRandom RANDOM = new SecureRandom();

    private RecoveryCode() {}

    /** A fresh random code in display form, e.g. {@code K7Q2-M4XP-9BTR-WD3F}. */
    public static String generate() {
        char[] raw = new char[GROUPS * GROUP_SIZE];
        for (int i = 0; i < raw.length; i++) {
            raw[i] = ALPHABET[RANDOM.nextInt(ALPHABET.length)];
        }
        return format(new String(raw));
    }

    /** Groups a dash-free code for display: {@code ABCDEFGH} &rarr; {@code ABCD-EFGH}. */
    public static String format(String raw) {
        String clean = raw == null ? "" : raw.replaceAll("[^0-9A-Za-z]", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clean.length(); i++) {
            if (i > 0 && i % GROUP_SIZE == 0) sb.append('-');
            sb.append(Character.toUpperCase(clean.charAt(i)));
        }
        return sb.toString();
    }

    /**
     * Canonical form used for hashing and comparison: upper-case, no separators,
     * and look-alike characters folded (O&rarr;0, I and L&rarr;1, U&rarr;V).
     * Any character that isn't a digit or letter is dropped. Returns an empty
     * string when the input has no usable characters.
     */
    public static String normalize(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            char u = Character.toUpperCase(c);
            switch (u) {
                case 'O' -> sb.append('0');
                case 'I', 'L' -> sb.append('1');
                case 'U' -> sb.append('V');
                default -> {
                    if ((u >= '0' && u <= '9') || (u >= 'A' && u <= 'Z')) sb.append(u);
                }
            }
        }
        return sb.toString();
    }
}
