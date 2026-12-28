package com.wtn.monolith;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity public class TrainingProgram {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@NotBlank public String name;}
