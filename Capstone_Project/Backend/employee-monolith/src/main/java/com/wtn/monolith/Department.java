package com.wtn.monolith;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity public class Department {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@NotBlank @Column(unique=true) public String name; @OneToMany(mappedBy="departmentEntity") @com.fasterxml.jackson.annotation.JsonIgnore public java.util.List<Employee> employees=new java.util.ArrayList<>();}
