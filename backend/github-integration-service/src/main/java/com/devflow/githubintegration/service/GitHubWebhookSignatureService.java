package com.devflow.githubintegration.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GitHubWebhookSignatureService {

    @Value("${github.webhook.secret}")
    private String webhookSecret;

    public boolean isValidSignature(String payload, String signature) {
        if (payload == null || signature == null
                || !signature.startsWith("sha256=")) {
            return false;
        }

        try {
            String receivedSignature = signature.substring(7);

            if (!receivedSignature.matches("[a-fA-F0-9]{64}")) {
                return false;
            }

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] expectedHash = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            byte[] receivedHash = HexFormat.of().parseHex(receivedSignature);

            return MessageDigest.isEqual(expectedHash, receivedHash);

        } catch (Exception exception) {
            return false;
        }
    }
}
