package cybertel.fieldproject.backend.security;

import cybertel.fieldproject.backend.entities.UserEntity;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.Set;

@Service
public class JwtService {

    private final Algorithm algorithm;
    private final long expirationMillis;
    private final String issuer;

    public JwtService(@Value("${application.security.jwt.secret-key}") String secret,
                      @Value("${application.security.jwt.expiration-ms}") long expirationMillis,
                      @Value("${application.security.jwt.issuer:environment-monitor}") String issuer) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationMillis = expirationMillis;
        this.issuer = issuer;
    }

    public String generateToken(UserEntity user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(expirationMillis);
        Set<String> roles = user.getRoles();
        return JWT.create()
                .withIssuer(issuer)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiry))
                .withSubject(user.getUsername())
                .withClaim("email", user.getEmail())
                .withArrayClaim("roles", roles.toArray(new String[0]))
                .sign(algorithm);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    public String extractUsername(String token) {
        return decode(token).getSubject();
    }

    public String extractEmail(String token) {
        return decode(token).getClaim("email").asString();
    }

    public String[] extractRoles(String token) {
        return decode(token).getClaim("roles").asArray(String.class);
    }

    private boolean isTokenExpired(String token) {
        Date expiration = decode(token).getExpiresAt();
        return expiration.before(new Date());
    }

    private DecodedJWT decode(String token) {
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(issuer)
                .build();
        return verifier.verify(token);
    }
}
