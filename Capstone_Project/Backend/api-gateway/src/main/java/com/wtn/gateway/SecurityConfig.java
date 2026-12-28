package com.wtn.gateway;
import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.WebFilter;
import org.springframework.http.*;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import java.util.Arrays;
import java.util.List;
@Configuration public class SecurityConfig {
 @Bean SecurityWebFilterChain security(ServerHttpSecurity http){
  return http.csrf(csrf->csrf.disable()).cors(c->c.disable())
   .authorizeExchange(a->a.pathMatchers(HttpMethod.POST,"/api/auth/login").permitAll().pathMatchers("/actuator/health").permitAll().anyExchange().authenticated())
   .oauth2ResourceServer(o->o.jwt(org.springframework.security.config.Customizer.withDefaults())).build();
 }
 @Bean @Order(Ordered.HIGHEST_PRECEDENCE) WebFilter cors(@Value("${PAYROLL_ALLOWED_ORIGINS:http://localhost:5173,http://localhost:4200}") String origins){
  CorsConfiguration c=new CorsConfiguration();
  c.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(x->!x.isEmpty()&&!x.equals("*")).toList());
  c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
  c.setAllowedHeaders(List.of("Authorization","Content-Type"));
  return (exchange,chain)->{
   var req=exchange.getRequest();var response=exchange.getResponse();var incoming=req.getHeaders();var outgoing=response.getHeaders();
   String origin=incoming.getOrigin();
   if(origin==null)return chain.filter(exchange);
   outgoing.add(HttpHeaders.VARY,"Origin");
   outgoing.add(HttpHeaders.VARY,"Access-Control-Request-Method");
   outgoing.add(HttpHeaders.VARY,"Access-Control-Request-Headers");
   String allowed=c.checkOrigin(origin);
   boolean preflight=req.getMethod()==HttpMethod.OPTIONS&&incoming.getAccessControlRequestMethod()!=null;
   HttpMethod method=preflight?incoming.getAccessControlRequestMethod():req.getMethod();
   List<HttpMethod> methods=c.checkHttpMethod(method);
   List<String> headers=preflight?c.checkHeaders(incoming.getAccessControlRequestHeaders()):List.of();
   if(allowed==null||methods==null||headers==null){response.setStatusCode(HttpStatus.FORBIDDEN);return response.setComplete();}
   outgoing.setAccessControlAllowOrigin(allowed);
   if(preflight){outgoing.setAccessControlAllowMethods(methods);outgoing.setAccessControlAllowHeaders(headers);outgoing.setAccessControlMaxAge(600);response.setStatusCode(HttpStatus.OK);return response.setComplete();}
   return chain.filter(exchange);
  };
 }
}
