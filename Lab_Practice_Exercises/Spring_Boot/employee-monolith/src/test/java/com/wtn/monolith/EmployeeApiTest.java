package com.wtn.monolith;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class EmployeeApiTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @Test void crudSearchAndValidation() throws Exception{
  String body="""
  {"employeeName":"Alia Test","email":"alia@example.test","employeeNumber":"AL-001","department":"IT","designation":"Analyst","monthlyBaseSalary":30000}
  """;
  String response=mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(response).path("id").asLong();
  mvc.perform(get("/employees/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.employeeName").value("Alia Test"));
  mvc.perform(get("/employees").param("search","Alia").param("page","0").param("size","1")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
  mvc.perform(put("/employees/"+id).contentType(MediaType.APPLICATION_JSON).content(body.replace("Analyst","Engineer"))).andExpect(status().isOk()).andExpect(jsonPath("$.designation").value("Engineer"));
  String dept=mvc.perform(post("/lab/departments").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Lab Engineering\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long deptId=mapper.readTree(dept).path("id").asLong();
  mvc.perform(put("/lab/employees/"+id+"/department/"+deptId)).andExpect(status().isOk());
  String training=mvc.perform(post("/lab/training").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Spring Boot\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long trainingId=mapper.readTree(training).path("id").asLong();
  mvc.perform(put("/lab/employees/"+id+"/training/"+trainingId)).andExpect(status().isOk());
  mvc.perform(get("/employees/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.departmentEntity.name").value("Lab Engineering")).andExpect(jsonPath("$.trainingPrograms[0].name").value("Spring Boot"));
  mvc.perform(post("/lab/payroll/"+id+"/preview").contentType(MediaType.APPLICATION_JSON).content("{\"allowances\":5000,\"deductions\":2000}")).andExpect(status().isOk()).andExpect(jsonPath("$.netSalary").value(33000));
  mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
  mvc.perform(delete("/employees/"+id)).andExpect(status().isNoContent());
  mvc.perform(get("/employees/"+id)).andExpect(status().isNotFound());
 }
}
