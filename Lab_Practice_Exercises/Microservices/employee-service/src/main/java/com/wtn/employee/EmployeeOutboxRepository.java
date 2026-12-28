package com.wtn.employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EmployeeOutboxRepository extends JpaRepository<EmployeeOutboxEvent,Long>{
 List<EmployeeOutboxEvent> findTop20ByOrderByIdAsc();
}
