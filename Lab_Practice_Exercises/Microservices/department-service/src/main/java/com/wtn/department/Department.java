package com.wtn.department;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="departments") public class Department {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotBlank @Column(unique=true) public String name;
}
