package br.com.bibliotecagames.config;

import br.com.bibliotecagames.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;
    private final AuthenticationSuccessHandler authenticationSuccessHandler;

    public SecurityConfig(UserService userService,
                          AuthenticationSuccessHandler authenticationSuccessHandler) {
        this.userService = userService;
        this.authenticationSuccessHandler = authenticationSuccessHandler;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        //  rotas públicas
                        .requestMatchers(
                                "/login",
                                "/user/novo",
                                "/user/salvar",
                                "/login/esqueceu",
                                "/assets/**"
                        ).permitAll()

                        //  somente ADMIN
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/dev/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/home/admin").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(
                                "/games/admin",
                                "/games/salvar",
                                "/games/novo",
                                "/games/editar/**",
                                "/games/excluir/**"
                        ).hasAuthority("ROLE_ADMIN")
                        .requestMatchers(
                                "/user",
                                "/user/excluir/**",
                                "/user/alterar/**"
                        ).hasAuthority("ROLE_ADMIN")

                        //  qualquer outra rota precisa estar logado
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/home", true)
                        .successHandler(authenticationSuccessHandler)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
