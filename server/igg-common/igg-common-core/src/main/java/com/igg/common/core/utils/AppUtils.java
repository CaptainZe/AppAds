package com.igg.common.core.utils;

import org.apache.commons.lang3.RandomUtils;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.util.Random;

public class AppUtils {
    /**
     * 生成appId
     */
    public static String generateAppId(long id) {
        DecimalFormat decimalFormat = new DecimalFormat("00000000");
        // 该范围数字再加上8位后的10进制数, 转16进制保证16位长度, 且从1xxxx-fxxxx不等
        Long prefixValue = RandomUtils.nextLong(11529215046L, 184467440737L);
        String resultValue = prefixValue + decimalFormat.format(id);
        return new BigInteger(resultValue, 10).toString(16);
    }

    /**
     * 生成serviceKey
     */
    public static String generateRandomAppSecret() {
        StringBuilder secret = new StringBuilder();
        for (int i = 0; i < 32; i++) {
            secret.append(Long.toHexString(RandomUtils.nextLong(1, 16)));
        }
        return secret.toString();
    }

    /**
     * 生成随机字符串
     */
    public static String getRandomString(int length){
        String str="abcdefghijklmnopqrstuvwxyz*@_ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i=0;i<length;i++) {
            int number=random.nextInt(65);
            sb.append(str.charAt(number));
        }
        return sb.toString();
    }
}