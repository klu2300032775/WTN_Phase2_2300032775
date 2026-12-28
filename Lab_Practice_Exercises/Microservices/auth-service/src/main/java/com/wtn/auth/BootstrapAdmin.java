package com.wtn.auth;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
@Configuration public class BootstrapAdmin{
 @Bean ApplicationRunner bootstrap(AccountService accounts,UserRepository users,@Value("${payroll.auth.bootstrap-email:}")String email,@Value("${payroll.auth.bootstrap-password:}")String password){
  return args->{if(email.isBlank()&&password.isBlank())return;if(email.isBlank()||password.isBlank()||!email.contains("@"))throw new IllegalStateException("Set both valid bootstrap admin email and password");
   if(users.count()==0)accounts.create(email,password,UserAccount.Role.ADMIN);
  };
 }
}
