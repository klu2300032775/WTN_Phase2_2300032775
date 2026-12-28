package com.wtn.employee;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.Map;
@RestController public class ProfileController {
 @GetMapping("/me") public Map<String,String> me(@AuthenticationPrincipal Jwt jwt){return Map.of("id",jwt.getSubject(),"role",SecurityConfig.role(jwt));}
}
