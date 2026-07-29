package com.galsendevs.gatewayserver.config;

import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private final DiscoveryClient discoveryClient;

    public SecurityConfig(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        var services = discoveryClient.getServices().stream()
                .filter(service -> !service.equalsIgnoreCase("gateway-server")).toList();
        services.forEach(service ->
                http
                        .authorizeExchange(exchanges -> exchanges
                                .pathMatchers("/" + service).permitAll()
                                .pathMatchers("/" + service + "/").permitAll()
                                .pathMatchers("/" + service + "/actuator/**").permitAll()
                                .pathMatchers("/" + service + "/v3/api-docs/**").permitAll()
                                .pathMatchers("/" + service + "/swagger/**", "/" + service + "/swagger-ui/**").permitAll()
                                .pathMatchers("/" + service + "/public/**").permitAll()
                        ));
        http.authorizeExchange(exchanges -> {
                    exchanges.anyExchange().permitAll();
                }
        );
        http
                .cors((httpSecurityCorsConfigurer) -> httpSecurityCorsConfigurer
                        .configurationSource(corsConfigurationSource()));
        http.csrf(ServerHttpSecurity.CsrfSpec::disable); // Désactiver CSRF si nécessaire

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOrigin("*"); // Autoriser tous les domaines, sinon configurer des domaines spécifiques
        configuration.addAllowedMethod("*"); // Autoriser toutes les méthodes HTTP
        configuration.addAllowedHeader("*"); // Autoriser tous les en-têtes

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}

