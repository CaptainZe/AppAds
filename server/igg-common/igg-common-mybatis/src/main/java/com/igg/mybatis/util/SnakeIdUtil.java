package com.igg.mybatis.util;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;

public class SnakeIdUtil {

    private static IdentifierGenerator idGenerator;

    public static void setIdGenerator(IdentifierGenerator idGenerator) {
        SnakeIdUtil.idGenerator = idGenerator;
    }

    public static Long getId() {
        return idGenerator.nextId(null).longValue();
    }

    public static String getIdStr() {
        return idGenerator.nextId(null).toString();
    }
}
