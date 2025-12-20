package com.halisaha.reservation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // API için CSRF kapatıyoruz
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll() // Giriş ve kayıt herkese açık
                        .requestMatchers("/api/facilities/**").permitAll() // Sahaları görmek herkese açık
                        .requestMatchers("/api/reservations/**").permitAll() // Rezervasyon endpoints açık (Geçici)
                        .requestMatchers("/uploads/**").permitAll() // Resimlere erişim açık
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/reviews/**").permitAll() // Yorumları
                                                                                                                 // okumak
                                                                                                                 // herkese
                                                                                                                 // açık
                        .anyRequest().authenticated() // Diğer her şey şifreli
                )
                .httpBasic(Customizer.withDefaults()); // Basit Basic Auth kullanıyoruz (Mobil app headers'a ekleyecek)

        return http.build();
    }

    @org.springframework.beans.factory.annotation.Autowired
    private com.halisaha.reservation.service.CustomUserDetailsService userDetailsService;

    @Bean
    public org.springframework.security.authentication.dao.DaoAuthenticationProvider authenticationProvider() {
        org.springframework.security.authentication.dao.DaoAuthenticationProvider authProvider = new org.springframework.security.authentication.dao.DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
