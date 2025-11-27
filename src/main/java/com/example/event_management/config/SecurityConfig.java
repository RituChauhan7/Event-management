package com.example.event_management.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    // private CustomAuthSuccessHandler customAuthSuccessHandler;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/events","/css/**", "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/organizer/**").hasRole("ORGANIZER")
                .requestMatchers("/user/**").hasRole("USER")

                 // User actions
                .requestMatchers("/events/{eventId}/register").hasRole("USER")
                .requestMatchers("/events/{eventId}/ticket").hasRole("USER")

                 // organizer
                .requestMatchers("/organizer/events/**").hasRole("ORGANIZER")
                .requestMatchers("/events/create").hasRole("ORGANIZER")
                .requestMatchers("/events/{eventId}/edit").hasRole("ORGANIZER")
                .requestMatchers("/events/{eventId}/cancel").hasRole("ORGANIZER")

                // admin
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // dashboard
                .requestMatchers("/organizer/dashboard").hasRole("ORGANIZER")
                .requestMatchers("/admin/dashboard").hasRole("ADMIN")
                .requestMatchers("/user/dashboard").hasRole("USER")

                .anyRequest().authenticated()
            )

            .formLogin((form) -> form
            .loginPage("/login")
            .defaultSuccessUrl("/role-redirect", true) 
            // .successHandler(customAuthSuccessHandler)  
            .permitAll()
        )

            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());

        return http.build();
    }

    // @Bean
    // public AuthenticationSuccessHandler customSuccessHandler() {
    //     return (request, response, authentication) -> {
    //         String role = authentication.getAuthorities().iterator().next().getAuthority();
    //         if (role.equals("ROLE_ADMIN")) {
    //             response.sendRedirect("/admin/dashboard");
    //         } else if (role.equals("ROLE_ORGANIZER")) {
    //             response.sendRedirect("/organizer/dashboard");
    //         } else {
    //             response.sendRedirect("/user/dashboard");
    //         }

    //     };
    // }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
