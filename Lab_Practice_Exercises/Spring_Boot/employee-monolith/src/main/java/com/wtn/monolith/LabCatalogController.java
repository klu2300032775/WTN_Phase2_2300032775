package com.wtn.monolith;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/lab") @Transactional
public class LabCatalogController {
 private final EntityManager em;
 public LabCatalogController(EntityManager em){this.em=em;}
 @PostMapping("/departments") @ResponseStatus(HttpStatus.CREATED)
 public Department department(@Valid @RequestBody Department input){input.id=null;em.persist(input);return input;}
 @GetMapping("/departments") public List<Department> departments(){return em.createQuery("select d from Department d",Department.class).getResultList();}
 @PostMapping("/training") @ResponseStatus(HttpStatus.CREATED)
 public TrainingProgram training(@Valid @RequestBody TrainingProgram input){input.id=null;em.persist(input);return input;}
 @GetMapping("/training") public List<TrainingProgram> training(){return em.createQuery("select t from TrainingProgram t",TrainingProgram.class).getResultList();}
 @PutMapping("/employees/{id}/department/{departmentId}") public java.util.Map<String,Long> assignDepartment(@PathVariable Long id,@PathVariable Long departmentId){
  Employee e=find(Employee.class,id);Department d=find(Department.class,departmentId);e.departmentEntity=d;e.department=d.name;return java.util.Map.of("employeeId",id,"departmentId",departmentId);
 }
 @PutMapping("/employees/{id}/training/{trainingId}") public java.util.Map<String,Long> assignTraining(@PathVariable Long id,@PathVariable Long trainingId){
  Employee e=find(Employee.class,id);e.trainingPrograms.add(find(TrainingProgram.class,trainingId));return java.util.Map.of("employeeId",id,"trainingId",trainingId);
 }
 private <T>T find(Class<T> kind,Long id){T value=em.find(kind,id);if(value==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND);return value;}
}
