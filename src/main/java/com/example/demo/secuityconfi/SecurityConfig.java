package com.example.demo.secuityconfi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.example.demo.service.UserService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

@Configuration
public class SecurityConfig {

    // Password encoder bean
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication provider bean
    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    // Custom success handler to set session and cookie
    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
            // Set session attribute for logged-in user
            request.getSession().setAttribute("username", authentication.getName());

            // Optional custom cookie (in addition to JSESSIONID)
            Cookie cookie = new Cookie("userSession", request.getSession().getId());
            cookie.setHttpOnly(true);
            cookie.setSecure(false); // set to true if using HTTPS
            cookie.setPath("/");
            cookie.setMaxAge(15 * 60); // 15 minutes session
            response.addCookie(cookie);

            // Redirect to welcome page
            response.sendRedirect("/Welcome");
        };
    }

    // Security filter chain
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   DaoAuthenticationProvider authProvider,
                                                   AuthenticationSuccessHandler successHandler) throws Exception {

        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for simplicity (enable in production)
            .authorizeHttpRequests(auth -> auth
                // Public URLs
            		 .requestMatchers(
            	                "/", "/bit", "/about", "/contact", "/register", "/login",
            	                "/css/**", "/js/**", "/images/**",
            	                "/talukas/**", "/societies/**" // <-- Added your endpoints
            	            ).permitAll()
            	            .anyRequest().authenticated()
            	        )
            .formLogin(form -> form
                .loginPage("/login")              // Custom login page
                .loginProcessingUrl("/perform_login") // Form POST action
                .successHandler(successHandler)   // Redirect & set session after login
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/bit")         // Redirect after logout
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID", "userSession")
                .permitAll()
            )
            .authenticationProvider(authProvider);

        return http.build();
    }
}
