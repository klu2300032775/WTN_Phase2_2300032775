package com.wtn.employee;
import java.time.Instant;
import java.util.Map;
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
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.kafka.admin.auto-create=false","payroll.outbox.enabled=false","spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class EmployeeApiTest{
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @Autowired EmployeeOutboxRepository outbox;
 @MockitoBean JwtDecoder decoder;
 @MockitoBean DepartmentClient departments;
 private void token(String raw,String sub,String role){
  when(decoder.decode(raw)).thenReturn(Jwt.withTokenValue(raw).header("alg","RS256").subject(sub).issuedAt(Instant.now().minusSeconds(30)).expiresAt(Instant.now().plusSeconds(300)).claim("app_metadata",Map.of("role",role)).build());
 }
 @Test void userMetadataCannotGrantAdmin()throws Exception{
  when(decoder.decode("spoof-token")).thenReturn(Jwt.withTokenValue("spoof-token").header("alg","RS256").subject("fake").claim("user_metadata",Map.of("role","ADMIN")).build());
  mvc.perform(get("/me").header("Authorization","Bearer spoof-token")).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("EMPLOYEE"));
 }
 @Test void departmentFallback()throws Exception{
  token("lookup-token","hr","HR");
  when(departments.get(9L,"Bearer lookup-token")).thenThrow(new IllegalStateException("Service unavailable"));
  mvc.perform(get("/employees/department-lookup/9").header("Authorization","Bearer lookup-token")).andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.fallback").value(true));
 }
 @Test void employeeAccessAndOutbox()throws Exception{
  token("hr-token","hr","HR");token("own-token","owner1","EMPLOYEE");token("other-token","owner2","EMPLOYEE");token("admin-token","admin","ADMIN");
  String body="""
  {"employeeName":"Test Person","email":"person@example.test","employeeNumber":"P1","department":"IT","designation":"Analyst","monthlyBaseSalary":30000,"ownerSubject":"owner1"}
  """;
  mvc.perform(get("/employees")).andExpect(status().isUnauthorized());
  mvc.perform(post("/employees").header("Authorization","Bearer own-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
  String created=mvc.perform(post("/employees").header("Authorization","Bearer hr-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(created).path("id").asLong();
  assertEquals(id,outbox.findTop20ByOrderByIdAsc().get(0).employeeId);
  mvc.perform(get("/employees/"+id).header("Authorization","Bearer own-token")).andExpect(status().isOk());
  mvc.perform(get("/employees/"+id).header("Authorization","Bearer other-token")).andExpect(status().isForbidden());
  mvc.perform(get("/employees").header("Authorization","Bearer other-token")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
  mvc.perform(delete("/employees/"+id).header("Authorization","Bearer hr-token")).andExpect(status().isForbidden());
  mvc.perform(delete("/employees/"+id).header("Authorization","Bearer admin-token")).andExpect(status().isNoContent());
 }
}
