package com.devflow.githubintegration.service;

import java.io.FileReader;
import java.io.IOException;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.Date;

import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;

@Service
public class GitHubAppJwtService {

    @Value("${github.app.id}")
    private String appId;

    @Value("${github.app.private-key-path}")
    private String privateKeyPath;

    public String generateAppJwt() throws IOException {

        PrivateKey privateKey = loadPrivateKey();

        Instant now = Instant.now();

        return Jwts.builder()
                .issuer(appId)
                .issuedAt(Date.from(now.minusSeconds(60)))
                .expiration(Date.from(now.plusSeconds(540)))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    private PrivateKey loadPrivateKey() throws IOException {

        try (PEMParser pemParser =
                     new PEMParser(new FileReader(privateKeyPath))) {

            Object pemObject = pemParser.readObject();

            JcaPEMKeyConverter converter = new JcaPEMKeyConverter();

            if (pemObject instanceof PEMKeyPair keyPair) {
                return converter.getKeyPair(keyPair).getPrivate();
            }

            if (pemObject instanceof PrivateKeyInfo privateKeyInfo) {
                return converter.getPrivateKey(privateKeyInfo);
            }

            throw new IllegalStateException(
                    "Unsupported GitHub App private key format"
            );
        }
    }
}
