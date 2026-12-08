package ma.eventpro.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    @Value("${app.jwt.secret}")
    private String secret;
    @Value("${app.jwt.access-expiration-ms}")
    private long accessExpiration;

    private SecretKey createSigningKey(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generateAccesToken(String email){
        Date date = new Date();
        return Jwts.builder()
                .subject(email)
                .issuedAt(date)
                .expiration(new Date(date.getTime() + accessExpiration))
                .signWith(createSigningKey(),Jwts.SIG.HS256)
                .compact();
    }

    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();
    }

    public  Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(createSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token , String email){
        try{
            return extractEmail(token).equals(email) && extractAllClaims(token).getExpiration().after(new Date());
        } catch (Exception e){
            return false;
        }
    }
}
