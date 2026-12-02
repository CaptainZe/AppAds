package com.igg.common.core.utils;

import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
public class PasswordGeneratorUtil {

    private static final String LOWER_CASE_CHARS = "abcdefghijklmnopqrstuvwxyz";
//    private static final String UPPER_CASE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
//    private static final String SPECIAL_CHARS = "~!@#$%^&*()_-+={}|:\"<>?[]\\;',./";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALLOWED_CHARACTERS = "abcdefghijklmnopqrstuvwxyz0123456789";
    public static void main(String[] args) {
        String randomString = generateRandomString(6);
        log.info("Generated String: " + randomString);
    }

    public static String generateRandomString(int length) {
        StringBuilder stringBuilder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = RANDOM.nextInt(ALLOWED_CHARACTERS.length());
            char randomChar = ALLOWED_CHARACTERS.charAt(randomIndex);
            stringBuilder.append(randomChar);
        }
        return stringBuilder.toString();
    }
    public static String generatePassword() {
        // 初始化各个字符集的选取次数
        List<Character> passwordChars = new ArrayList<>();

//        passwordChars.add(randomChar(UPPER_CASE_CHARS)); // 至少1个大写字母
        for (int i = 0; i < 4; i++) {
            passwordChars.add(randomChar(LOWER_CASE_CHARS)); // 4个小写字母
        }
//        passwordChars.add(randomChar(SPECIAL_CHARS)); // 至少1个特殊字符
        for (int i = 0; i < 2; i++) {
            passwordChars.add(randomChar(NUMBERS)); // 2个数字
        }

        // 剩余位置随机选取字符类型填充，由于规则已满足8位，此步可省略
        // 这里直接打乱已经满足条件的字符顺序
        Collections.shuffle(passwordChars, RANDOM);

        StringBuilder passwordBuilder = new StringBuilder(passwordChars.size());
        for (Character ch : passwordChars) {
            passwordBuilder.append(ch);
        }

        return passwordBuilder.toString();
    }

    private static char randomChar(String charSet) {
        int index = RANDOM.nextInt(charSet.length());
        return charSet.charAt(index);
    }
}
