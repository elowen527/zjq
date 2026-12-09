package com.example.damai0213zjq.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 密码摘要工具。
 */
public final class Md5Util {

    private Md5Util() {
    }

    public static String md5(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (Exception e) {
            throw new IllegalStateException("MD5 加密失败", e);
        }
    }
}
