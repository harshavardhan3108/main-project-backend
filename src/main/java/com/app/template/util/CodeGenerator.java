package com.app.template.util;

import java.security.SecureRandom;

public final class CodeGenerator {

    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final char[] LOWER_ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodeGenerator() {}

    public static String qrToken(String tableNumber) {
        String prefix = tableNumber == null ? "tbl" : tableNumber.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (prefix.isBlank()) prefix = "tbl";
        return prefix + "-" + randomChars(LOWER_ALPHABET, 8);
    }

    public static String sessionCode() {
        return "SES-" + randomChars(ALPHABET, 6);
    }

    public static String orderNumber() {
        return "ORD-" + randomChars(ALPHABET, 6);
    }

    private static String randomChars(char[] charset, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(charset[RANDOM.nextInt(charset.length)]);
        }
        return sb.toString();
    }
}
