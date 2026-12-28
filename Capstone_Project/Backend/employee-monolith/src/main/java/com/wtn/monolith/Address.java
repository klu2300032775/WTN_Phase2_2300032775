package com.wtn.monolith;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity public class Address {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;public String city;public String street;}
