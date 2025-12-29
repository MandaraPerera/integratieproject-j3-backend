package be.kdg.ip.platform_service_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Component
public class KeycloakWebhookVerifier {

    @Value("${keycloak.webhook.secret}")
    private String sharedSecret;
    private final String HMAC_ALGORITHM = "HmacSHA256";

    public boolean isValid(String signatureHeader, byte[] body) {
        byte[] expected = hmac(body);

        // Compare against hex
        String hex = toHex(expected);
        if (constantTimeEquals(signatureHeader, hex)) return true;

        // Compare against base64
        String b64 = Base64.getEncoder().encodeToString(expected);
        if (constantTimeEquals(signatureHeader, b64)) return true;

        // Some systems prefix the algo, e.g. "sha256=..."
        if (signatureHeader.contains("=")) {
            String maybeValue = signatureHeader.substring(signatureHeader.indexOf('=') + 1);
            return constantTimeEquals(maybeValue, hex) || constantTimeEquals(maybeValue, b64);
        }

        return false;
    }

    private byte[] hmac(byte[] body) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(sharedSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return mac.doFinal(body);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot compute HMAC", e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte x : bytes) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
