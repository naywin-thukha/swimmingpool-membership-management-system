package com.pool.security;

import com.pool.entity.AppUser;
import com.pool.repository.AppUserRepository;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(AppUserRepository users) {
        return username -> {
            AppUser u = users.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Not found"));
            // No role until the temporary password is changed
            String authority = u.isMustChangePassword()
                    ? "PASSWORD_CHANGE" : "ROLE_" + u.getRole().name();
            return User.withUsername(u.getUsername())
                    .password(u.getPasswordHash())
                    .authorities(authority)
                    .disabled(!u.isEnabled())
                    .accountLocked(u.isLocked())
                    .build();
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, AppUserRepository users,
                                 @Value("${pool.device-key:}") String deviceKey) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login.html", "/style.css", "/error").permitAll()
                        // Card reader (device key) or logged-in staff
                        .requestMatchers(HttpMethod.POST, "/api/taps").access((user, context) -> {
                            boolean device = !deviceKey.isBlank()
                                    && deviceKey.equals(context.getRequest().getHeader("X-Device-Key"));
                            var a = user.get();
                            boolean staff = !(a instanceof AnonymousAuthenticationToken)
                                    && a.getAuthorities().stream()
                                    .anyMatch(g -> g.getAuthority().startsWith("ROLE_"));
                            return new AuthorizationDecision(device || staff);
                        })
                        .requestMatchers("/api/me", "/api/change-password").authenticated()
                        .requestMatchers("/admin.html", "/api/admin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/**").hasAnyRole("SUPER_ADMIN", "POOL_ADMIN")
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.spa()
                        .ignoringRequestMatchers(r -> r.getHeader("X-Device-Key") != null))
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .successHandler((req, res, a) -> res.setStatus(200))
                        .failureHandler((req, res, e) -> res.setStatus(401))
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessHandler((req, res, a) -> res.setStatus(200)))
                .exceptionHandling(ex -> ex.authenticationEntryPoint((req, res, e) -> {
                    if (req.getRequestURI().startsWith("/api/")) res.setStatus(401);
                    else res.sendRedirect("/login.html");
                }));
        http.addFilterBefore(new ActiveAccountFilter(users),
                org.springframework.security.web.access.intercept.AuthorizationFilter.class);
        return http.build();
    }
}