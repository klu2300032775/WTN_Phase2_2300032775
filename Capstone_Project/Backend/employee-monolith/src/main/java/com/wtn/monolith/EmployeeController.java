package com.wtn.monolith;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
@io.swagger.v3.oas.annotations.tags.Tag(name="Employee management")
@RestController @RequestMapping("/employees") public class EmployeeController{
 private final EmployeeService service;public EmployeeController(EmployeeService service){this.service=service;}
 @io.swagger.v3.oas.annotations.Operation(summary="List records") @GetMapping public Page<Employee> list(@RequestParam(required=false)String department,@RequestParam(required=false)String search,@PageableDefault(size=10,sort="employeeName") Pageable pageable){return service.list(department,search,pageable);}
 @io.swagger.v3.oas.annotations.Operation(summary="Retrieve record by ID") @GetMapping("/{id}") public Employee get(@PathVariable Long id){return service.get(id);}
 @io.swagger.v3.oas.annotations.Operation(summary="Create record",responses={@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Created"),@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Invalid request")}) @PostMapping @ResponseStatus(HttpStatus.CREATED) public Employee create(@Valid @RequestBody Employee e){return service.create(e);}
 @io.swagger.v3.oas.annotations.Operation(summary="Update record") @PutMapping("/{id}") public Employee update(@PathVariable Long id,@Valid @RequestBody Employee e){return service.update(id,e);}
 @io.swagger.v3.oas.annotations.Operation(summary="Delete record") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
