package com.securepassword.lockbox_backend.security;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.securepassword.lockbox_backend.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Value("${FRONTEND_URL}")
    private String FRONTEND_URL;
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public UserDetailsService userDetailsService() {
		return new CustomUserDetailsService();
	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
		
		httpSecurity.cors(cors -> cors.configurationSource(corsConfigurationSource()))
					.csrf(csrf->csrf.disable())
					.authorizeHttpRequests(auth->auth
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
						.requestMatchers("/user/register", "/user/login").permitAll()
						.requestMatchers("/api/password-entries/**").permitAll()
						.anyRequest().authenticated()
					)
					.logout(logout->logout
					.logoutUrl("/user/logout")
					.invalidateHttpSession(true)
					.clearAuthentication(true)
					.deleteCookies("JSESSIONID")
							
					.logoutSuccessHandler((request,response,authentication)->{
						response.setStatus(200);
						response.setContentType("application/json");
						response.getWriter().write("{\"message\": \"Logout Successful!\"}");
							})
					);

	return	httpSecurity.build();
					
	}
	@Bean
	public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService customUserDetailsService) {
		
		DaoAuthenticationProvider daoAuthenticationProvider=new DaoAuthenticationProvider(userDetailsService());
		daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
//		return authenticationConfiguration.getAuthenticationManager();
		
		return daoAuthenticationProvider;
		
	}
	@Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
	
	@Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Aapka Vite URL
        configuration.setAllowedOrigins(Arrays.asList(FRONTEND_URL)); 
        
        // OPTIONS method allow karna sabse zyada zaroori hai is error ko hatane ke liye
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS")); 
        
        // Sabhi headers allow karein
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Yeh rules sabhi API paths (/**) par lagoo honge
        source.registerCorsConfiguration("/**", configuration); 
        
        return source;
    }
	
	
}
