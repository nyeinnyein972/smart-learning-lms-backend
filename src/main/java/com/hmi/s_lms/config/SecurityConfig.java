package com.hmi.s_lms.config;

import java.util.Arrays;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.hmi.s_lms.security.JwtAuthenticationFilter;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	    http
			    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
		        .csrf(csrf -> csrf.disable())
		        .authorizeHttpRequests(auth -> auth
	        		
		        .requestMatchers("/ws/**").permitAll()
        		.requestMatchers("/api/organizations/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()                           
                .requestMatchers("/api/*/users/register", "/api/*/users/login").permitAll()
                .requestMatchers("/api/users/register", "/api/users/login").permitAll()
                .requestMatchers("/api/*/admin/batches/**").permitAll()
                
                .requestMatchers("/api/courses/**").permitAll()
	            .requestMatchers("/api/sections/**").permitAll()
	            .requestMatchers("/api/lessons/**").permitAll()
	            .requestMatchers("/api/posts/**").permitAll()
	            .requestMatchers("/api/quizzes/**").permitAll()
	            .requestMatchers("/api/quiz-attempts/**").permitAll()
	            .requestMatchers("/api/questions/**").permitAll()
	            .requestMatchers("/api/answers/**").permitAll()
	            .requestMatchers("/api/options/**").permitAll()
	            .requestMatchers("/api/live-classes/**").permitAll()
	            .requestMatchers("/api/materials/**").permitAll()
	            .requestMatchers("/api/progress/**").permitAll()
	            .requestMatchers("/api/submissions/**").permitAll()
	            .requestMatchers("/api/enrollments/**").permitAll()
                
	            //admin
                .requestMatchers("/api/admin/**").hasAnyAuthority("System_Admin", "Org_Admin")
                .requestMatchers(HttpMethod.DELETE, "/api/users/delete/**").hasAnyAuthority("System_Admin", "Org_Admin")
                .requestMatchers(HttpMethod.GET, "/api/users/all").hasAnyAuthority("System_Admin", "Org_Admin")
                .requestMatchers(HttpMethod.DELETE, "/api/organizations/delete/**").hasAuthority("System_Admin")
                .requestMatchers(HttpMethod.DELETE, "/api/batches/delete/**").hasAnyAuthority("System_Admin", "Org_Admin")
	
	            //teacher
                .requestMatchers(HttpMethod.POST, "/api/courses/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/courses/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/courses/delete/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers("/api/courses/admin/courses").hasAnyAuthority("System_Admin", "Org_Admin", "Teacher")
	            
	            .requestMatchers(HttpMethod.POST, "/api/assignments/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/assignments/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/assignments/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/sections/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/sections/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/sections/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/lessons/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/lessons/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/lessons/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/posts/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/posts/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/posts/delete/**").hasAnyAuthority("Teacher", "Org_Admin")
	            
	            .requestMatchers(HttpMethod.POST, "/api/quizzes/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/quizzes/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/quizzes/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/questions/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/questions/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/questions/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/options/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/options/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/options/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/live-classes/create").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/live-classes/update/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/live-classes/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.POST, "/api/materials/upload/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.DELETE, "/api/materials/delete/**").hasAnyAuthority("Teacher", "Org_Admin")

	            .requestMatchers(HttpMethod.PUT, "/api/submissions/grade/**").hasAnyAuthority("Teacher", "Org_Admin")
	            .requestMatchers(HttpMethod.PUT, "/api/enrollments/approve/**").hasAnyAuthority("Teacher", "System_Admin", "Org_Admin")
		
	            
	            //student
                .requestMatchers(HttpMethod.POST, "/api/submissions/submit").hasAuthority("Student")
                .requestMatchers(HttpMethod.POST, "/api/progress/complete").hasAuthority("Student")
                .requestMatchers(HttpMethod.POST, "/api/quiz-attempts/start").hasAuthority("Student")
                .requestMatchers(HttpMethod.POST, "/api/quiz-attempts/submit").hasAuthority("Student")
                .requestMatchers(HttpMethod.POST, "/api/answers/submit").hasAuthority("Student")
	
	            //‌authenticated users
                .requestMatchers(HttpMethod.GET, "/api/courses/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/assignments/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/sections/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/lessons/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/quizzes/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/questions/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/options/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/materials/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/live-classes/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/progress/**").authenticated()
                
                .requestMatchers("/api/courses/all").authenticated()
                .requestMatchers("/api/notifications/**").authenticated()
                .requestMatchers("/api/results/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/users/update/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/users/**").authenticated()
                
	            //everything else
	            .anyRequest().authenticated()
	        )
	        .addFilterBefore(jwtAuthenticationFilter, 
	                         org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

	    return http.build();
	}
	
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
	    CorsConfiguration configuration = new CorsConfiguration();
	    
	    configuration.setAllowedOriginPatterns(List.of("http://localhost:[*]", "http://127.0.0.1:[*]")); 
	    
	    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
	    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept"));
	    configuration.setExposedHeaders(List.of("Authorization"));
	    configuration.setAllowCredentials(true); 
	    
	    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	    source.registerCorsConfiguration("/**", configuration);
	    return source;
	}
}