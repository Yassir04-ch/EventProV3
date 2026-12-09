package ma.eventpro.controller;

import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.request.LoginRequest;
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
}
