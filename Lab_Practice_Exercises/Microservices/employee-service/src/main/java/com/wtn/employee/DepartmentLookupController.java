package com.wtn.employee;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.Map;
@RestController @RequestMapping("/employees/department-lookup")
public class DepartmentLookupController {
 private final DepartmentClient client;private final CircuitBreakerFactory<?,?> breakers;
 public DepartmentLookupController(DepartmentClient client,CircuitBreakerFactory<?,?> breakers){this.client=client;this.breakers=breakers;}
 @GetMapping("/{id}") public ResponseEntity<Map<String,Object>> lookup(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){
  return breakers.create("departments").run(()->ResponseEntity.ok(client.get(id,"Bearer "+jwt.getTokenValue())),failure->{
   if(failure instanceof feign.FeignException f&&f.status()>=400&&f.status()<500)return ResponseEntity.status(f.status()).body(Map.of("message","Department request rejected"));
   return ResponseEntity.status(503).body(Map.of("message","Department service temporarily unavailable","fallback",true));
  });
 }
}
