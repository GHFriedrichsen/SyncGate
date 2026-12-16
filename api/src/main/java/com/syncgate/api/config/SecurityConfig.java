package com.syncgate.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Regras de segurança da API.
 *
 * PROVISÓRIO: por enquanto usa "Basic auth" com o usuário do perfil dev.
 * Quando o login (RF01) e os tokens (RNF36) existirem, o httpBasic sai
 * e entra o oauth2ResourceServer com JWT.
 *
 * Sem o perfil dev não existe usuário nenhum, então tudo que não é
 * público responde 401. Seguro por padrão.
 */
@Configuration
public class SecurityConfig {

	private static final String[] PUBLICO = {
			"/actuator/health",
			"/v3/api-docs/**",
			"/swagger-ui/**",
			"/swagger-ui.html",
	};

	@Bean
	SecurityFilterChain api(HttpSecurity http) throws Exception {
		http
				// API sem cookie de sessão: cada requisição se identifica sozinha,
				// então não há CSRF para proteger.
				.csrf(csrf -> csrf.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(PUBLICO).permitAll()
						.anyRequest().authenticated())
				.httpBasic(Customizer.withDefaults());
		return http.build();
	}

}
