package com.example.ticketmanager.config;

import com.example.ticketmanager.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  private final UserRepository users;
  private final CustomAuthenticationSuccessHandler successHandler;

  public SecurityConfig(UserRepository users, CustomAuthenticationSuccessHandler successHandler) {
    this.users = users;
    this.successHandler = successHandler;
  }

  @Bean
  public UserDetailsService userDetailsService() {
    return username -> users.findByEmail(username)
        .map(u -> User.withUsername(u.getEmail())
            .password(u.getPasswordHash())
            .roles(u.getRole().name())           // ADMIN / AGENT / END_USER -> devine ROLE_*
            .disabled(!u.isEnabled())
            .accountLocked(u.isLocked())
            .build())
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
      .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/views/**"))
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/", "/login", "/register", "/forgot-password", "/reset-password/**",
                         "/css/**", "/js/**", "/images/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**", "/api/hello", "/api/users").permitAll()
        .requestMatchers("/admin/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.GET, "/dashboard/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/tickets/*/delete").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/tickets/*/assign*", "/tickets/*/start",
                         "/tickets/*/resolve", "/tickets/*/close").hasAnyRole("AGENT","ADMIN")
        .requestMatchers(HttpMethod.POST, "/tickets/*/reopen").authenticated()
        .anyRequest().authenticated()
      )
      .formLogin(form -> form
        .loginPage("/login")
        .successHandler(successHandler)
      )
      .logout(Customizer.withDefaults());

    return http.build();
  }
}
