package ie.dbs.beautysalon.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Protects user passwords using BCrypt hashing
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Allows public access to the homepage and service catalogue
                        .requestMatchers(
                                "/", "/login", "/register",
                                "/catalogue", "/style.css",
                                "/css/**", "/images/**", "/js/**"
                        ).permitAll()

                        // Restricts administrative operations to managers
                        .requestMatchers(
                                "/staff", "/staff/**",
                                "/services", "/services/**",
                                "/dashboard", "/dashboard/**"
                        ).hasRole("MANAGER")

                        // Allows staff and managers to manage salon bookings
                        .requestMatchers(
                                "/clients", "/clients/**",
                                "/appointments", "/appointments/**"
                        ).hasAnyRole("MANAGER", "STAFF")

                        // Restricts personal booking features to customers
                        .requestMatchers(
                                "/customer", "/customer/**"
                        ).hasRole("CUSTOMER")

                        // Requires authentication for remaining protected pages
                        .anyRequest().authenticated()
                )

                // Configures the custom login page
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // Ends the authenticated session securely
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}