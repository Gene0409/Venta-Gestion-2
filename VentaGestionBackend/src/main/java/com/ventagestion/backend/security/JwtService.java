
package com.ventagestion.backend.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final String ALGORITHM = "HmacSHA256";

    private static final String HEADER =
            "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final byte[] secretKey;

    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs
    ) {
        this.secretKey = Base64.getDecoder().decode(secret);
        this.expirationMs = expirationMs;

        if (this.secretKey.length < 32) {
            throw new IllegalArgumentException(
                    "La clave JWT debe contener al menos 32 bytes."
            );
        }
    }

    public String generarToken(String username) {
        try {
            long ahora = Instant.now().getEpochSecond();
            long expiracion = ahora + (expirationMs / 1000);

            Map<String, Object> claims = new HashMap<>();

            claims.put("sub", username);
            claims.put("iat", ahora);
            claims.put("exp", expiracion);

            String headerCodificado = codificar(
                    HEADER.getBytes(StandardCharsets.UTF_8)
            );

            String payloadCodificado = codificar(
                    objectMapper.writeValueAsBytes(claims)
            );

            String contenido =
                    headerCodificado + "." + payloadCodificado;

            return contenido + "." + firmar(contenido);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "No fue posible generar el token JWT.", e
            );
        }
    }

    public String extraerUsername(String token) {
        Map<String, Object> claims = obtenerClaims(token);

        Object subject = claims.get("sub");

        return subject == null ? null : subject.toString();
    }

    public boolean esTokenValido(
            String token,
            String username
    ) {
        try {
            Map<String, Object> claims = obtenerClaims(token);

            Object subject = claims.get("sub");
            Object expiracion = claims.get("exp");

            if (subject == null || expiracion == null) {
                return false;
            }

            long exp = ((Number) expiracion).longValue();

            return username.equals(subject.toString())
                    && Instant.now().getEpochSecond() < exp;

        } catch (Exception e) {
            return false;
        }
    }

    private Map<String, Object> obtenerClaims(String token) {
        try {
            String[] partes = token.split("\\.");

            if (partes.length != 3) {
                throw new IllegalArgumentException(
                        "Token JWT inválido."
                );
            }

            String contenido = partes[0] + "." + partes[1];

            String firmaEsperada = firmar(contenido);

            byte[] firmaRecibida =
                    Base64.getUrlDecoder().decode(partes[2]);

            byte[] firmaCorrecta =
                    Base64.getUrlDecoder().decode(firmaEsperada);

            if (!java.security.MessageDigest.isEqual(
                    firmaRecibida, firmaCorrecta)) {
                throw new IllegalArgumentException(
                        "Firma JWT incorrecta."
                );
            }

            Map<String, Object> header = objectMapper.readValue(
                    Base64.getUrlDecoder().decode(partes[0]),
                    new TypeReference<Map<String, Object>>() {}
            );

            if (!"HS256".equals(header.get("alg"))) {
                throw new IllegalArgumentException(
                        "Algoritmo JWT no permitido."
                );
            }

            return objectMapper.readValue(
                    Base64.getUrlDecoder().decode(partes[1]),
                    new TypeReference<Map<String, Object>>() {}
            );

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "No fue posible validar el token JWT.", e
            );
        }
    }

    private String firmar(String contenido) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);

            SecretKeySpec key = new SecretKeySpec(
                    secretKey, ALGORITHM
            );

            mac.init(key);

            byte[] firma = mac.doFinal(
                    contenido.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(firma);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Error al firmar el token JWT.", e
            );
        }
    }

    private String codificar(byte[] contenido) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(contenido);
    }
}
