package barateando.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtService {
    private SecretKey secretkey;
    private final long expirationMs;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") Long expirationMs){
        this.secretkey = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMs = expirationMs;

    }

    public String generarToken(String email){
        return Jwts.builder()
                .subject(email)                              // el "dueño" del token
                .issuedAt(new Date())                        // cuándo se creó
                .expiration(new Date(System.currentTimeMillis() + expirationMs)) // cuándo vence
                .signWith(secretkey)                               // firma con nuestra Key
                .compact();
    }

    public String validarYObtenerEmail(String token){
        return  Jwts.parser()
                .verifyWith(secretkey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();

    }

}
