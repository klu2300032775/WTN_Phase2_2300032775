package com.wtn.monolith;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
@Service @Transactional public class EmployeeService {
 private final EmployeeRepository repo;public EmployeeService(EmployeeRepository repo){this.repo=repo;}
 public Page<Employee> list(String department,String search,Pageable pageable){return repo.search(null,department,search,pageable);}
 public Employee get(Long id){return repo.findById(id).orElseThrow(()->new EmployeeNotFoundException(id));}
 public Employee create(Employee input){input.id=null;if(input.monthlyBaseSalary!=null&&input.monthlyBaseSalary.signum()<0)throw new InvalidSalaryException();if(repo.existsByEmailOrEmployeeNumber(input.email,input.employeeNumber))throw new DuplicateEmployeeException();return repo.save(input);}
 public Employee update(Long id,Employee input){Employee e=get(id);e.employeeName=input.employeeName;e.email=input.email;e.employeeNumber=input.employeeNumber;e.department=input.department;e.designation=input.designation;e.monthlyBaseSalary=input.monthlyBaseSalary;e.ownerSubject=input.ownerSubject;if(input.address!=null)e.address=input.address;return repo.save(e);}
 public void delete(Long id){repo.delete(get(id));}
}
