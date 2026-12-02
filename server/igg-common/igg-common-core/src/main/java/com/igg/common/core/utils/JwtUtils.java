package com.igg.common.core.utils;


import com.igg.common.core.domain.model.JwtInfo;
import io.jsonwebtoken.*;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.UUID;

public class JwtUtils {

    private final static String SECRET_KEY = "PLrI6OjCP$vPaI&c";

    /**
     * 生成token
     * @param userId
     * @return
     */
    public static String createJwt(Long userId) {
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setSubject(String.valueOf(userId))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY).compact();
    }

    public static String createJwt(String deviceId) {
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setSubject(deviceId)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY).compact();
    }

    public static String createJwt(String deviceId, Long userId) {
        JwtInfo jwtInfo = JwtInfo.builder()
                .deviceId(deviceId)
                .userId(userId)
                .build();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setSubject(JacksonUtils.beanToJson(jwtInfo))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY).compact();
    }

    public static String createJwt(String deviceId, String accountId, Long expireTime) {
        JwtInfo jwtInfo = JwtInfo.builder()
                .deviceId(deviceId)
                .accountId(accountId)
                .expireTime(expireTime)
                .build();
        String jwtInfoStr = JacksonUtils.beanToJson(jwtInfo);
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(new Date())
                .setSubject(jwtInfoStr)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY).compact();
    }

    /**
     * 验证token
     * @param token
     * @return
     */
    public static Claims verifyJwt(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        try {
            return Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token).getBody();
        } catch (ExpiredJwtException | MalformedJwtException | SignatureException e) {
            return null;
        }
    }

}
