package com.wtn.department;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@io.swagger.v3.oas.annotations.tags.Tag(name="Department management")
@RestController @RequestMapping("/departments") public class DepartmentController {
 private final DepartmentRepository repository;
 public DepartmentController(DepartmentRepository repository){this.repository=repository;}
 @io.swagger.v3.oas.annotations.Operation(summary="List records") @GetMapping public List<Department> list(@AuthenticationPrincipal Jwt jwt){return repository.findAll();}
 @io.swagger.v3.oas.annotations.Operation(summary="Retrieve record by ID") @GetMapping("/{id}") public Department get(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){Department item=find(id);return item;}
 @io.swagger.v3.oas.annotations.Operation(summary="Create record",responses={@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="201",description="Created"),@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode="400",description="Invalid request")}) @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')") public Department create(@Valid @RequestBody Department input){input.id=null;return repository.save(input);}
 @io.swagger.v3.oas.annotations.Operation(summary="Update record") @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public Department update(@PathVariable Long id,@Valid @RequestBody Department input){Department old=find(id);old.name=input.name;return repository.save(old);}
 @io.swagger.v3.oas.annotations.Operation(summary="Delete record") @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void delete(@PathVariable Long id){repository.delete(find(id));}
 private Department find(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
}
