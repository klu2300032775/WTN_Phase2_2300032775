package com.wtn.employee;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@io.swagger.v3.oas.annotations.tags.Tag(name="Employee management")
@RestController @RequestMapping("/employees") public class EmployeeController {
 private final EmployeeService service;public EmployeeController(EmployeeService service){this.service=service;}
 @io.swagger.v3.oas.annotations.Operation(summary="List records") @GetMapping public Page<Employee> list(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false)String department,@RequestParam(required=false)String search,@PageableDefault(size=10,sort="employeeName") Pageable pageable){return service.list(SecurityConfig.role(jwt).equals("EMPLOYEE")?jwt.getSubject():null,department,search,pageable);}
 @io.swagger.v3.oas.annotations.Operation(summary="Retrieve record by ID") @GetMapping("/{id}") public Employee get(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){Employee e=service.get(id);if(SecurityConfig.role(jwt).equals("EMPLOYEE")&&!Objects.equals(jwt.getSubject(),e.ownerSubject))throw new ResponseStatusException(HttpStatus.FORBIDDEN);return e;}
 @io.swagger.v3.oas.annotations.Operation(summary="Create record",responses={@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Created"),@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Invalid request")}) @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMIN','HR')") public Employee create(@Valid @RequestBody Employee employee){return service.create(employee);}
 @io.swagger.v3.oas.annotations.Operation(summary="Update record") @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','HR')") public Employee update(@PathVariable Long id,@Valid @RequestBody Employee employee){return service.update(id,employee);}
 @io.swagger.v3.oas.annotations.Operation(summary="Delete record") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void delete(@PathVariable Long id){service.delete(id);}
}
