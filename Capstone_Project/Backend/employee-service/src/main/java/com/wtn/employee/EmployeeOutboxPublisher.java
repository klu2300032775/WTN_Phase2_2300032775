package com.wtn.employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name="payroll.outbox.enabled",havingValue="true",matchIfMissing=true)
public class EmployeeOutboxPublisher {
 private static final Logger LOG=LoggerFactory.getLogger(EmployeeOutboxPublisher.class);
 private final EmployeeOutboxRepository outbox;
 private final KafkaTemplate<String,String> kafka;
 public EmployeeOutboxPublisher(EmployeeOutboxRepository outbox,KafkaTemplate<String,String> kafka){this.outbox=outbox;this.kafka=kafka;}
 @Scheduled(fixedDelayString="${payroll.outbox.delay-ms:5000}")
 public void publish(){
  for(var event:outbox.findTop20ByOrderByIdAsc()){
   try {
    kafka.send("employee-events",String.valueOf(event.employeeId),event.payload).get(5,TimeUnit.SECONDS);
    outbox.deleteById(event.id);
   } catch(InterruptedException e){Thread.currentThread().interrupt();return;}
     catch(Exception e){LOG.warn("Employee event {} will be retried",event.id,e);return;}
  }
 }
}
