package com.wtn.department;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class DepartmentApiTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @MockitoBean JwtDecoder decoder;
 private void token(String raw,String role){when(decoder.decode(raw)).thenReturn(Jwt.withTokenValue(raw).header("alg","RS256").subject(raw).issuedAt(Instant.now().minusSeconds(30)).expiresAt(Instant.now().plusSeconds(300)).claim("app_metadata",Map.of("role",role)).build());}
 @Test void adminCrudAndEmployeeRead()throws Exception{
  token("admin-token","ADMIN");token("hr-token","HR");token("own-token","EMPLOYEE");
  String body="{\"name\":\"Engineering Test\"}";
  mvc.perform(get("/departments")).andExpect(status().isUnauthorized());
  mvc.perform(post("/departments").header("Authorization","Bearer hr-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
  String created=mvc.perform(post("/departments").header("Authorization","Bearer admin-token").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long id=mapper.readTree(created).path("id").asLong();
  mvc.perform(get("/departments/"+id).header("Authorization","Bearer own-token")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Engineering Test"));
  mvc.perform(put("/departments/"+id).header("Authorization","Bearer admin-token").contentType(MediaType.APPLICATION_JSON).content(body.replace("Engineering","Finance"))).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Finance Test"));
  mvc.perform(delete("/departments/"+id).header("Authorization","Bearer admin-token")).andExpect(status().isNoContent());
  mvc.perform(get("/departments/"+id).header("Authorization","Bearer own-token")).andExpect(status().isNotFound());
 }
}
