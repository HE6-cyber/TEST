package com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils;

import org.apache.http.util.TextUtils;

public class JDUUIDEncHelper {
    public static final String TAG = "JDUUIDEncryptUtil";

    public static class EncryptResult {
        public EncryptResult(String v1, String v2) {
            this.eu = v1;
            this.fv = v2;
        }
        public String eu;
        public String fv;
    }

    public static EncryptResult encrypt(String uuid) {
        if (TextUtils.isEmpty(uuid)) return null;
        try {
            String hex = HexUtils.string2HexUTF8(uuid);
            String swap = swap(hex);
            String eu = swap.substring(0, swap.length()/2);
            String fv = swap.substring(swap.length()/2);
            return new EncryptResult(eu, fv);
        } catch (Throwable e) {
        }
        return null;
    }

    public static String decrypt(EncryptResult enc) {
        if (enc == null) return null;
        String encStr = enc.eu + enc.fv;
        if (!TextUtils.isEmpty(encStr)) {
            String hex = swap(encStr);
            return HexUtils.hexUTF82String(hex);
        }
        return null;
    }

    private static String swap(String eu) {
        char[] chars = eu.toCharArray();
        int half = chars.length / 2;

        for (int i = 0; i < half; i++) {
            char temp = chars[2 * i];
            chars[2 * i] = chars[2 * i + 1];
            chars[2 * i + 1] = temp;
        }
        return new String(chars);
    }
}
