package ma.eventpro.service;

import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.LoginRequest;
import ma.eventpro.dto.response.LoginResponse;
import ma.eventpro.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail() , request.getPassword()));
        String accesToken = jwtService.generateAccesToken(authentication.getName());
        LoginResponse response = new LoginResponse();
        response.setAccessToken(accesToken);
        response.setTokenType("Bearer");
        return response;
    }

}
