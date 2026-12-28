package com.wtn.payroll;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
@Entity @Table(name="payroll_records",uniqueConstraints=@UniqueConstraint(columnNames={"employee_id","pay_month"})) public class PayrollRecord{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotNull @Column(name="employee_id") public Long employeeId;
 @NotBlank @Pattern(regexp="[0-9]{4}-(0[1-9]|1[0-2])") @Column(name="pay_month") public String payMonth;
 @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) @Column(precision=14,scale=2) public BigDecimal baseSalary;
 @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) @Column(precision=14,scale=2) public BigDecimal allowances;
 @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) @Column(precision=14,scale=2) public BigDecimal deductions;
 @Column(precision=15,scale=2) public BigDecimal grossSalary;
 @Column(precision=15,scale=2) public BigDecimal netSalary;
 @NotBlank public String ownerSubject;
}
