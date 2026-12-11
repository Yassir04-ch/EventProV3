package ma.eventpro.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.LoginRequest;
import ma.eventpro.dto.request.LogoutRequest;
import ma.eventpro.dto.request.RefreshTokenRequest;
import ma.eventpro.dto.response.AuthResponse;
import ma.eventpro.dto.response.LoginResponse;
import ma.eventpro.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @GetMapping("/me")
    public AuthResponse profile(Authentication authentication){
        return new AuthResponse( authentication.getName(),
                authentication.getAuthorities().stream().map(auth -> auth.getAuthority()).toList()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request){
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
