package com.wtn.payroll;
import jakarta.persistence.*;
@Entity public class OnboardingNotification {
 @Id public Long employeeId;
 public String eventType;
 protected OnboardingNotification(){}
 public OnboardingNotification(Long employeeId){this.employeeId=employeeId;this.eventType="EMPLOYEE_ONBOARDED";}
}
