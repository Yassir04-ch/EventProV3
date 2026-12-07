package ma.eventpro.security;

import lombok.RequiredArgsConstructor;
import ma.eventpro.entity.*;
import ma.eventpro.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(()->
                new UsernameNotFoundException("Utilisateur introuvable :" + email));
        String role = getRole(user);

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role)
                .build();
    }
    public String getRole(User user){
        if (user instanceof Administrateur) {
            return "ADMIN";
        }
        if (user instanceof Organisateur) {
            return "ORGANISATEUR";
        }
        if (user instanceof AgentControle) {
            return "AGENT_CONTROLE";
        }
        if (user instanceof Client) {
            return "CLIENT";
        }

        throw new IllegalStateException("Type utilisateur inconnu");
    }
}
