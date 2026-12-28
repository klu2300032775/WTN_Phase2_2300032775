package com.wtn.employee;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;
@Configuration public class KafkaConfig {
 @Bean NewTopic employeeEvents(){return TopicBuilder.name("employee-events").partitions(1).replicas(1).build();}
}
