package com.wtn.employee;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.cloud.openfeign.EnableFeignClients
@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling

public class Application { public static void main(String[] args) { SpringApplication.run(Application.class,args); } }
