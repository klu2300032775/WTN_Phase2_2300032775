package com.wtn.payroll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@io.swagger.v3.oas.annotations.tags.Tag(name="Payroll management")
@RestController @RequestMapping("/payroll") public class PayrollController{
 private final PayrollRepository repository;private final EmployeeClient employees;public PayrollController(PayrollRepository repository,EmployeeClient employees){this.repository=repository;this.employees=employees;}
 @io.swagger.v3.oas.annotations.Operation(summary="List records") @GetMapping public List<PayrollRecord> list(@AuthenticationPrincipal Jwt jwt){return SecurityConfig.role(jwt).equals("EMPLOYEE")?repository.findByOwnerSubject(jwt.getSubject()):repository.findAll();}
 @io.swagger.v3.oas.annotations.Operation(summary="Retrieve record by ID") @GetMapping("/{id}") public PayrollRecord get(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){PayrollRecord p=find(id);if(SecurityConfig.role(jwt).equals("EMPLOYEE")&&!Objects.equals(jwt.getSubject(),p.ownerSubject))throw new ResponseStatusException(HttpStatus.FORBIDDEN);return p;}
 public record PayrollInput(@NotNull @Positive Long employeeId,
  @NotBlank @Pattern(regexp="[0-9]{4}-(0[1-9]|1[0-2])") String payMonth,
  @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal allowances,
  @NotNull @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal deductions){}
 private PayrollRecord fromInput(PayrollInput input){PayrollRecord p=new PayrollRecord();p.employeeId=input.employeeId();p.payMonth=input.payMonth();p.allowances=input.allowances();p.deductions=input.deductions();return p;}
 @io.swagger.v3.oas.annotations.Operation(summary="Create record",responses={@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Created"),@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Invalid request")}) @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMIN','HR')") public PayrollRecord create(@Valid @RequestBody PayrollInput input,@AuthenticationPrincipal Jwt jwt){PayrollRecord p=fromInput(input);verifyEmployee(p,jwt);calculate(p);return repository.save(p);}
 @io.swagger.v3.oas.annotations.Operation(summary="Update record") @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','HR')") public PayrollRecord update(@PathVariable Long id,@Valid @RequestBody PayrollInput input,@AuthenticationPrincipal Jwt jwt){PayrollRecord candidate=fromInput(input);verifyEmployee(candidate,jwt);PayrollRecord p=find(id);p.employeeId=candidate.employeeId;p.payMonth=candidate.payMonth;p.baseSalary=candidate.baseSalary;p.allowances=candidate.allowances;p.deductions=candidate.deductions;p.ownerSubject=candidate.ownerSubject;calculate(p);return repository.save(p);}
 @io.swagger.v3.oas.annotations.Operation(summary="Delete record") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void delete(@PathVariable Long id){repository.delete(find(id));}
 private PayrollRecord find(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 private void verifyEmployee(PayrollRecord p,Jwt jwt){try{var employee=employees.get(p.employeeId,"Bearer "+jwt.getTokenValue());if(employee==null||employee.ownerSubject()==null||employee.ownerSubject().isBlank()||employee.monthlyBaseSalary()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Employee must have an assigned account and salary");p.ownerSubject=employee.ownerSubject();p.baseSalary=employee.monthlyBaseSalary();}catch(feign.FeignException e){throw new ResponseStatusException(e.status()==404?HttpStatus.NOT_FOUND:HttpStatus.SERVICE_UNAVAILABLE,"Employee lookup failed");}}
 private void calculate(PayrollRecord p){try{var result=PayrollCalculator.calculate(p.baseSalary,p.allowances,p.deductions);p.grossSalary=result.gross();p.netSalary=result.net();}catch(IllegalArgumentException|ArithmeticException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid payroll amounts",e);}}
}
