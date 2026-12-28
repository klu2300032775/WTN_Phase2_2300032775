package com.wtn.payroll;
import org.springframework.stereotype.Component;
import org.springframework.kafka.annotation.KafkaListener;
import com.fasterxml.jackson.databind.ObjectMapper;
@Component public class EmployeeEventListener {
 private final NotificationRepository repository;private final ObjectMapper mapper;
 public EmployeeEventListener(NotificationRepository repository,ObjectMapper mapper){this.repository=repository;this.mapper=mapper;}
 @KafkaListener(topics="employee-events",groupId="payroll-management")
 public void receive(String payload)throws Exception {
  var event=mapper.readTree(payload);if("EMPLOYEE_ONBOARDED".equals(event.path("type").asText())&&event.path("employeeId").canConvertToLong()){long id=event.path("employeeId").asLong();if(!repository.existsById(id))repository.save(new OnboardingNotification(id));}
 }
}
