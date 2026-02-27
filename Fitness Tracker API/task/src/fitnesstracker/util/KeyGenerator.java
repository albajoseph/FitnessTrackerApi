package fitnesstracker.util;

import java.security.SecureRandom;
import java.util.HexFormat;

public class KeyGenerator {
    public static String generateKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20]; // 160 bits
        random.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}