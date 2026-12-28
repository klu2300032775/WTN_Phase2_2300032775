package com.wtn.auth;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
@RestController @RequestMapping("/auth")
public class AuthController {
 record Login(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=72) String password){}
 record CreateUser(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=12,max=72) String password,@NotNull UserAccount.Role role){}
 record UserView(String id,String email,UserAccount.Role role){}
 record Token(String accessToken,long expiresIn,UserView user){}
 private final AccountService accounts;private final UserRepository users;private final JwtEncoder encoder;private final RSAKey key;private final String issuer,audience;
 AuthController(AccountService accounts,UserRepository users,JwtEncoder encoder,RSAKey key,@Value("${payroll.auth.issuer}")String issuer,@Value("${payroll.auth.audience}")String audience){this.accounts=accounts;this.users=users;this.encoder=encoder;this.key=key;this.issuer=issuer;this.audience=audience;}
 private UserView view(UserAccount user){return new UserView(user.id,user.email,user.role);}
 @PostMapping("/login") public ResponseEntity<Token> login(@Valid @RequestBody Login input){
  UserAccount user=accounts.authenticate(input.email(),input.password());
  Instant now=Instant.now();long lifetime=1800;
  var claims=JwtClaimsSet.builder().issuer(issuer).subject(user.id).audience(List.of(audience)).issuedAt(now).expiresAt(now.plusSeconds(lifetime)).id(UUID.randomUUID().toString()).claim("app_metadata",Map.of("role",user.role.name())).build();
  var headers=JwsHeader.with(SignatureAlgorithm.RS256).keyId(key.getKeyID()).build();
  String token=encoder.encode(JwtEncoderParameters.from(headers,claims)).getTokenValue();
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new Token(token,lifetime,view(user)));
 }
 @GetMapping("/jwks") public Map<String,Object> jwks(){return Map.of("keys",List.of(key.toPublicJWK().toJSONObject()));}
 @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED) public UserView create(@Valid @RequestBody CreateUser input){return view(accounts.create(input.email(),input.password(),input.role()));}
 @GetMapping("/users") public List<UserView> list(){return users.findAll().stream().map(this::view).toList();}
}
