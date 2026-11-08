package com.zippy.animal.util;

import com.zippy.animal.constant.SecurityConstants;

public final class BearerTokenUtils {
    private BearerTokenUtils() {}

    public static String extract(String authorization) {
        String prefix = SecurityConstants.BEARER_PREFIX;
        if (authorization == null || !authorization.regionMatches(true, 0, prefix, 0, prefix.length())) return null;
        String token = authorization.substring(prefix.length()).strip();
        return token.isBlank() ? null : token;
    }
}
