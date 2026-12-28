package com.wtn.monolith;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="employees") public class Employee {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotBlank public String employeeName;
 @NotBlank @Email @Column(unique=true,nullable=false) public String email;
 @NotBlank @Column(unique=true,nullable=false) public String employeeNumber;
 @NotBlank public String department;
 @NotBlank public String designation;
 @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) @Column(precision=14,scale=2,nullable=false) public BigDecimal monthlyBaseSalary;
 @Column(unique=true) public String ownerSubject;
 @OneToOne(cascade=CascadeType.ALL,orphanRemoval=true) public Address address;
 @ManyToOne public Department departmentEntity;
 @ManyToMany(fetch=FetchType.EAGER) public Set<TrainingProgram> trainingPrograms=new HashSet<>();
}
