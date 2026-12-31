package com.hassanstudio.nada;

import java.security.MessageDigest;
import java.util.Locale;

final class LocalPolicy {
    static String[] order(String mode, String warm) {
        if ("cpu".equals(mode) || "gpu".equals(mode)) return new String[]{mode};
        return "cpu".equals(warm) ? new String[]{"cpu","gpu"} : new String[]{"gpu","cpu"};
    }

    static boolean matches(MessageDigest hash, String expected) {
        StringBuilder digest = new StringBuilder();
        for (byte b : hash.digest()) digest.append(String.format(Locale.ROOT,"%02x",b & 255));
        return expected.equals(digest.toString());
    }
}
