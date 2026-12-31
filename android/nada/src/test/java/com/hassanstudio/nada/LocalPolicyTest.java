package com.hassanstudio.nada;
import static org.junit.Assert.*;
import org.junit.Test;
import java.security.MessageDigest;

public class LocalPolicyTest {
    @Test public void retryAndReuse() {
        assertArrayEquals(new String[]{"gpu","cpu"},LocalPolicy.order("auto",""));
        assertArrayEquals(new String[]{"cpu","gpu"},LocalPolicy.order("auto","cpu"));
    }
    @Test public void forcedModeNeverSwitches() {
        assertArrayEquals(new String[]{"cpu"},LocalPolicy.order("cpu","gpu"));
        assertArrayEquals(new String[]{"gpu"},LocalPolicy.order("gpu","cpu"));
    }
    @Test public void verifiedCopiesOnly() throws Exception {
        MessageDigest hash=MessageDigest.getInstance("SHA-256");
        String expected="ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
        hash.update(new byte[]{97,98,99});
        assertTrue(LocalPolicy.matches(hash,expected));
        hash.update(new byte[]{97,98});
        assertFalse(LocalPolicy.matches(hash,expected));
    }
}
