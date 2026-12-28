package com.wtn.monolith;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.math.BigDecimal;
import java.util.*;
public interface EmployeeRepository extends JpaRepository<Employee,Long>{
 boolean existsByEmailOrEmployeeNumber(String email,String number);
 List<Employee> findByDepartment(String department);
 List<Employee> findByEmployeeName(String employeeName);
 List<Employee> findByMonthlyBaseSalaryGreaterThan(BigDecimal amount);
 @Query("select e from Employee e where (:owner is null or e.ownerSubject=:owner) and (:department is null or lower(e.department)=lower(:department)) and (:search is null or lower(e.employeeName) like lower(concat('%',:search,'%')))")
 Page<Employee> search(@Param("owner")String owner,@Param("department")String department,@Param("search")String search,Pageable pageable);
}
