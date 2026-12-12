package ma.eventpro.config;

import ma.eventpro.security.JwtAuthenticationFilter;
import ma.eventpro.security.RestAccessDeniedHandler;
import ma.eventpro.security.RestAuthenticationEntryPoint;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http , RestAccessDeniedHandler restAccessDeniedHandler ,
                                                   RestAuthenticationEntryPoint restAuthenticationEntryPoint , JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception{
        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/events/MyEvent").hasAnyRole("ORGANISATEUR")
                .requestMatchers(HttpMethod.GET ,"/api/events/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/events").hasAnyRole("ADMIN","ORGANISATEUR")
                .requestMatchers(HttpMethod.PUT,"/api/events/*/publish").hasAnyRole("ADMIN", "ORGANISATEUR")
                .requestMatchers(HttpMethod.PATCH,"/api/events/*/cancel").hasAnyRole("ADMIN", "ORGANISATEUR")
                .requestMatchers(HttpMethod.PUT, "/api/events/*/Modifier").hasAnyRole("ADMIN", "ORGANISATEUR")
                .requestMatchers(HttpMethod.GET, "/api/reservations/*").hasAnyRole("ADMIN", "CLIENT")
                .requestMatchers(HttpMethod.POST, "/api/reservations").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/reservations/*").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.GET,"/api/auth/me").authenticated()
                .requestMatchers("/api/admin/dashboard").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/api/auth/refresh").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/logout").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/users/clients", "/api/users/organisateurs").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/users/admins", "/api/users/agents").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/categories/*").hasAnyRole("ADMIN", "ORGANISATEUR")
                .requestMatchers(HttpMethod.PATCH, "/api/categories/*").hasAnyRole("ADMIN", "ORGANISATEUR")
                .requestMatchers(HttpMethod.POST, "/api/promotions").hasAnyRole("ORGANISATEUR", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/paiements").hasAnyRole("CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/remboursements").hasAnyRole("ADMIN", "CLIENT")
                .requestMatchers(HttpMethod.GET, "/api/remboursements/*").hasAnyRole("ADMIN", "CLIENT")
                .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(List.of("http://localhost:4200"));
        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        corsConfiguration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",corsConfiguration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return  new BCryptPasswordEncoder();
    }

    @Bean

    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }


}
