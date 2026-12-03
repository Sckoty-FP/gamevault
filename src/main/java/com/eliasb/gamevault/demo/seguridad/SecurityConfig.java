package com.eliasb.gamevault.demo.seguridad;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.access.AccessDeniedHandler;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration                  //Importante para declarar que es de configuracion
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationEntryPoint authenticationEntryPoint, AccessDeniedHandler accessDeniedHandler) throws Exception {
        return http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login").permitAll()        // [6.2] público
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()                                   // [6.5] solo con login
                        .requestMatchers(HttpMethod.GET, "/api/v1/videojuegos/", "/api/v1/videojuegos/**").permitAll()         // [6.2] leer es público
                        .requestMatchers(HttpMethod.GET, "/api/v1/estudios/", "/api/v1/estudios/**").permitAll()                            //   hasAnyRole("ADMIN", "USER"). Dos user pueden.
                        .requestMatchers(HttpMethod.POST, "/api/v1/videojuegos/descuento/*", "/api/v1/estudios/ajustar-precio/**").hasRole("ADMIN")  // [6.3] solo admin
                        .requestMatchers(HttpMethod.POST, "/api/v1/videojuegos", "/api/v1/estudios").hasRole("ADMIN")              // [6.3] crear: solo admin
                        .requestMatchers(HttpMethod.PUT, "/api/v1/videojuegos/**", "/api/v1/estudios/**").hasAnyRole("ADMIN", "MODERADOR")              // [6.4] con /** por el id
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/videojuegos/**", "/api/v1/estudios/**").hasRole("ADMIN")           // [6.4] con /** por el id
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/documentacion").permitAll()                   // Swagger público
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                        .anyRequest().denyAll()                                                                                      // [6.1] lo demás, bloqueado
                )
                .exceptionHandling(exceptions -> exceptions  //Llamado a ErrorResponseAutenticationENtryPoint.
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)    // Conectamos con el ""AccessDeniedHandler accessDeniedHandler"" del encabezado.
                )
                .csrf(AbstractHttpConfigurer::disable)
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .httpBasic(AbstractHttpConfigurer::disable)
                .build();
    }



    @Bean   //Esta clase se encarga de hacer el HASH y comprobar si coincide.
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Value("${gamevault.jwt.secret}")       // lee la clave con la que se firman los tokens desde la configuración (gamevault.jwt.secret)
    private String jwtSecret;

    @Bean                                     //crea el token firmado. Lo usa JwtService al hacer login.
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecret.getBytes(StandardCharsets.UTF_8)));
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKeySpec secretKey = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return authenticationConverter;
    }
}
