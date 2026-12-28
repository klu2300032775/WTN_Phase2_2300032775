package com.wtn.payroll;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.kafka.listener.auto-startup=false","spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class PayrollApiTest{
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @Autowired EmployeeEventListener listener;
 @Autowired NotificationRepository notifications;
 @MockitoBean JwtDecoder decoder;
 @MockitoBean EmployeeClient employees;
 private void token(String raw,String sub,String role){
  when(decoder.decode(raw)).thenReturn(Jwt.withTokenValue(raw).header("alg","RS256").subject(sub).issuedAt(Instant.now().minusSeconds(30)).expiresAt(Instant.now().plusSeconds(300)).claim("app_metadata",Map.of("role",role)).build());
 }
 @Test void onboardingConsumerIsIdempotent()throws Exception{
  String event="{\"type\":\"EMPLOYEE_ONBOARDED\",\"employeeId\":42}";
  listener.receive(event);listener.receive(event);
  org.junit.jupiter.api.Assertions.assertTrue(notifications.existsById(42L));
  org.junit.jupiter.api.Assertions.assertEquals(1L,notifications.count());
 }
 @Test void salaryOwnershipAndRoles()throws Exception{
  token("hr-token","hr","HR");token("own-token","owner1","EMPLOYEE");token("other-token","owner2","EMPLOYEE");token("admin-token","admin","ADMIN");
  when(employees.get(7L,"Bearer hr-token")).thenReturn(new EmployeeClient.EmployeePayrollData(7L,"owner1",new BigDecimal("30000")));
  String body="""
  {"employeeId":7,"payMonth":"2026-11","allowances":5000,"deductions":2000}
  """;
  mvc.perform(get("/payroll")).andExpect(status().isUnauthorized());
  mvc.perform(post("/payroll").header("Authorization","Bearer own-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
  String created=mvc.perform(post("/payroll").header("Authorization","Bearer hr-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.netSalary").value(33000)).andExpect(jsonPath("$.ownerSubject").value("owner1")).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(created).path("id").asLong();
  mvc.perform(get("/payroll/"+id).header("Authorization","Bearer own-token")).andExpect(status().isOk());
  mvc.perform(get("/payroll/"+id).header("Authorization","Bearer other-token")).andExpect(status().isForbidden());
  mvc.perform(get("/payroll").header("Authorization","Bearer other-token")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
  mvc.perform(post("/payroll").header("Authorization","Bearer hr-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
  mvc.perform(post("/payroll").header("Authorization","Bearer hr-token").contentType(MediaType.APPLICATION_JSON).content(body.replace("2026-11","2026-13"))).andExpect(status().isBadRequest());
  mvc.perform(delete("/payroll/"+id).header("Authorization","Bearer hr-token")).andExpect(status().isForbidden());
  mvc.perform(delete("/payroll/"+id).header("Authorization","Bearer admin-token")).andExpect(status().isNoContent());
 }
}
