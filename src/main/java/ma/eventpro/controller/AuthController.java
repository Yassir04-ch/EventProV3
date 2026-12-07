package ma.eventpro.controller;

import lombok.RequiredArgsConstructor;
import ma.eventpro.dto.response.AuthResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public AuthResponse profile(Authentication authentication){
        return new AuthResponse( authentication.getName(),
                authentication.getAuthorities().stream().map(auth -> auth.getAuthority()).toList()
        );
    }
}
