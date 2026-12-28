package com.wtn.department;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.*;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean SecurityFilterChain security(HttpSecurity http)throws Exception{
  return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html").permitAll().anyRequest().authenticated())
   .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter()))).build();
 }
 static String role(Jwt jwt){
  Map<String,Object> metadata=jwt.getClaimAsMap("app_metadata");
  String role=metadata==null?"EMPLOYEE":String.valueOf(metadata.getOrDefault("role","EMPLOYEE")).toUpperCase(Locale.ROOT);
  return Set.of("ADMIN","HR","EMPLOYEE").contains(role)?role:"EMPLOYEE";
 }
 @Bean JwtAuthenticationConverter converter(){
  JwtAuthenticationConverter c=new JwtAuthenticationConverter();
  c.setJwtGrantedAuthoritiesConverter(jwt->{
   if(jwt.getSubject()==null||jwt.getSubject().isBlank())throw new org.springframework.security.oauth2.core.OAuth2AuthenticationException("invalid_token");
   return List.of(new SimpleGrantedAuthority("ROLE_"+role(jwt)));
  });return c;
 }
}
