package ma.eventpro.service;

import jakarta.transaction.Transactional;
import ma.eventpro.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import ma.eventpro.entity.RefreshToken;
import ma.eventpro.entity.User;
import ma.eventpro.exception.ResourceNotFoundException;
import ma.eventpro.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpiration;
    private final SecureRandom random = new SecureRandom();
    @Transactional
    public String createResreshToken(User user){
        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String hashToken = hashToken(token);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hashToken);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpiration));
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to hash refresh token", exception);
        }
    }

    public RefreshToken verifyRefreshToken(String token){
        String tokenHash = hashToken(token);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new ResourceNotFoundException("token not found"));
        if(refreshToken.isRevoked()){
            throw new ValidationException("Refresh token is revoked");
        }
        if(refreshToken.getExpiryDate().isBefore(Instant.now())){
            throw new ValidationException("Refresh token is expiry");
        }
        return refreshToken;
    }

}
