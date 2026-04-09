package com.smartsupport.config;

import com.smartsupport.security.CustomUserDetailsService;
import com.smartsupport.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    // @Lazy sur JwtAuthFilter uniquement pour briser le cycle potentiel :
    //   SecurityConfig → JwtAuthFilter → CustomUserDetailsService
    //   CustomUserDetailsService n'a pas de retour vers SecurityConfig, donc pas de cycle réel,
    //   mais @Lazy évite tout problème d'ordre d'initialisation au démarrage.
    public SecurityConfig(CustomUserDetailsService customUserDetailsService,
                          @Lazy JwtAuthFilter jwtAuthFilter) {
        this.customUserDetailsService = customUserDetailsService;
        this.jwtAuthFilter            = jwtAuthFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // DaoAuthenticationProvider explicite, câblé sur le type concret.
    // Ce bean est utilisé par AuthenticationConfiguration pour construire
    // l'AuthenticationManager global consommé par AuthService.login().
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        // Expose the real exception so logs distinguish "user not found" from "bad password"
        provider.setHideUserNotFoundExceptions(false);
        return provider;
    }

    // AuthenticationManager global exposé comme @Bean pour AuthService.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configure(http))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/dashboard/**").hasAnyRole("AGENT", "ADMIN")
                        .anyRequest().authenticated()
                )
                // JwtAuthFilter gère la validation des tokens entrants.
                // Pas besoin d'ajouter authenticationProvider() ici :
                // le filtre appelle directement customUserDetailsService.loadUserByUsername().
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
