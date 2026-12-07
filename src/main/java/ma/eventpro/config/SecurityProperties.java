package ma.eventpro.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {
    private Users users = new Users();

    @Getter
    @Setter
    public static class Users {
        private UserCredentials admin;
        private UserCredentials organisateur;
        private UserCredentials agent;
        private UserCredentials client;
    }

    @Getter
    @Setter
    public static class UserCredentials {
        private String username;
        private String password;
        private String role;
    }

}
