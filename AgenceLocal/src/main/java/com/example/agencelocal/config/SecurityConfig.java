package com.example.agencelocal.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ================= REDIRECTION APRE LOGIN =================
    @Bean
    public AuthenticationSuccessHandler customSuccessHandler() {
        return (request, response, authentication) -> {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isAgent = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));

            if (isAdmin)       response.sendRedirect("/homeAdmin");
            else if (isAgent)  response.sendRedirect("/homeAgent");
            else               response.sendRedirect("/homeUser");
        };
    }

    // ================= SECURITY FILTER =================
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                // ===== PUBLIC — tout moun ka wè yo =====
                .requestMatchers(
                        "/login",
                        "/register",
                        "/verify-admin-password",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/uploads/**",
                        "/error",
                        // Pages statiques accessibles à tous
                        "/aide",
                        "/contact",
                        "/contact/envoyer",
                        "/confidentialite",
                        "/documentation"          // ✅ tout moun ka li
                ).permitAll()

                // ===== ADMIN sèlman =====
                .requestMatchers(
                        "/homeAdmin",
                        "/admin/homeAdmin",
                        "/admin/**",
                        "/statistiques",
                        "/parametres",
                        "/parametres/**"
                ).hasRole("ADMIN")

                // ===== AGENT sèlman =====
                .requestMatchers(
                        "/homeAgent",
                        "/agent/**"
                ).hasRole("AGENT")

                // ===== USER sèlman =====
                .requestMatchers(
                        "/homeUser",
                        "/user/**"
                ).hasRole("USER")

                // ===== TOUT MOUN KONEKTE (ADMIN + AGENT + USER) =====
                .requestMatchers(
                        "/evenements/**",         // ✅ acheter, liste
                        "/tickets/**",            // ✅ PDF, QR
                        "/rapports/**"
                ).authenticated()

                // ===== TOUT LÒT URL — konekte =====
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                    .loginPage("/login")
                    .successHandler(customSuccessHandler())
                    .permitAll()
            )
            .logout(logout -> logout
                    .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                    .logoutSuccessUrl("/login?logout")
                    .permitAll()
            );

        return http.build();
    }
}