package com.hzu.fallguard.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 摘要与编码工具：登录密码 MD5 摘要、上报报文 Base64 解码。
 */
public class DigestUtil {

    private DigestUtil() {
    }

    public static String md5Hex(String raw) {
        return DigestUtils.md5Hex(raw);
    }

    public static boolean matches(String raw, String hash) {
        return md5Hex(raw).equalsIgnoreCase(hash);
    }

    public static String base64Encode(String raw) {
        return Base64.encodeBase64String(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static String base64Decode(String encoded) {
        return new String(Base64.decodeBase64(encoded), StandardCharsets.UTF_8);
    }
}
