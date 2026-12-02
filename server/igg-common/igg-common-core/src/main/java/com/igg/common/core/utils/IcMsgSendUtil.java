package com.igg.common.core.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@Slf4j
public class IcMsgSendUtil {
    public static MessageResult send(String roomId, List<String> atList, String content) {
        MessageResult messageResult = new MessageResult();
        if (null != roomId && null != content && null != atList) {
            try {
                String atAccount = "";

                for(String at : atList) {
                    atAccount = atAccount + at + ",";
                }

                if (atAccount.contains(",")) {
                    atAccount = atAccount.substring(0, atAccount.length() - 1);
                }

                String queryString = "account=icsystem&room=" + roomId + "&msgtype=1&at=" + atAccount;
                String postUrl = "http://ic-exter-001-1672119327.ap-southeast-1.elb.amazonaws.com:9001/sendmsgapi/v3?" + queryString;
                HttpRequest post = HttpUtil.createPost(postUrl).timeout(30000);
                String signature = stringToMD5(queryString + "uJ02a*Ma");
                log.info("ic消息地址：{},签名值:{}", postUrl,signature);
                post.header("Sign", signature);
                post.body(content);
                String body = post.execute().body();
                if (body != null) {
                    log.info("ic响应内容为:" + body);
                }
                messageResult.setCode(0);
                messageResult.setMsg("success");
            } catch (Exception e) {
                log.info("ic发送异常：{}", e.getMessage(),e);
                messageResult.setCode(1);
                messageResult.setMsg("fail:" + e.getMessage());
            }

            return messageResult;
        } else {
            messageResult.setCode(1);
            messageResult.setMsg("fail:param is null");
            return messageResult;
        }
    }

    public static String stringToMD5(String plainText) {
        byte[] secretBytes = null;

        try {
            secretBytes = MessageDigest.getInstance("md5").digest(plainText.getBytes());
        } catch (NoSuchAlgorithmException var4) {
            throw new RuntimeException("没有这个md5算法！");
        }

        String md5code = (new BigInteger(1, secretBytes)).toString(16);

        for(int i = 0; i < 32 - md5code.length(); ++i) {
            md5code = "0" + md5code;
        }

        return md5code;
    }

    @Data
    public static class MessageResult {
        private Integer code;
        private String msg;
    }
}