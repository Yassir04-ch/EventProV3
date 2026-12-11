package ma.eventpro.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.LoginRequest;
import ma.eventpro.dto.request.LogoutRequest;
import ma.eventpro.dto.request.RefreshTokenRequest;
import ma.eventpro.dto.response.LoginResponse;
import ma.eventpro.entity.RefreshToken;
import ma.eventpro.entity.User;
import ma.eventpro.repository.UserRepository;
import ma.eventpro.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;

    public LoginResponse login(LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail() , request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(()-> new UsernameNotFoundException("user not found"));

        String accesToken = jwtService.generateAccesToken(authentication.getName());
        String refreshToken = refreshTokenService.createResreshToken(user);

        LoginResponse response = new LoginResponse();
        response.setAccessToken(accesToken);
        response.setTokenType("Bearer");
        response.setRefreshToken(refreshToken);
        return response;
    }

    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request){
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
        String email = refreshToken.getUser().getEmail();
        String accesToken = jwtService.generateAccesToken(email);
        refreshToken.setRevoked(true);
        String newRefreshToken = refreshTokenService.createResreshToken(refreshToken.getUser());

        LoginResponse response = new LoginResponse();
        response.setAccessToken(accesToken);
        response.setRefreshToken(newRefreshToken);
        response.setTokenType("Bearer");
        return response;
    }

    @Transactional
    public void logout(LogoutRequest request) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
        refreshToken.setRevoked(true);
    }

}
