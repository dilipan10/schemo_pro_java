package com.schemo.config;

import com.schemo.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Central security rules.
 *
 * - Landing, login, register: public.
 * - /api/** endpoints: authenticated session (REST + web share the session).
 * - Dashboard and profile routes: require USER or ADMIN.
 * - /admin/**: ADMIN only.
 * - CSRF stays ENABLED; Thymeleaf injects the token into forms and
 *   app.js attaches it to fetch calls via the meta tags.
 */
@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/img/**",
                                        "/favicon.ico", "/error").permitAll()
                        .requestMatchers("/api/users/register", "/api/eligibility/quick-check").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/dashboard/**", "/dashboard", "/profile", "/recommendations",
                                        "/saved-schemes", "/assistant", "/api/**").authenticated()
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession())
                // Anonymous POSTs (registration, public quick check) cannot carry a
                // CSRF token yet; everything else keeps full CSRF protection.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/users/register", "/api/eligibility/quick-check"));

        return http.build();
    }

    @Bean
    public static org.springframework.security.web.session.HttpSessionEventPublisher httpSessionEventPublisher() {
        // Releases the session registry when HTTP sessions expire.
        return new org.springframework.security.web.session.HttpSessionEventPublisher();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
