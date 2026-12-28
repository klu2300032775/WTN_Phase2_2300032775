package com.wtn.employee;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import org.springframework.data.domain.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
@Service @Transactional public class EmployeeService {
 private final EmployeeRepository repository;private final EmployeeOutboxRepository outbox;private final ObjectMapper mapper;
 public EmployeeService(EmployeeRepository repository,EmployeeOutboxRepository outbox,ObjectMapper mapper){this.repository=repository;this.outbox=outbox;this.mapper=mapper;}
 public Page<Employee> list(String owner,String department,String search,Pageable pageable){return repository.search(owner,department,search,pageable);}
 public Employee get(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee not found"));}
 public Employee create(Employee input){input.id=null;input.ownerSubject=normalize(input.ownerSubject);Employee e=repository.saveAndFlush(input);try{String payload=mapper.writeValueAsString(Map.of("type","EMPLOYEE_ONBOARDED","employeeId",e.id));outbox.save(new EmployeeOutboxEvent(e.id,payload));}catch(com.fasterxml.jackson.core.JsonProcessingException ex){throw new IllegalStateException(ex);}return e;}
 public Employee update(Long id,Employee input){Employee old=get(id);old.employeeName=input.employeeName;old.email=input.email;old.employeeNumber=input.employeeNumber;old.department=input.department;old.designation=input.designation;old.monthlyBaseSalary=input.monthlyBaseSalary;old.ownerSubject=normalize(input.ownerSubject);return repository.save(old);}
 private String normalize(String value){return value==null||value.isBlank()?null:value.strip();}
 public void delete(Long id){repository.delete(get(id));}
}
