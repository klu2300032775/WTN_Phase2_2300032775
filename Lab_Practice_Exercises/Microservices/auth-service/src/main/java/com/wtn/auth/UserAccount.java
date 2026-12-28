package com.wtn.auth;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="user_accounts")
public class UserAccount {
 @Id String id;
 @Column(nullable=false,unique=true,length=254) String email;
 @Column(nullable=false,length=100) String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) Role role;
 protected UserAccount(){}
 UserAccount(String email,String passwordHash,Role role){this.id=UUID.randomUUID().toString();this.email=email;this.passwordHash=passwordHash;this.role=role;}
 enum Role { ADMIN,HR,EMPLOYEE }
}
