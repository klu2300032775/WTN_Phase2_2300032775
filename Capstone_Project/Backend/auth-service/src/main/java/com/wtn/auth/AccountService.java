package com.wtn.auth;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AccountService {
 private final UserRepository users;
 private final PasswordEncoder passwords;
 private final String dummyHash;
 AccountService(UserRepository users,PasswordEncoder passwords){this.users=users;this.passwords=passwords;this.dummyHash=passwords.encode(java.util.UUID.randomUUID().toString());}
 String email(String value){return value.strip().toLowerCase(Locale.ROOT);}
 @Transactional UserAccount create(String email,String password,UserAccount.Role role){
  String normalized=email(email);
  if(password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must be at least 12 characters and at most 72 UTF-8 bytes");
  if(users.existsByEmail(normalized))throw new ResponseStatusException(HttpStatus.CONFLICT,"Account already exists");
  return users.saveAndFlush(new UserAccount(normalized,passwords.encode(password),role));
 }
 UserAccount authenticate(String email,String password){
  var account=users.findByEmail(email(email));
  String hash=account.map(u->u.passwordHash).orElse(dummyHash);
  if(password.getBytes(StandardCharsets.UTF_8).length>72||!passwords.matches(password,hash)||account.isEmpty())throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
  return account.get();
 }
}
