package ru.otus.hw.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/login", "/signup").permitAll()
                        .requestMatchers("/img/**", "/css/**").permitAll()
                        .requestMatchers("/home").authenticated()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                );
        configureLogin(http);
        configureLogout(http);
        configureRememberMe(http);
        return http.build();
    }

    private void configureLogin(HttpSecurity http) throws Exception {
        http.formLogin(form -> form
                .loginPage("/login")
                .failureUrl("/fail")
                .successForwardUrl("/home")
                .defaultSuccessUrl("/home")
                .failureHandler((request, response, exception) ->
                        response.sendRedirect("/login?error=true")));
    }

    private void configureLogout(HttpSecurity http) throws Exception {
        http.logout(form -> form
                .logoutUrl("/logout")
                .logoutSuccessUrl("/"));
    }

    private void configureRememberMe(HttpSecurity http) throws Exception {
        http.rememberMe(rm -> rm.key("AnyKey")
                .tokenValiditySeconds(5));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
