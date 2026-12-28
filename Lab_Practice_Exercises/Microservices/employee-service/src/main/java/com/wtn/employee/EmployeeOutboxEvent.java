package com.wtn.employee;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="employee_outbox")
public class EmployeeOutboxEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false) Long employeeId;
 @Column(nullable=false,length=2048) String payload;
 @Column(nullable=false) Instant createdAt;
 protected EmployeeOutboxEvent(){}
 EmployeeOutboxEvent(Long employeeId,String payload){this.employeeId=employeeId;this.payload=payload;this.createdAt=Instant.now();}
}
