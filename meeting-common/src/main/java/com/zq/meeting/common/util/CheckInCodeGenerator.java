package com.zq.meeting.common.util;

import java.util.Random;

public class CheckInCodeGenerator {

    private static final int CODE_LENGTH = 6;
    private static final Random RANDOM = new Random();

    private CheckInCodeGenerator() {
    }

    public static String generate() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    public static String generate(long seed) {
        Random seededRandom = new Random(seed);
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(seededRandom.nextInt(10));
        }
        return sb.toString();
    }

    public static boolean isValid(String code) {
        if (code == null || code.length() != CODE_LENGTH) {
            return false;
        }
        return code.matches("\\d{" + CODE_LENGTH + "}");
    }
}
