package com.zq.meeting.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CheckInCodeGeneratorTest {

    @Test
    @DisplayName("测试签到码格式：6位数字")
    void testCodeFormat() {
        String code = CheckInCodeGenerator.generate();
        assertNotNull(code);
        assertEquals(6, code.length());
        assertTrue(code.matches("\\d{6}"));
    }

    @RepeatedTest(10)
    @DisplayName("测试签到码随机性")
    void testCodeRandomness() {
        String code1 = CheckInCodeGenerator.generate();
        String code2 = CheckInCodeGenerator.generate();
        assertTrue(code1.matches("\\d{6}"));
        assertTrue(code2.matches("\\d{6}"));
    }

    @Test
    @DisplayName("测试签到码唯一性 - 大量生成测试")
    void testCodeUniqueness() {
        Set<String> codes = new HashSet<>();
        int testCount = 10000;

        for (int i = 0; i < testCount; i++) {
            String code = CheckInCodeGenerator.generate();
            codes.add(code);
        }

        assertTrue(codes.size() >= testCount * 0.9, "签到码应具有足够的随机性");
    }

    @Test
    @DisplayName("测试带种子的签到码生成")
    void testGenerateWithSeed() {
        long seed1 = 12345L;
        long seed2 = 54321L;

        String code1Seed1 = CheckInCodeGenerator.generate(seed1);
        String code2Seed1 = CheckInCodeGenerator.generate(seed1);
        String code1Seed2 = CheckInCodeGenerator.generate(seed2);

        assertEquals(code1Seed1, code2Seed1, "相同种子应生成相同的签到码");
        assertNotEquals(code1Seed1, code1Seed2, "不同种子应生成不同的签到码");
        assertTrue(code1Seed1.matches("\\d{6}"));
    }

    @Test
    @DisplayName("测试签到码有效性验证")
    void testIsValid() {
        assertTrue(CheckInCodeGenerator.isValid("123456"));
        assertTrue(CheckInCodeGenerator.isValid("000000"));
        assertTrue(CheckInCodeGenerator.isValid("999999"));

        assertFalse(CheckInCodeGenerator.isValid(null));
        assertFalse(CheckInCodeGenerator.isValid(""));
        assertFalse(CheckInCodeGenerator.isValid("12345"));
        assertFalse(CheckInCodeGenerator.isValid("1234567"));
        assertFalse(CheckInCodeGenerator.isValid("12345a"));
        assertFalse(CheckInCodeGenerator.isValid("abcdef"));
        assertFalse(CheckInCodeGenerator.isValid(" 12345"));
    }

    @Test
    @DisplayName("测试签到码可能值范围")
    void testCodeRange() {
        for (int i = 0; i < 100; i++) {
            String code = CheckInCodeGenerator.generate();
            int value = Integer.parseInt(code);
            assertTrue(value >= 0);
            assertTrue(value <= 999999);
        }
    }
}
