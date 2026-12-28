package com.wtn.payroll;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
@FeignClient(name="employee-service") public interface EmployeeClient{
 record EmployeePayrollData(Long id,String ownerSubject,BigDecimal monthlyBaseSalary){}
 @GetMapping("/employees/{id}") EmployeePayrollData get(@PathVariable("id") Long id,@RequestHeader("Authorization") String bearer);
}
