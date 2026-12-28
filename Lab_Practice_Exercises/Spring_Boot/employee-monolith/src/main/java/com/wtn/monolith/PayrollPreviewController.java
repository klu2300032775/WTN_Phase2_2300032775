package com.wtn.monolith;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
@RestController @RequestMapping("/lab/payroll")
public class PayrollPreviewController {
 private final EmployeeService employees;
 public PayrollPreviewController(EmployeeService employees){this.employees=employees;}
 record Preview(@NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal allowances,@NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal deductions){}
 @PostMapping("/{id}/preview") public Map<String,BigDecimal> calculate(@PathVariable Long id,@Valid @RequestBody Preview input){
  BigDecimal gross=employees.get(id).monthlyBaseSalary.add(input.allowances()).setScale(2,RoundingMode.UNNECESSARY);
  BigDecimal net=gross.subtract(input.deductions()).setScale(2,RoundingMode.UNNECESSARY);
  if(net.signum()<0)throw new InvalidSalaryException();
  return Map.of("grossSalary",gross,"netSalary",net);
 }
}
