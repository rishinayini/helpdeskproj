package com.company.helpdesk.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * One shared password for the whole site (username "helpdesk"). The browser shows its own login box.
 * With no app.password set, as in local development, everything stays open.
 */
@Configuration
public class SecurityConfig {

    private final String password;

    public SecurityConfig(@Value("${app.password:}") String password) {
        this.password = password;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // CSRF tokens aren't needed: the API only accepts JSON, and other sites can't send that without CORS
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (password.isBlank()) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        } else {
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/hello").permitAll()   // simple "is it up?" check
                    .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        }
        return http.build();
    }

    @Bean
    InMemoryUserDetailsManager users() {
        InMemoryUserDetailsManager users = new InMemoryUserDetailsManager();
        if (!password.isBlank()) {
            // {noop} = compare as plain text; the password is only ever held in an environment variable
            users.createUser(User.withUsername("helpdesk").password("{noop}" + password).build());
        }
        return users;
    }
}
