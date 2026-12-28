package com.wtn.payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PayrollRepository extends JpaRepository<PayrollRecord,Long>{List<PayrollRecord> findByOwnerSubject(String subject);}
